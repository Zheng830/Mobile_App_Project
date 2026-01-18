package com.example.project.stepcounter;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class dbHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "stepcounter.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_GOALS = "goals";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_GOAL_NAME = "goal_name";
    private static final String COLUMN_STEP_GOAL = "step_goal";

    public dbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_GOALS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_GOAL_NAME + " TEXT, " +
                COLUMN_STEP_GOAL + " INTEGER)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_GOALS);
        onCreate(db);
    }

    public boolean updateGoal(String oldName, String newName, int newStepGoal) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_GOAL_NAME, newName);
        values.put(COLUMN_STEP_GOAL, newStepGoal);

        int result = db.update(TABLE_GOALS, values, COLUMN_GOAL_NAME + " = ?",
                new String[]{oldName});
        db.close();
        return result > 0;
    }

    public String[] getGoalDetails(String goalName) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] details = new String[2];

        Cursor cursor = db.query(TABLE_GOALS,
                new String[]{COLUMN_GOAL_NAME, COLUMN_STEP_GOAL},
                COLUMN_GOAL_NAME + " = ?",
                new String[]{goalName},
                null, null, null);

        if (cursor.moveToFirst()) {
            details[0] = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_GOAL_NAME));
            details[1] = String.valueOf(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_STEP_GOAL)));
        } else {
            details = null;
        }

        cursor.close();
        db.close();
        return details;
    }

    public boolean addGoal(String goalName, int stepGoal) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_GOAL_NAME, goalName);
        values.put(COLUMN_STEP_GOAL, stepGoal);

        long result = db.insert(TABLE_GOALS, null, values);
        db.close();
        return result != -1;
    }

    public ArrayList<String> getAllGoals() {
        ArrayList<String> goals = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_GOALS, null);

        if (cursor.moveToFirst()) {
            do {
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_GOAL_NAME));
                int steps = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_STEP_GOAL));
                goals.add(name + " - " + steps + " steps");
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return goals;
    }

    public boolean deleteGoal(String goalName) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_GOALS, COLUMN_GOAL_NAME + " = ?", new String[]{goalName});
        db.close();
        return result > 0;
    }
}
