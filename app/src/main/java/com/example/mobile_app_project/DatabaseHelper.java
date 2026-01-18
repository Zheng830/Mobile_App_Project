package com.example.mobile_app_project;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "Campus.db";
    public static final int DATABASE_VERSION = 2;

    // --- TABLE 1: NEWS ---
    public static final String TABLE_NEWS = "news_table";
    public static final String COL_1 = "ID";
    public static final String COL_2 = "TITLE";
    public static final String COL_3 = "DESCRIPTION";
    public static final String COL_4 = "IS_USER_FLAG";

    // --- TABLE 2: TIMETABLE ---
    public static final String TABLE_TIMETABLE = "timetable_table";
    public static final String COL_T_ID = "ID";
    public static final String COL_T_SUBJECT = "SUBJECT";
    public static final String COL_T_TIME = "TIME";
    public static final String COL_T_DATE = "DATE";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create News Table
        db.execSQL("create table " + TABLE_NEWS + " (ID INTEGER PRIMARY KEY AUTOINCREMENT, TITLE TEXT, DESCRIPTION TEXT, IS_USER_FLAG INTEGER)");
        // Create Timetable Table
        db.execSQL("create table " + TABLE_TIMETABLE + " (ID INTEGER PRIMARY KEY AUTOINCREMENT, SUBJECT TEXT, TIME TEXT, DATE TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NEWS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TIMETABLE);
        onCreate(db);
    }

    // ==========================================
    //              NEWS METHODS
    // ==========================================
    public boolean insertNews(String title, String description) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_2, title);
        contentValues.put(COL_3, description);
        contentValues.put(COL_4, 1);
        long result = db.insert(TABLE_NEWS, null, contentValues);
        return result != -1;
    }

    public boolean updateNews(String id, String title, String description) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_2, title);
        contentValues.put(COL_3, description);
        db.update(TABLE_NEWS, contentValues, "ID = ?", new String[] { id });
        return true;
    }

    public Integer deleteNews(String id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_NEWS, "ID = ?", new String[] { id });
    }

    // ==========================================
    //            TIMETABLE METHODS
    // ==========================================

    // 1. ADD EVENT
    public boolean addEvent(String subject, String time, String date) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_T_SUBJECT, subject);
        contentValues.put(COL_T_TIME, time);
        contentValues.put(COL_T_DATE, date);
        long result = db.insert(TABLE_TIMETABLE, null, contentValues);
        return result != -1;
    }

    // 2. UPDATE EVENT (The error was looking for this!)
    public boolean updateEvent(String id, String subject, String time, String date) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_T_SUBJECT, subject);
        contentValues.put(COL_T_TIME, time);
        contentValues.put(COL_T_DATE, date);
        db.update(TABLE_TIMETABLE, contentValues, "ID = ?", new String[] { id });
        return true;
    }

    // 3. DELETE EVENT
    public Integer deleteEvent(String id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_TIMETABLE, "ID = ?", new String[] { id });
    }

    // 4. GET EVENTS BY DATE
    public Cursor getEventsByDate(String date) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_TIMETABLE + " WHERE DATE = ?", new String[]{date});
    }
}