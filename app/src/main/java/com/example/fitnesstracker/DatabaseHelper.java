package com.example.fitnesstracker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "fitness_tracker.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_NAME = "fitness_entries";
    private static final String COL_ID = "id";
    private static final String COL_EXERCISE = "exercise_type";
    private static final String COL_DURATION = "duration";
    private static final String COL_CALORIES = "calories";
    private static final String COL_STEPS = "steps";
    private static final String COL_DATE = "date";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_NAME + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_EXERCISE + " TEXT, " +
                COL_DURATION + " INTEGER, " +
                COL_CALORIES + " INTEGER, " +
                COL_STEPS + " INTEGER, " +
                COL_DATE + " TEXT)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    public static String getTodayDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        return sdf.format(Calendar.getInstance().getTime());
    }

    public void addEntry(String exerciseType, int duration, int calories, int steps) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_EXERCISE, exerciseType);
        values.put(COL_DURATION, duration);
        values.put(COL_CALORIES, calories);
        values.put(COL_STEPS, steps);
        values.put(COL_DATE, getTodayDate());
        db.insert(TABLE_NAME, null, values);
        db.close();
    }

    public List<FitnessModel> getTodayEntries() {
        List<FitnessModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String today = getTodayDate();
        Cursor cursor = db.query(TABLE_NAME, null, COL_DATE + "=?",
                new String[]{today}, null, null, COL_ID + " DESC");

        if (cursor.moveToFirst()) {
            do {
                FitnessModel entry = new FitnessModel(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_EXERCISE)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_DURATION)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_CALORIES)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_STEPS)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE))
                );
                list.add(entry);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public int getTodayTotalSteps() {
        return getDaySum(COL_STEPS, getTodayDate());
    }

    public int getTodayTotalCalories() {
        return getDaySum(COL_CALORIES, getTodayDate());
    }

    public int getTodayTotalDuration() {
        return getDaySum(COL_DURATION, getTodayDate());
    }

    private int getDaySum(String column, String date) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT SUM(" + column + ") FROM " + TABLE_NAME + " WHERE " + COL_DATE + "=?",
                new String[]{date});
        int total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return total;
    }

    public void deleteEntry(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_NAME, COL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }

    // ===== NAYE FUNCTIONS — WEEKLY DATA KE LIYE =====

    public List<Integer> getLast7DaysSteps() {
        return getLast7DaysSum(COL_STEPS);
    }

    public List<Integer> getLast7DaysCalories() {
        return getLast7DaysSum(COL_CALORIES);
    }

    private List<Integer> getLast7DaysSum(String column) {
        List<Integer> result = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        Calendar baseCal = Calendar.getInstance();

        for (int i = 6; i >= 0; i--) {
            Calendar dayCal = (Calendar) baseCal.clone();
            dayCal.add(Calendar.DAY_OF_YEAR, -i);
            String dateStr = sdf.format(dayCal.getTime());
            result.add(getDaySum(column, dateStr));
        }
        return result;
    }

    public List<String> getLast7DaysLabels() {
        List<String> labels = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("EEE", Locale.getDefault());
        Calendar baseCal = Calendar.getInstance();

        for (int i = 6; i >= 0; i--) {
            Calendar dayCal = (Calendar) baseCal.clone();
            dayCal.add(Calendar.DAY_OF_YEAR, -i);
            labels.add(sdf.format(dayCal.getTime()));
        }
        return labels;
    }

    public int getWeeklyTotalSteps() {
        int sum = 0;
        for (int v : getLast7DaysSteps()) sum += v;
        return sum;
    }

    public int getWeeklyTotalCalories() {
        int sum = 0;
        for (int v : getLast7DaysCalories()) sum += v;
        return sum;
    }
}