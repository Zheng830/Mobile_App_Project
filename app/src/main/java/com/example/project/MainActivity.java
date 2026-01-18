package com.example.project;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.project.lostfound.LostFound;
import com.example.project.stepcounter.stepCounter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class MainActivity extends BaseActivity {

    private Button btnLogout;
    private Button btnUser;
    private Button btnStepCounter;
    private Button btnLostFound;
    private FirebaseAuth mAuth;
    private static final String TAG ="MainActivity";
    private RecyclerView challengeRecyclerView;
    private ChallengeAdapter challengeAdapter;
    private List<Challenge> challengeList;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();
        btnUser = findViewById(R.id.btnUser);
        btnLogout = findViewById(R.id.btnLogout);
        btnStepCounter = findViewById(R.id.btnStepCounter);
        btnLostFound = findViewById(R.id.btnLostFound);
        //logout button
        btnLogout.setOnClickListener(v ->{
            mAuth.signOut();
            Toast.makeText(MainActivity.this, "You have been logged out", Toast.LENGTH_SHORT).show();
            navigateToLogin();
        });

        //user profile button
        btnUser.setOnClickListener(v ->{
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

        //for challenge card
        db = FirebaseFirestore.getInstance();
        challengeList = new ArrayList<>();
        //setup recycler view
        challengeRecyclerView = findViewById(R.id.challengesRecyclerView);
        challengeRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        //setup adapter
        challengeAdapter = new ChallengeAdapter(this, challengeList);
        challengeRecyclerView.setAdapter(challengeAdapter);

        loadDailyChallenges();
    }
    //if user is logout, prevent them from entering main
    @Override
    protected void onStart(){
        super.onStart();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            navigateToLogin();
        }
    }
    //function to redirect to login
    private void navigateToLogin(){
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void loadDailyChallenges(){
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int dayOfYear = calendar.get(Calendar.DAY_OF_YEAR);
        int dailySeed = (year * 1000) + dayOfYear;

        db.collection("challenges")
                .whereGreaterThanOrEqualTo("randomId", dailySeed)
                .orderBy("randomId")
                .limit(3)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        challengeList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Challenge challenge = document.toObject(Challenge.class);
                            challengeList.add(challenge);
                        }

                        if (challengeList.size() < 3) {
                            int needed = 3 - challengeList.size();
                            db.collection("challenges")
                                    .orderBy("randomId")
                                    .limit(needed)
                                    .get()
                                    .addOnSuccessListener(nextTask -> {
                                        for (QueryDocumentSnapshot document : nextTask) {
                                            Challenge challenge = document.toObject(Challenge.class);
                                            if (!challengeList.contains(challenge)) {
                                                challengeList.add(challenge);
                                            }
                                        }
                                        challengeAdapter.notifyDataSetChanged();
                                    });
                        } else {
                            challengeAdapter.notifyDataSetChanged();
                        }
                    } else {
                        android.util.Log.w(TAG, "Error getting documents.", task.getException());
                    }
                });
    }
}