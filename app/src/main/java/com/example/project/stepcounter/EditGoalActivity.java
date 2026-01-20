package com.example.project.stepcounter;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.project.BaseActivity;
import com.example.project.R;

public class EditGoalActivity extends BaseActivity {

    private EditText goalNameEdit, stepGoalEdit;
    private Button updateBtn, deleteBtn;
    private dbHelper dbHelper;
    private String originalGoalName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_goal);

        dbHelper = new dbHelper(this);

        goalNameEdit = findViewById(R.id.goalNameEdit);
        stepGoalEdit = findViewById(R.id.stepGoalEdit);
        updateBtn = findViewById(R.id.updateBtn);
        deleteBtn = findViewById(R.id.deleteBtn);

        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("goal_name")) {
            originalGoalName = intent.getStringExtra("goal_name");
            loadGoalDetails(originalGoalName);
        } else {
            Toast.makeText(this, "No goal selected", Toast.LENGTH_SHORT).show();
            finish();
        }

        updateBtn.setOnClickListener(v -> {
            String newName = goalNameEdit.getText().toString().trim();
            String stepsStr = stepGoalEdit.getText().toString().trim();

            if (newName.isEmpty() || stepsStr.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                int steps = Integer.parseInt(stepsStr);
                boolean success = dbHelper.updateGoal(originalGoalName, newName, steps);

                if (success) {
                    Intent result = new Intent();
                    result.putExtra("refresh", true);
                    setResult(RESULT_OK, result);
                    finish();
                } else {
                    Toast.makeText(this, "Failed to update goal", Toast.LENGTH_SHORT).show();
                }
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Invalid step number", Toast.LENGTH_SHORT).show();
            }
        });

        deleteBtn.setOnClickListener(v -> {
            boolean success = dbHelper.deleteGoal(originalGoalName);

            if (success) {
                Intent result = new Intent();
                result.putExtra("refresh", true);
                setResult(RESULT_OK, result);
                finish();
            } else {
                Toast.makeText(this, "Failed to delete goal", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadGoalDetails(String goalName) {
        String[] details = dbHelper.getGoalDetails(goalName);
        if (details != null) {
            goalNameEdit.setText(details[0]);
            stepGoalEdit.setText(details[1]);
        }
    }

    @Override
    protected void onDestroy() {
        dbHelper.close();
        super.onDestroy();
    }
}
