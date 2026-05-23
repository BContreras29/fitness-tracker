package com.fitness.tracker.controller;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fitness.tracker.dto.WorkoutSessionDTO;
import com.fitness.tracker.dto.WorkoutSessionPatchRequest;
import com.fitness.tracker.dto.WorkoutSessionRequest;
import com.fitness.tracker.service.WorkoutSessionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/{userId}/workouts")
public class WorkoutController {

    private final WorkoutSessionService workoutSessionService;

    public WorkoutController(WorkoutSessionService workoutSessionService) {
        this.workoutSessionService = workoutSessionService;
    }

    // Create a new workout session for a user
    @PostMapping
    public ResponseEntity<WorkoutSessionDTO> postWorkout(@PathVariable Long userId, @RequestBody @Valid WorkoutSessionRequest dto) {

        WorkoutSessionDTO createdSession = workoutSessionService.createWorkoutSession(userId, dto);

        return ResponseEntity.created(URI.create(String.format("/%d/workouts/%d", userId, createdSession.id()))).body(createdSession);
    }

    // Get a workout session by its ID for a specific user
    @GetMapping("/{id}")
    public ResponseEntity<WorkoutSessionDTO> getSessionsById(@PathVariable Long userId, @PathVariable Long id) {

        return workoutSessionService.getWorkoutSessionById(userId, id)
            .map(ResponseEntity::ok) // If the session is found, return it with 200 OK
            .orElse(ResponseEntity.notFound().build()); // If the session is not found or does not belong to the user, return 404 Not Found
    }

    // Get all workout sessions for a user, with optional filtering by session type and date range
    @GetMapping
    public ResponseEntity<List<WorkoutSessionDTO>> getSessionsByUserId(
        @PathVariable Long userId, 
        @RequestParam(required = false) String sessionType,
        @RequestParam(required = false) LocalDate startDate,
        @RequestParam(required = false) LocalDate endDate) {

        List<WorkoutSessionDTO> sessions = workoutSessionService.getWorkoutSessionsByUserId(userId, sessionType, startDate, endDate);

        return ResponseEntity.ok(sessions);
    }

    // Update an existing workout session for a user (full update)
    @PutMapping("/{id}")
    public ResponseEntity<WorkoutSessionDTO> putSession(@PathVariable Long userId, @PathVariable Long id, @RequestBody @Valid WorkoutSessionRequest dto) {
        
        return workoutSessionService.updateWorkoutSession(userId, id, dto)
            .map(ResponseEntity::ok) // If the session is found and updated, return it with 200 OK
            .orElse(ResponseEntity.notFound().build()); // If the session is not found or does not belong to the user, return 404 Not Found
    }

    // Partially update an existing workout session for a user
    @PatchMapping("/{id}")
    public ResponseEntity<WorkoutSessionDTO> patchSession(@PathVariable Long userId, @PathVariable Long id, @RequestBody WorkoutSessionPatchRequest dto) {
        
        return workoutSessionService.patchWorkoutSession(userId, id, dto)
            .map(ResponseEntity::ok) // If the session is found and updated, return it with 200 OK
            .orElse(ResponseEntity.notFound().build()); // If the session is not found or does not belong to the user, return 404 Not Found
    }

    // Delete a workout session by its ID for a specific user
    @DeleteMapping("/{id}")
    public ResponseEntity<Boolean> deleteSession(@PathVariable Long userId, @PathVariable Long id) {
        
        boolean deleted = workoutSessionService.deleteWorkoutSession(userId, id);

        if(!deleted) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(true);
    }
}
