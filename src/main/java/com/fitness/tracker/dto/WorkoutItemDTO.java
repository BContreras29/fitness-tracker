package com.fitness.tracker.dto;

public record WorkoutItemDTO (
    Long id,
    String exerciseType,
    Double durationMinutes,
    Double caloriesBurned
) { }