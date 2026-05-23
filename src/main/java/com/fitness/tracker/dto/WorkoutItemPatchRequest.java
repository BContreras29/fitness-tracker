package com.fitness.tracker.dto;

public record WorkoutItemPatchRequest (
    Long id,
    String exerciseType,
    Double durationMinutes,
    Double caloriesBurned
) { }