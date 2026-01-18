package com.example.mobile_app_project;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class AddNewsActivity extends AppCompatActivity {

    EditText titleInput, descInput;
    Button saveBtn;
    FirebaseFirestore db;
    // Removed FirebaseAuth because you don't have a login page

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_news);

        // Make sure these IDs match your XML exactly!
        titleInput = findViewById(R.id.titleInput);
        descInput = findViewById(R.id.descriptionInput);
        saveBtn = findViewById(R.id.saveBtn);

        db = FirebaseFirestore.getInstance();

        saveBtn.setOnClickListener(v -> saveNews());

        // Handle Back Button if it exists
        if (findViewById(R.id.btn_back_add) != null) {
            findViewById(R.id.btn_back_add).setOnClickListener(v -> finish());
        }
    }

    void saveNews() {
        String title = titleInput.getText().toString();
        String desc = descInput.getText().toString();

        if (TextUtils.isEmpty(title) || TextUtils.isEmpty(desc)) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> newsMap = new HashMap<>();
        newsMap.put("title", title);
        newsMap.put("description", desc);
        newsMap.put("timestamp", System.currentTimeMillis());

        // --- THE TRICK ---
        // Since we have no login, we hardcode the ID.
        // This marks the post as "Created by the App"
        newsMap.put("userId", "student_admin");

        db.collection("news").add(newsMap)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Posted Successfully!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}