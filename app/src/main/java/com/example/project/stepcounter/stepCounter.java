package com.example.project.stepcounter;

import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.project.BaseActivity;
import com.example.project.R;

import java.util.ArrayList;

public class stepCounter extends BaseActivity {

    private SensorManager sensorManager;
    private Sensor stepSensor;
    private TextView stepCountText;
    private LinearLayout goalsLayout;
    private Button createGoalButton;
    private Button shareButton;
    private Button refreshButton;
    private dbHelper dbHelper;
    private int stepCount = 0;
    private int baseStepCount = 0;
    private boolean isFirstSensorUpdate = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stepcounter);

        stepCountText = findViewById(R.id.stepCountText);
        goalsLayout = findViewById(R.id.goalsLayout);
        createGoalButton = findViewById(R.id.createGoalButton);
        shareButton = findViewById(R.id.shareButton);
        refreshButton = findViewById(R.id.refreshButton);

        dbHelper = new dbHelper(this);

        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);

        if (stepSensor == null) {
            stepCountText.setText("Step sensor not available");
            createGoalButton.setEnabled(false);
            shareButton.setEnabled(false);
            refreshButton.setEnabled(false);
        }

        if (savedInstanceState != null) {
            stepCount = savedInstanceState.getInt("stepCount", 0);
            baseStepCount = savedInstanceState.getInt("baseStepCount", 0);
            isFirstSensorUpdate = savedInstanceState.getBoolean("isFirstSensorUpdate", true);
            stepCountText.setText(stepCount + " steps");
        }

        createGoalButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, create_activity.class);
            startActivityForResult(intent, 1);
        });

        shareButton.setOnClickListener(v -> {
            String shareText = "I've walked " + stepCount + " steps today!";

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "My Step Count");

            Intent chooser = Intent.createChooser(shareIntent, "Share via");
            if (shareIntent.resolveActivity(getPackageManager()) != null) {
                startActivity(chooser);
            }
        });

        refreshButton.setOnClickListener(v -> {
            // Reset to 0
            stepCount = 0;
            baseStepCount = 0;
            isFirstSensorUpdate = true;

            stepCountText.setText("0 steps");

            Toast.makeText(this, "Step counter reset to 0", Toast.LENGTH_SHORT).show();
        });

        loadGoalsFromDatabase();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("stepCount", stepCount);
        outState.putInt("baseStepCount", baseStepCount);
        outState.putBoolean("isFirstSensorUpdate", isFirstSensorUpdate);
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        stepCount = savedInstanceState.getInt("stepCount", 0);
        baseStepCount = savedInstanceState.getInt("baseStepCount", 0);
        isFirstSensorUpdate = savedInstanceState.getBoolean("isFirstSensorUpdate", true);
        stepCountText.setText(stepCount + " steps");
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if ((requestCode == 1 || requestCode == 2) && resultCode == RESULT_OK) {
            loadGoalsFromDatabase();
        }
    }

    private void loadGoalsFromDatabase() {
        ArrayList<String> goals = dbHelper.getAllGoals();
        displayGoals(goals);
    }

    private void displayGoals(ArrayList<String> goals) {
        goalsLayout.removeAllViews();
        for (String goal : goals) {
            String goalName = goal.split(" - ")[0];

            TextView goalText = new TextView(this);
            goalText.setText(goal);
            goalText.setTextSize(16);
            goalText.setPadding(10, 10, 10, 10);
            goalText.setClickable(true);
            goalText.setFocusable(true);
            goalText.setBackgroundResource(android.R.drawable.list_selector_background);

            goalText.setOnClickListener(v -> {
                Intent intent = new Intent(this, EditGoalActivity.class);
                intent.putExtra("goal_name", goalName);
                startActivityForResult(intent, 2); // Use different request code
            });

            goalsLayout.addView(goalText);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (stepSensor != null) {
            sensorManager.registerListener(this, stepSensor, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_STEP_COUNTER) {
            int totalSteps = (int) event.values[0];

            if (isFirstSensorUpdate) {
                baseStepCount = totalSteps;
                isFirstSensorUpdate = false;
            }
            stepCount = totalSteps - baseStepCount;

            stepCountText.setText(stepCount + " steps");
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    @Override
    protected void onDestroy() {
        dbHelper.close();
        super.onDestroy();
    }
}
