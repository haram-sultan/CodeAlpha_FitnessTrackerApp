package com.example.fitnesstracker;

public class FitnessRecord {

    int id;

    String exercise;

    String duration;

    String calories;

    String date;

    public FitnessRecord(int id,
                         String exercise,
                         String duration,
                         String calories,
                         String date) {

        this.id = id;

        this.exercise = exercise;

        this.duration = duration;

        this.calories = calories;

        this.date = date;

    }

    public int getId() {

        return id;

    }

    public String getExercise() {

        return exercise;

    }

    public String getDuration() {

        return duration;

    }

    public String getCalories() {

        return calories;

    }

    public String getDate() {

        return date;

    }

}