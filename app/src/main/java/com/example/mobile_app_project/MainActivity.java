package com.example.mobile_app_project;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.project.NewsActivity;
import com.example.project.TimetableActivity;

public class MainActivity extends AppCompatActivity {
    Button btnTimetable, btnNews;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // EdgeToEdge Padding Fix
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        btnTimetable = findViewById(R.id.btnOpenTimetable);
        btnNews = findViewById(R.id.btnOpenNews);

        // EXPLICIT INTENTS
        btnTimetable.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, TimetableActivity.class)));
        btnNews.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, NewsActivity.class)));
    }
}