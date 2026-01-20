package com.example.project.lostfound;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.project.BaseActivity;
import com.example.project.R;

public class AddItemActivity extends BaseActivity {

    private EditText editTextName, editTextDescription, editTextPhone;
    private Button btnPublish;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_item);

        editTextName = findViewById(R.id.editTextName);
        editTextDescription = findViewById(R.id.editTextDescription);
        editTextPhone = findViewById(R.id.editTextPhone);
        btnPublish = findViewById(R.id.btnPublish);

        dbHelper = new DatabaseHelper(this);

        btnPublish.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = editTextName.getText().toString().trim();
                String description = editTextDescription.getText().toString().trim();
                String phone = editTextPhone.getText().toString().trim();

                if (!name.isEmpty() && !phone.isEmpty()) {
                    long id = dbHelper.addItem(name, description, phone);
                    if (id != -1) {
                        Toast.makeText(AddItemActivity.this, "Item published successfully", Toast.LENGTH_SHORT).show();
                        Intent resultIntent = new Intent();
                        setResult(RESULT_OK, resultIntent);
                        finish();
                    }
                } else {
                    Toast.makeText(AddItemActivity.this, "Please enter item name and phone number", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @Override
    protected void onDestroy() {
        dbHelper.close();
        super.onDestroy();
    }
}
