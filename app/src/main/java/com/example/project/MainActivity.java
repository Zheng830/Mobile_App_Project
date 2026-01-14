package com.example.project;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.content.Intent;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;


import com.example.project.lostfound.LostFound;
import com.example.project.stepcounter.stepCounter;


//Simple Homepage. Need further redesign. Give feedback if any
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        Button stepCounterButton = findViewById(R.id.stepCounterButton);
        stepCounterButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, stepCounter.class);
                startActivity(intent);
            }
        });


        Button lostFoundButton = findViewById(R.id.lostFoundButton);
        lostFoundButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, LostFound.class);
                startActivity(intent);
            }
        });

        Button placeholderButton1 = findViewById(R.id.placeholderButton1);
        placeholderButton1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

            }
        });

        Button placeholderButton2 = findViewById(R.id.placeholderButton2);
        placeholderButton2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
            }
        });

        Button placeholderButton3 = findViewById(R.id.placeholderButton3);
        placeholderButton3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

            }
        });

        Button placeholderButton4 = findViewById(R.id.placeholderButton4);
        placeholderButton4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

            }
        });
    }
}
