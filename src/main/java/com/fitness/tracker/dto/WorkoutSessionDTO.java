package com.fitness.tracker.dto;

import java.time.LocalDate;
import java.util.List;

public record WorkoutSessionDTO (
    Long id,
    Long userId,
    String sessionType,
    LocalDate date,
    Double totalCaloriesBurned,
    List<WorkoutItemDTO> workoutItems
) { }