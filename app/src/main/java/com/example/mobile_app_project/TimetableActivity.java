package com.example.mobile_app_project;

import android.app.TimePickerDialog;
import android.database.Cursor;
import android.graphics.Color;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class TimetableActivity extends AppCompatActivity implements SensorEventListener {

    DatabaseHelper myDb; // <--- CHANGED: Removed the old package prefix
    EditText editSubject, editTime, editId;
    TextView tvSelectedDate;
    Button btnAdd, btnUpdate, btnDelete, btnBack;
    CalendarView calendarView;
    LinearLayout mainLayout;

    RecyclerView recyclerView;
    TimetableAdapter adapter;
    ArrayList<String> ids, subjects, times;

    // Sensors
    private SensorManager sensorManager;
    private Sensor lightSensor, proximitySensor;

    // Stores the currently selected date string (e.g. "12/01/2026")
    String selectedDateString;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_timetable);

        // Top Back Arrow
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // <--- CHANGED: Removed the old package prefix here too
        myDb = new DatabaseHelper(this);

        // UI Init
        editSubject = findViewById(R.id.et_subject);
        editTime = findViewById(R.id.et_time);
        editId = findViewById(R.id.et_id);
        tvSelectedDate = findViewById(R.id.tvSelectedDate);
        btnAdd = findViewById(R.id.btn_add);
        btnUpdate = findViewById(R.id.btn_update);
        btnDelete = findViewById(R.id.btn_delete);
        btnBack = findViewById(R.id.btn_back);
        calendarView = findViewById(R.id.calendarView);
        mainLayout = findViewById(R.id.mainLayout);
        recyclerView = findViewById(R.id.recyclerTimetable);

        // 1. Set Default Date to Today
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        selectedDateString = sdf.format(new Date(calendarView.getDate()));
        tvSelectedDate.setText("Schedule for: " + selectedDateString);

        // 2. Handle Calendar Clicks
        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            // Note: month is 0-11, so we add 1
            selectedDateString = dayOfMonth + "/" + (month + 1) + "/" + year;
            tvSelectedDate.setText("Schedule for: " + selectedDateString);
            loadDataForDate(selectedDateString); // Refresh list for this new date
            clearFields();
        });

        // 3. TIME PICKER LOGIC
        editTime.setOnClickListener(v -> {
            Calendar currentTime = Calendar.getInstance();
            int hour = currentTime.get(Calendar.HOUR_OF_DAY);
            int minute = currentTime.get(Calendar.MINUTE);

            TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                    (view, selectedHour, selectedMinute) -> {
                        String amPm = (selectedHour >= 12) ? "PM" : "AM";
                        int hour12 = (selectedHour > 12) ? selectedHour - 12 : selectedHour;
                        if (hour12 == 0) hour12 = 12; // Handle 12 AM/PM

                        String timeText = String.format(Locale.getDefault(), "%02d:%02d %s", hour12, selectedMinute, amPm);
                        editTime.setText(timeText);
                    }, hour, minute, false);
            timePickerDialog.show();
        });

        // 4. ADD BUTTON
        btnAdd.setOnClickListener(v -> {
            String subject = editSubject.getText().toString();
            String time = editTime.getText().toString();

            if(subject.isEmpty() || time.isEmpty()) {
                Toast.makeText(this, "Please enter Subject and Time!", Toast.LENGTH_SHORT).show();
            } else {
                if(myDb.addEvent(subject, time, selectedDateString)) {
                    Toast.makeText(this, "Event Added!", Toast.LENGTH_SHORT).show();
                    loadDataForDate(selectedDateString);
                    clearFields();
                }
            }
        });

        // 5. UPDATE BUTTON
        btnUpdate.setOnClickListener(v -> {
            if(myDb.updateEvent(editId.getText().toString(), editSubject.getText().toString(), editTime.getText().toString(), selectedDateString)) {
                Toast.makeText(this, "Updated!", Toast.LENGTH_SHORT).show();
                loadDataForDate(selectedDateString);
                clearFields();
            }
        });

        // 6. DELETE BUTTON
        btnDelete.setOnClickListener(v -> {
            if(myDb.deleteEvent(editId.getText().toString()) > 0) {
                Toast.makeText(this, "Deleted!", Toast.LENGTH_SHORT).show();
                loadDataForDate(selectedDateString);
                clearFields();
            }
        });

        btnBack.setOnClickListener(v -> finish());

        // Sensors Init
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT);
        proximitySensor = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY);

        // Initial Load
        loadDataForDate(selectedDateString);
    }

    // Load ONLY events that match the selected date
    private void loadDataForDate(String date) {
        ids = new ArrayList<>();
        subjects = new ArrayList<>();
        times = new ArrayList<>();

        Cursor cursor = myDb.getEventsByDate(date);
        while (cursor.moveToNext()) {
            ids.add(cursor.getString(0));
            subjects.add(cursor.getString(1));
            times.add(cursor.getString(2));
        }

        adapter = new TimetableAdapter(this, ids, subjects, times, (id, subject, time) -> {
            editId.setText(id);
            editSubject.setText(subject);
            editTime.setText(time);
        });

        recyclerView.setAdapter(adapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
    }

    private void clearFields() {
        editId.setText("");
        editSubject.setText("");
        editTime.setText("");
    }

    // --- SENSOR LOGIC ---
    @Override
    protected void onResume() {
        super.onResume();
        if (lightSensor != null) sensorManager.registerListener(this, lightSensor, SensorManager.SENSOR_DELAY_NORMAL);
        if (proximitySensor != null) sensorManager.registerListener(this, proximitySensor, SensorManager.SENSOR_DELAY_NORMAL);
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        // PROXIMITY SENSOR (Lecture Mode)
        if (event.sensor.getType() == Sensor.TYPE_PROXIMITY) {
            if (event.values[0] < proximitySensor.getMaximumRange()) {
                mainLayout.setBackgroundColor(Color.BLACK);
                calendarView.setVisibility(View.INVISIBLE);
                findViewById(R.id.recyclerTimetable).setVisibility(View.INVISIBLE);

                // Hide inputs so they are not usable in "Pocket Mode"
                editSubject.setVisibility(View.INVISIBLE);
                editTime.setVisibility(View.INVISIBLE);

                setTitle("Lecture Mode");
            } else {
                // Restore visibility when "Far"
                calendarView.setVisibility(View.VISIBLE);
                findViewById(R.id.recyclerTimetable).setVisibility(View.VISIBLE);
                editSubject.setVisibility(View.VISIBLE);
                editTime.setVisibility(View.VISIBLE);

                setTitle("Timetable");
            }
        }

        // LIGHT SENSOR (Dark Mode) - Only runs if Proximity isn't active
        if (event.sensor.getType() == Sensor.TYPE_LIGHT) {
            if (calendarView.getVisibility() == View.VISIBLE) {
                if (event.values[0] < 10) {
                    // DARK MODE
                    mainLayout.setBackgroundColor(Color.DKGRAY);

                    editSubject.setTextColor(Color.WHITE);
                    editTime.setTextColor(Color.WHITE);
                    editSubject.setHintTextColor(Color.LTGRAY);
                    editTime.setHintTextColor(Color.LTGRAY);
                    tvSelectedDate.setTextColor(Color.WHITE);
                } else {
                    // LIGHT MODE
                    mainLayout.setBackgroundColor(Color.WHITE);

                    editSubject.setTextColor(Color.BLACK);
                    editTime.setTextColor(Color.BLACK);
                    editSubject.setHintTextColor(Color.GRAY);
                    editTime.setHintTextColor(Color.GRAY);
                    tvSelectedDate.setTextColor(Color.BLACK);
                }
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}
}