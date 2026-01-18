package com.example.project;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity; // Inherit from AppCompatActivity directly for this test
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;

import com.google.common.util.concurrent.ListenableFuture;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.BarcodeScannerOptions;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.common.InputImage;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

// We will extend AppCompatActivity directly to isolate the problem.
public class QRScannerActivity extends AppCompatActivity {

    private static final String TAG = "QRScannerActivity";

    private ExecutorService cameraExecutor;
    private PreviewView previewView;
    private final AtomicBoolean isProcessing = new AtomicBoolean(false);

    // Modern way to handle permission requests. This is the core of the solution.
    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    Log.d(TAG, "PERMISSION GRANTED. Starting camera...");
                    startCamera();
                } else {
                    // This block runs if the user explicitly denies the permission.
                    Log.w(TAG, "PERMISSION DENIED.");
                    Toast.makeText(this, "Camera permission is required to scan QR codes.", Toast.LENGTH_LONG).show();
                    finish(); // Close the activity as it cannot function without permission.
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Assuming your layout file is named activity_qr.xml
        // and contains a PreviewView with id = camera_preview
        setContentView(R.layout.activity_qr);

        previewView = findViewById(R.id.camera_preview);
        cameraExecutor = Executors.newSingleThreadExecutor();

        // This is the single entry point for the permission logic.
        checkForPermissionAndStart();
    }

    /**
     * Checks for camera permission. If granted, starts the camera.
     * If not, it launches the permission request dialog.
     */
    private void checkForPermissionAndStart() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            Log.d(TAG, "Permission already available. Starting camera directly.");
            startCamera();
        } else {
            // Permission is not granted. Launch the dialog.
            // The result will be handled by the 'requestPermissionLauncher' callback.
            Log.d(TAG, "Permission not available. Requesting permission now.");
            requestPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture = ProcessCameraProvider.getInstance(this);

        cameraProviderFuture.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = cameraProviderFuture.get();

                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(previewView.getSurfaceProvider());

                CameraSelector cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA;

                ImageAnalysis imageAnalysis = new ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build();

                BarcodeScannerOptions options = new BarcodeScannerOptions.Builder()
                        .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                        .build();
                BarcodeScanner scanner = BarcodeScanning.getClient(options);

                // --- THIS IS THE CORRECTED ANALYSIS BLOCK ---
                imageAnalysis.setAnalyzer(cameraExecutor, imageProxy -> {
                    if (isProcessing.get()) {
                        imageProxy.close();
                        return;
                    }

                    // This annotation is required to safely use getImage()
                    @SuppressLint("UnsafeOptInUsageError")
                    android.media.Image mediaImage = imageProxy.getImage();

                    // The null check is still good practice
                    if (mediaImage != null) {
                        InputImage image = InputImage.fromMediaImage(mediaImage, imageProxy.getImageInfo().getRotationDegrees());
                        scanner.process(image)
                                .addOnSuccessListener(barcodes -> {
                                    if (!barcodes.isEmpty()) {
                                        isProcessing.set(true); // Stop further processing
                                        String qrCodeData = barcodes.get(0).getRawValue();
                                        Log.d(TAG, "QR Code detected: " + qrCodeData);
                                        runOnUiThread(() -> handleScannedData(qrCodeData));
                                    }
                                })
                                .addOnCompleteListener(task -> imageProxy.close()); // Always close the proxy after processing
                    } else {
                        // If mediaImage is null, we must still close the proxy
                        imageProxy.close();
                    }
                });
                // ---------------------------------------------

                cameraProvider.unbindAll();
                cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageAnalysis);

            } catch (Exception e) {
                Log.e(TAG, "Use case binding failed", e);
                Toast.makeText(this, "Failed to start camera.", Toast.LENGTH_SHORT).show();
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void handleScannedData(String qrData) {
        // This function remains the same
        try {
            Gson gson = new Gson();
            QRScannerActivity.QRAttendanceData attendanceData = gson.fromJson(qrData, QRScannerActivity.QRAttendanceData.class);

            if (attendanceData != null && "ATTENDANCE_CHECK_IN".equals(attendanceData.type)) {
                recordAttendanceInFirestore(attendanceData);
            } else {
                showFeedbackAndFinish("Invalid QR Code format.");
            }
        } catch (JsonSyntaxException e) {
            showFeedbackAndFinish("Scanned code is not a valid record.");
        }
    }

    private void recordAttendanceInFirestore(QRScannerActivity.QRAttendanceData attendanceData) {
        // This function remains the same
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            showFeedbackAndFinish("You are not logged in.");
            return;
        }
        String documentId = attendanceData.sessionId + "_" + currentUser.getUid();
        Map<String, Object> record = new HashMap<>();
        record.put("classId", attendanceData.classId);
        record.put("sessionId", attendanceData.sessionId);
        record.put("studentUid", currentUser.getUid());
        record.put("studentEmail", currentUser.getEmail());
        record.put("checkInTime", FieldValue.serverTimestamp());
        record.put("status", "present");

        FirebaseFirestore.getInstance().collection("attendanceRecords").document(documentId)
                .set(record)
                .addOnSuccessListener(aVoid -> showFeedbackAndFinish("Check-in successful!"))
                .addOnFailureListener(e -> showFeedbackAndFinish("Error saving attendance: " + e.getMessage()));
    }

    private void showFeedbackAndFinish(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        cameraExecutor.shutdown();
    }

    // This data class can be inside QRScannerActivity or in its own file
    public static class QRAttendanceData {
        String type;
        String classId;
        String sessionId;
    }
}
