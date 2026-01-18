package com.example.project;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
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

public class QRScannerActivity extends BaseActivity {

    private ExecutorService cameraExecutor;
    private PreviewView previewView;

    public static class QRAttendanceData {
        String type;
        String classId;
        String sessionId;
    }

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    startCamera();
                } else {
                    Toast.makeText(this, "Camera permission is required to scan QR codes.", Toast.LENGTH_LONG).show();
                    finish();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qr);

        previewView = findViewById(R.id.camera_preview);
        cameraExecutor = Executors.newSingleThreadExecutor();

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            startCamera();
        } else {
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

                imageAnalysis.setAnalyzer(cameraExecutor, imageProxy -> {
                    @SuppressLint("UnsafeOptInUsageError")
                    android.media.Image mediaImage = imageProxy.getImage();
                    if (mediaImage != null) {
                        InputImage image = InputImage.fromMediaImage(mediaImage, imageProxy.getImageInfo().getRotationDegrees());
                        scanner.process(image)
                                .addOnSuccessListener(barcodes -> {
                                    if (!barcodes.isEmpty()) {
                                        assert cameraProvider != null;
                                        cameraProvider.unbindAll();
                                        String qrCodeData = barcodes.get(0).getRawValue();
                                        handleScannedData(qrCodeData);
                                    }
                                })
                                .addOnCompleteListener(task -> imageProxy.close());
                    }
                });

                assert cameraProvider != null;
                cameraProvider.unbindAll();
                cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageAnalysis);

            } catch (Exception e) {
                Toast.makeText(this, "Failed to start camera.", Toast.LENGTH_SHORT).show();
                android.util.Log.e("QRScannerActivity", "Camera initialization failed.", e);
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void handleScannedData(String qrData) {
        runOnUiThread(() -> {
            try {
                Gson gson = new Gson();
                QRAttendanceData attendanceData = gson.fromJson(qrData, QRAttendanceData.class);


                if (attendanceData != null && "ATTENDANCE_CHECK_IN".equals(attendanceData.type) && attendanceData.classId != null && attendanceData.sessionId != null) {
                    recordAttendanceInFirestore(attendanceData);
                } else {
                    showFeedbackAndFinish("Invalid QR Code. Please scan the correct one.");
                }
            } catch (JsonSyntaxException e) {
                showFeedbackAndFinish("Scanned code is not a valid format.");
                android.util.Log.e("QRScannerActivity", "QR code is not valid JSON: " + qrData, e);
            }
        });
    }

    private void recordAttendanceInFirestore(QRAttendanceData attendanceData) {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            showFeedbackAndFinish("Error: You are not logged in.");
            return;
        }

        String studentUid = currentUser.getUid();
        String studentEmail = currentUser.getEmail();

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        String documentId = attendanceData.sessionId + "_" + studentUid;

        Map<String, Object> attendanceRecord = new HashMap<>();
        attendanceRecord.put("classId", attendanceData.classId);
        attendanceRecord.put("sessionId", attendanceData.sessionId);
        attendanceRecord.put("studentUid", studentUid);
        attendanceRecord.put("studentEmail", studentEmail);
        attendanceRecord.put("checkInTime", FieldValue.serverTimestamp());
        attendanceRecord.put("status", "present");

        db.collection("attendanceRecords")
                .document(documentId)
                .set(attendanceRecord) //
                .addOnSuccessListener(aVoid -> showFeedbackAndFinish("Check-in successful for " + attendanceData.classId + "!"))
                .addOnFailureListener(e -> {
                    showFeedbackAndFinish("Error saving attendance. Please try again.");
                    android.util.Log.w("QRScannerActivity", "Error writing attendance document", e);
                });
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
}
