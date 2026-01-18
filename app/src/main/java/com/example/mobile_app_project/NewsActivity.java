package com.example.mobile_app_project;

import android.content.Intent;
import android.net.Uri; // <--- REQUIRED for opening websites
import android.os.Bundle;
import android.util.Log;
import android.widget.Button; // <--- Added for your buttons
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import java.util.ArrayList;

public class NewsActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    FloatingActionButton fabAdd;
    Button btnPortal, btnBack; // <--- Added variables for your new buttons

    FirebaseFirestore db;
    ArrayList<String> ids, titles, descs;
    ArrayList<Integer> isUserFlags;
    NewsAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_news);

        // 1. Initialize Views (Link to XML IDs)
        recyclerView = findViewById(R.id.recyclerViewNews);
        fabAdd = findViewById(R.id.fab_add_news);
        btnPortal = findViewById(R.id.btnPortalNews); // Matches your XML ID
        btnBack = findViewById(R.id.btn_back_news);   // Matches your XML ID

        db = FirebaseFirestore.getInstance();

        // 2. Setup Lists
        ids = new ArrayList<>();
        titles = new ArrayList<>();
        descs = new ArrayList<>();
        isUserFlags = new ArrayList<>();

        // 3. Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NewsAdapter(this, ids, titles, descs, isUserFlags, this::deleteNews);
        recyclerView.setAdapter(adapter);

        // --- BUTTON LOGIC ---

        // A. Add News (Explicit Intent)
        fabAdd.setOnClickListener(v -> {
            startActivity(new Intent(NewsActivity.this, AddNewsActivity.class));
        });

        // B. Check Portal (IMPLICIT INTENT) <--- RUBRIC REQUIREMENT ✅
        btnPortal.setOnClickListener(v -> {
            // This URL opens the English version of the UMPSA site you provided
            String url = "https://www.umpsa.edu.my/en";
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(browserIntent);
        });

        // C. Back Button (Closes this screen)
        btnBack.setOnClickListener(v -> {
            finish(); // Returns to the Main Menu
        });

        // 4. Start Live Data
        startListeningForNews();
    }

    private void startListeningForNews() {
        final String myFakeId = "student_admin";

        db.collection("news")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Log.e("FirestoreError", "Listen failed.", error);
                        return;
                    }

                    ids.clear();
                    titles.clear();
                    descs.clear();
                    isUserFlags.clear();

                    if (value != null) {
                        for (DocumentSnapshot document : value) {
                            ids.add(document.getId());
                            titles.add(document.getString("title"));
                            descs.add(document.getString("description"));

                            String postOwnerId = document.getString("userId");

                            if (postOwnerId != null && postOwnerId.equals(myFakeId)) {
                                isUserFlags.add(1); // Show Delete Button
                            } else {
                                isUserFlags.add(0); // Hide Delete Button
                            }
                        }
                    }
                    adapter.notifyDataSetChanged();
                });
    }

    private void deleteNews(String id) {
        db.collection("news").document(id).delete()
                .addOnSuccessListener(aVoid -> Toast.makeText(this, "Deleted!", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}