package com.example.smartcampus2;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.view.MotionEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

public class EmergencyActivity extends AppCompatActivity {
    private FusedLocationProviderClient fusedLocationClient;
    private EditText etEmergencyContact;
    private String userCoords = "Unknown Location";
    private static final int PERMISSION_REQUEST_CODE = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_emergency);

        etEmergencyContact = findViewById(R.id.etEmergencyContact);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Back button functionality
        View btnBack = findViewById(R.id.btnBackEmergency);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        requestPermissions();

        View sosButton = findViewById(R.id.sosCircleButton);
        sosButton.setOnTouchListener(new View.OnTouchListener() {
            private long startTime;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        startTime = System.currentTimeMillis();
                        v.setAlpha(0.7f); // Visual feedback
                        return true;
                    case MotionEvent.ACTION_UP:
                        v.setAlpha(1.0f);
                        long duration = System.currentTimeMillis() - startTime;
                        if (duration >= 2000) {
                            fetchLocationAndSendSOS();
                        } else {
                            Toast.makeText(EmergencyActivity.this, "Hold for 2 seconds to send SOS", Toast.LENGTH_SHORT).show();
                        }
                        return true;
                }
                return false;
            }
        });
    }

    private void requestPermissions() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED ||
            ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED ||
            ActivityCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
            
            ActivityCompat.requestPermissions(this, 
                new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION, 
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.SEND_SMS
                }, 
                PERMISSION_REQUEST_CODE);
        }
    }

    private void fetchLocationAndSendSOS() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Location permission required", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, "Fetching location...", Toast.LENGTH_SHORT).show();
        
        // Try getting the last known location first as it's faster
        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                userCoords = location.getLatitude() + "," + location.getLongitude();
                sendSOS();
            } else {
                // If last location is null, try current location
                fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                        .addOnSuccessListener(this, currLoc -> {
                            if (currLoc != null) {
                                userCoords = currLoc.getLatitude() + "," + currLoc.getLongitude();
                            }
                            sendSOS();
                        })
                        .addOnFailureListener(this, e -> {
                            sendSOS(); // Still send SOS even if location fails
                        });
            }
        });
    }

    private void sendSOS() {
        String phoneNumber = etEmergencyContact.getText().toString().trim();
        if (phoneNumber.isEmpty()) {
            Toast.makeText(this, "Please enter an emergency contact", Toast.LENGTH_SHORT).show();
            return;
        }

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "SMS permission required", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            String message = "EMERGENCY SOS from UMPSA Student! My current location: https://www.google.com/maps/search/?api=1&query=" + userCoords;
            SmsManager smsManager = SmsManager.getDefault();
            smsManager.sendTextMessage(phoneNumber, null, message, null, null);
            Toast.makeText(this, "SOS Message Sent to " + phoneNumber, Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Failed to send SOS: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            boolean allGranted = true;
            for (int res : grantResults) {
                if (res != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }
            if (allGranted) {
                Toast.makeText(this, "Permissions granted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Permissions denied. Feature will not work properly.", Toast.LENGTH_LONG).show();
            }
        }
    }
}
