package com.fitness.tracker.dto;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record WorkoutSessionRequest (
    @NotBlank
    String sessionType,

    @NotNull
    LocalDate date,
    
    List<WorkoutItemRequest> workoutItems
) { }