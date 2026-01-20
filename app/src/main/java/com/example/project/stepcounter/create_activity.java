package com.example.project.stepcounter;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.project.BaseActivity;
import com.example.project.R;

public class create_activity extends BaseActivity {

    private EditText goalName, stepGoal;
    private dbHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_goal);

        dbHelper = new dbHelper(this);
        goalName = findViewById(R.id.goalName);
        stepGoal = findViewById(R.id.stepGoal);
        Button createBtn = findViewById(R.id.createBtn);

        createBtn.setOnClickListener(v -> {
            String name = goalName.getText().toString().trim();
            String stepsStr = stepGoal.getText().toString().trim();

            if (name.isEmpty() || stepsStr.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                int steps = Integer.parseInt(stepsStr);
                boolean success = dbHelper.addGoal(name, steps);

                if (success) {
                    Intent result = new Intent();
                    result.putExtra("refresh", true);
                    setResult(RESULT_OK, result);
                    finish();
                } else {
                    Toast.makeText(this, "Failed to save goal", Toast.LENGTH_SHORT).show();
                }
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Invalid step number", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        dbHelper.close();
        super.onDestroy();
    }
}
