package com.example.project;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.project.lostfound.LostFound;
import com.example.project.stepcounter.stepCounter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.gson.Gson;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends BaseActivity {

    private Button btnLogout;
    private Button btnUser;
    private Button btnStepCounter;
    private Button btnLostFound;
    private static final String TAG = "MainActivity";

    // Firebase & Auth
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private ChallengeAdapter challengeAdapter;
    private List<Challenge> challengeList;

    // QR Code Generation
    private final ExecutorService qrGeneratorExecutor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Initialize Firebase services
        mAuth = FirebaseAuth.getInstance();
        btnUser = findViewById(R.id.btnUser);
        btnLogout = findViewById(R.id.btnLogout);
        btnStepCounter = findViewById(R.id.btnStepCounter);
        btnLostFound = findViewById(R.id.btnLostFound);
        //logout button
        btnLogout.setOnClickListener(v ->{
        db = FirebaseFirestore.getInstance();

        // Setup UI Components
        setupButtons();
        setupChallengesRecyclerView();

        // Load initial data
        loadDailyChallenges();
    }

    private void setupButtons() {
        Button btnLogout = findViewById(R.id.btnLogout);
        Button btnUser = findViewById(R.id.btnUser);
        Button openScannerButton = findViewById(R.id.openScannerButton);
        Button generateQrButton = findViewById(R.id.generateQrButton);

        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            Toast.makeText(MainActivity.this, "You have been logged out", Toast.LENGTH_SHORT).show();
            navigateToLogin();
        });

        btnUser.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
            startActivity(intent);
        });

        // Step Counter Click Listener
        btnStepCounter.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, stepCounter.class);
            startActivity(intent);
        });

        // Lost and Found Click Listener
        btnLostFound.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, LostFound.class);
            startActivity(intent);
        });

        openScannerButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, QRScannerActivity.class);
            startActivity(intent);
        });

        generateQrButton.setOnClickListener(v -> {
            //testing
            generateAndDisplayQrCode("TEST-101");
        });
    }

    private void setupChallengesRecyclerView() {
        RecyclerView challengeRecyclerView = findViewById(R.id.challengesRecyclerView);
        challengeList = new ArrayList<>();
        challengeAdapter = new ChallengeAdapter(this, challengeList);
        challengeRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        challengeRecyclerView.setAdapter(challengeAdapter);
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (mAuth.getCurrentUser() == null) {
            navigateToLogin();
        }
    }

    private void navigateToLogin() {
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void loadDailyChallenges() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int dayOfYear = calendar.get(Calendar.DAY_OF_YEAR);
        int dailySeed = (year * 1000) + dayOfYear;
        Log.d(TAG, "Loading challenges with seed: " + dailySeed);

        db.collection("challenges")
                .whereGreaterThanOrEqualTo("randomId", dailySeed)
                .orderBy("randomId", Query.Direction.ASCENDING)
                .limit(3)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        challengeList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Challenge challenge = document.toObject(Challenge.class);
                            challengeList.add(challenge);
                        }
                        Log.d(TAG, "Initial query found " + challengeList.size() + " challenges.");

                        int challengesFound = challengeList.size();
                        if (challengesFound < 3) {
                            int needed = 3 - challengesFound;
                            db.collection("challenges")
                                    .orderBy("randomId", Query.Direction.ASCENDING)
                                    .limit(needed)
                                    .get()
                                    .addOnSuccessListener(nextTask -> {
                                        for (QueryDocumentSnapshot document : nextTask) {
                                            Challenge challenge = document.toObject(Challenge.class);
                                            if (!challengeList.contains(challenge)) {
                                                challengeList.add(challenge);
                                            }
                                        }
                                        Log.d(TAG, "Fetched additional challenges. Total: " + challengeList.size());
                                        challengeAdapter.notifyDataSetChanged();
                                    })
                                    .addOnFailureListener(e -> {
                                        Log.w(TAG, "Error getting additional documents.", e);
                                        challengeAdapter.notifyDataSetChanged();
                                    });
                        } else {
                            challengeAdapter.notifyDataSetChanged();
                        }
                    } else {
                        Log.w(TAG, "Error getting documents.", task.getException());
                    }
                });
    }

    private void generateAndDisplayQrCode(String classId) {
        Toast.makeText(this, "Generating QR Code...", Toast.LENGTH_SHORT).show();
        qrGeneratorExecutor.execute(() -> {
            try {
                QRScannerActivity.QRAttendanceData attendanceData = new QRScannerActivity.QRAttendanceData();
                attendanceData.type = "ATTENDANCE_CHECK_IN";
                attendanceData.classId = classId;

                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
                sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
                attendanceData.sessionId = sdf.format(new Date());

                Gson gson = new Gson();
                String jsonQrData = gson.toJson(attendanceData);
                Log.d(TAG, "Generated QR JSON: " + jsonQrData);

                final Bitmap qrCodeBitmap = createQrCodeBitmap(jsonQrData, 300, 300);

                runOnUiThread(() -> showQrCodeDialog(qrCodeBitmap, classId));

            } catch (WriterException e) {
                Log.e(TAG, "Failed to generate QR code", e);
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "Could not generate QR code.", Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void showQrCodeDialog(Bitmap qrBitmap, String classId) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.activity_generateqr, null);
        ImageView dialogQrImage = dialogView.findViewById(R.id.dialog_qr_code_image);
        TextView dialogTitle = dialogView.findViewById(R.id.dialog_title);

        dialogQrImage.setImageBitmap(qrBitmap);
        dialogTitle.setText("Scan for " + classId);

        new AlertDialog.Builder(this)
                .setView(dialogView)
                .setPositiveButton("Close", (dialog, which) -> dialog.dismiss())
                .create()
                .show();
    }

    private Bitmap createQrCodeBitmap(String data, int width, int height) throws WriterException {
        QRCodeWriter writer = new QRCodeWriter();
        BitMatrix bitMatrix = writer.encode(data, BarcodeFormat.QR_CODE, width, height);

        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565);
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                bitmap.setPixel(x, y, bitMatrix.get(x, y) ? Color.BLACK : Color.WHITE);
            }
        }
        return bitmap;
    }
}
