package com.fitness.tracker.dto;

import java.time.LocalDate;
import java.util.List;

public record WorkoutSessionPatchRequest (
    String sessionType,
    LocalDate date,
    List<WorkoutItemPatchRequest> workoutItems
) { }