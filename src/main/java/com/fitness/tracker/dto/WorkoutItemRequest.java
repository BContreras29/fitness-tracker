package com.fitness.tracker.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record WorkoutItemRequest (
    @NotBlank
    String exerciseType,

    @NotNull
    Double durationMinutes,

    @NotNull
    Double caloriesBurned
) { }