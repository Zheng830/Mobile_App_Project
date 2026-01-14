package com.example.project;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileActivity extends BaseActivity {
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private Button btnBack, btnEditMode, btnSave, btnDeleteAccount;
    private TextView tvName, tvMatricNo, tvEmail;
    private EditText etName, etMatricNo;

    private static final String TAG = "ProfileActivity";

    private boolean isEditMode = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        btnBack = findViewById(R.id.btnBack);
        btnEditMode = findViewById(R.id.btnEditMode);
        btnSave = findViewById(R.id.btnSave);
        btnDeleteAccount = findViewById(R.id.btnDeleteAccount);

        tvName = findViewById(R.id.tvProfileName);
        tvMatricNo = findViewById(R.id.tvProfileMatricNo);
        tvEmail = findViewById(R.id.tvProfileEmail);
        etName = findViewById(R.id.etProfileName);
        etMatricNo = findViewById(R.id.etProfileMatricNo);

        btnBack.setOnClickListener(v -> finish());
        btnEditMode.setOnClickListener(v -> toggleEditMode());
        btnSave.setOnClickListener(v -> saveProfileChanges());
        btnDeleteAccount.setOnClickListener(v -> showDeleteConfirmationDialog());

        loadUserProfile();
        setMode(isEditMode);
    }

    private void showDeleteConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Account")
                .setMessage("Are you sure you want to delete your account? This action is irreversible and will remove all your data.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    deleteUserAccount();
                })
                .setNegativeButton("Cancel", null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    private void deleteUserAccount() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "No user logged in.", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = currentUser.getUid();
        Toast.makeText(this, "Deleting account...", Toast.LENGTH_SHORT).show();

        deleteFirestoreData(userId, () -> {
            deleteAuthUser(currentUser);
        });
    }

    private void deleteFirestoreData(String userId, final Runnable onComplete) {
        db.collection("users").document(userId).delete()
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Firestore data deleted successfully.");
                    onComplete.run();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error deleting Firestore data", e);
                    Toast.makeText(ProfileActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void deleteAuthUser(FirebaseUser currentUser) {
        currentUser.delete()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Log.d(TAG, "User account deleted from Firebase Auth.");
                        Toast.makeText(ProfileActivity.this, "Account deleted successfully.", Toast.LENGTH_LONG).show();

                        Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    } else {
                        Log.e(TAG, "Error deleting auth user", task.getException());
                        Toast.makeText(ProfileActivity.this, "Failed to delete account. Please re-login and try again.", Toast.LENGTH_LONG).show();
                    }
                });
    }


    private void loadUserProfile() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            String userId = currentUser.getUid();
            DocumentReference userRef = db.collection("users").document(userId);

            userRef.get().addOnSuccessListener(document -> {
                if (document.exists()) {
                    String name = document.getString("name");
                    String matricNo = document.getString("matricNo");

                    tvName.setText(name);
                    etName.setText(name);
                    tvMatricNo.setText(matricNo);
                    etMatricNo.setText(matricNo);
                    tvEmail.setText(document.getString("email"));

                } else {
                    Log.d(TAG, "No such document");
                }
            }).addOnFailureListener(e -> Log.d(TAG, "get failed with ", e));
        } else {
            finish();
        }
    }

    private void toggleEditMode() {
        isEditMode = !isEditMode;
        setMode(isEditMode);
    }

    private void setMode(boolean editMode) {
        if (editMode) {
            btnEditMode.setText("Cancel");
            btnSave.setVisibility(View.VISIBLE);
            btnBack.setVisibility(View.GONE);

            tvName.setVisibility(View.GONE);
            tvMatricNo.setVisibility(View.GONE);
            etName.setVisibility(View.VISIBLE);
            etMatricNo.setVisibility(View.VISIBLE);
            etName.setText(tvName.getText());
            etMatricNo.setText(tvMatricNo.getText());
        } else {
            btnEditMode.setText("Edit Profile");
            btnSave.setVisibility(View.GONE);
            btnBack.setVisibility(View.VISIBLE);

            tvName.setVisibility(View.VISIBLE);
            tvMatricNo.setVisibility(View.VISIBLE);
            etName.setVisibility(View.GONE);
            etMatricNo.setVisibility(View.GONE);
        }
    }

    private void saveProfileChanges() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) return;
        String newName = etName.getText().toString().trim();
        String newMatricNo = etMatricNo.getText().toString().trim();
        if (newName.isEmpty() || newMatricNo.isEmpty()) {
            Toast.makeText(this, "Fields cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }
        DocumentReference userRef = db.collection("users").document(currentUser.getUid());
        userRef.update("name", newName, "matricNo", newMatricNo)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(ProfileActivity.this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
                    tvName.setText(newName);
                    tvMatricNo.setText(newMatricNo);
                    toggleEditMode();
                })
                .addOnFailureListener(e -> Toast.makeText(ProfileActivity.this, "Failed to update profile.", Toast.LENGTH_SHORT).show());
    }
}
