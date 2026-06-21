package com.example.fitnesstracker;

public class FitnessModel {
    private int id;
    private String exerciseType;
    private int durationMinutes;
    private int caloriesBurned;
    private int steps;
    private String date;

    public FitnessModel(int id, String exerciseType, int durationMinutes, int caloriesBurned, int steps, String date) {
        this.id = id;
        this.exerciseType = exerciseType;
        this.durationMinutes = durationMinutes;
        this.caloriesBurned = caloriesBurned;
        this.steps = steps;
        this.date = date;
    }

    public int getId() { return id; }
    public String getExerciseType() { return exerciseType; }
    public int getDurationMinutes() { return durationMinutes; }
    public int getCaloriesBurned() { return caloriesBurned; }
    public int getSteps() { return steps; }
    public String getDate() { return date; }
}