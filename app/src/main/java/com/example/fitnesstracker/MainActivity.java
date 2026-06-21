package com.example.fitnesstracker;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private FitnessAdapter adapter;

    private TextView tvStepsValue, tvCaloriesValue, tvDurationValue;
    private ProgressBar progressSteps, progressCalories;

    private TextView tvWeeklyStepsValue, tvWeeklyCaloriesValue;
    private BarChartView barChartView;

    private static final int STEPS_GOAL = 10000;
    private static final int CALORIES_GOAL = 500;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);

        tvStepsValue = findViewById(R.id.tvStepsValue);
        tvCaloriesValue = findViewById(R.id.tvCaloriesValue);
        tvDurationValue = findViewById(R.id.tvDurationValue);
        progressSteps = findViewById(R.id.progressSteps);
        progressCalories = findViewById(R.id.progressCalories);

        tvWeeklyStepsValue = findViewById(R.id.tvWeeklyStepsValue);
        tvWeeklyCaloriesValue = findViewById(R.id.tvWeeklyCaloriesValue);
        barChartView = findViewById(R.id.barChartView);

        Button btnAddEntry = findViewById(R.id.btnAddEntry);
        RecyclerView recyclerView = findViewById(R.id.recyclerView);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new FitnessAdapter(dbHelper.getTodayEntries(), entry -> {
            dbHelper.deleteEntry(entry.getId());
            refreshData();
            Toast.makeText(this, "Entry deleted", Toast.LENGTH_SHORT).show();
        });
        recyclerView.setAdapter(adapter);

        btnAddEntry.setOnClickListener(v -> showAddEntryDialog());

        refreshData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshData();
    }

    private void showAddEntryDialog() {
        View dialogView = LayoutInflater.from(this)
                .inflate(R.layout.dialog_add_entry, null);

        EditText etExerciseType = dialogView.findViewById(R.id.etExerciseType);
        EditText etDuration = dialogView.findViewById(R.id.etDuration);
        EditText etCalories = dialogView.findViewById(R.id.etCalories);
        EditText etSteps = dialogView.findViewById(R.id.etSteps);

        new AlertDialog.Builder(this)
                .setTitle("Log Fitness Activity")
                .setView(dialogView)
                .setPositiveButton("Save", (dialog, which) -> {
                    String exerciseType = etExerciseType.getText().toString().trim();
                    String durationStr = etDuration.getText().toString().trim();
                    String caloriesStr = etCalories.getText().toString().trim();
                    String stepsStr = etSteps.getText().toString().trim();

                    if (exerciseType.isEmpty()) {
                        Toast.makeText(this, "Please enter exercise type", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int duration = durationStr.isEmpty() ? 0 : Integer.parseInt(durationStr);
                    int calories = caloriesStr.isEmpty() ? 0 : Integer.parseInt(caloriesStr);
                    int steps = stepsStr.isEmpty() ? 0 : Integer.parseInt(stepsStr);

                    dbHelper.addEntry(exerciseType, duration, calories, steps);
                    refreshData();
                    Toast.makeText(this, "Activity logged!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void refreshData() {
        int totalSteps = dbHelper.getTodayTotalSteps();
        int totalCalories = dbHelper.getTodayTotalCalories();
        int totalDuration = dbHelper.getTodayTotalDuration();

        tvStepsValue.setText(totalSteps + " / " + STEPS_GOAL);
        tvCaloriesValue.setText(totalCalories + " / " + CALORIES_GOAL + " kcal");
        tvDurationValue.setText(totalDuration + " min today");

        progressSteps.setMax(STEPS_GOAL);
        progressSteps.setProgress(Math.min(totalSteps, STEPS_GOAL));

        progressCalories.setMax(CALORIES_GOAL);
        progressCalories.setProgress(Math.min(totalCalories, CALORIES_GOAL));

        List<FitnessModel> todayEntries = dbHelper.getTodayEntries();
        adapter.updateList(todayEntries);

        refreshWeeklyData();
    }

    private void refreshWeeklyData() {
        int weeklySteps = dbHelper.getWeeklyTotalSteps();
        int weeklyCalories = dbHelper.getWeeklyTotalCalories();

        tvWeeklyStepsValue.setText("Steps: " + weeklySteps + " total this week");
        tvWeeklyCaloriesValue.setText("Calories: " + weeklyCalories + " kcal this week");

        List<Integer> last7DaysSteps = dbHelper.getLast7DaysSteps();
        List<String> last7DaysLabels = dbHelper.getLast7DaysLabels();
        barChartView.setData(last7DaysSteps, last7DaysLabels);
    }
}