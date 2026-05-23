package com.fitness.tracker.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;

import com.fitness.tracker.dto.WorkoutItemDTO;
import com.fitness.tracker.dto.WorkoutSessionDTO;
import com.fitness.tracker.dto.WorkoutSessionPatchRequest;
import com.fitness.tracker.dto.WorkoutSessionRequest;
import com.fitness.tracker.model.WorkoutItem;
import com.fitness.tracker.model.WorkoutSession;
import com.fitness.tracker.repository.WorkoutSessionRepository;

@Service
@Transactional
public class WorkoutSessionService {

    private final WorkoutSessionRepository workoutSessionRepository;

    public WorkoutSessionService(WorkoutSessionRepository workoutSessionRepository) {
        this.workoutSessionRepository = workoutSessionRepository;
    }

    // Create a new workout session for a user
    public WorkoutSessionDTO createWorkoutSession(Long userId, WorkoutSessionRequest dto) {
        
        WorkoutSession session = new WorkoutSession();

        session.setUserId(userId);
        session.setSessionType(dto.sessionType());
        session.setDate(dto.date());

        List<WorkoutItem> items = dto.workoutItems()
            .stream()
            .map(workoutItemRequest -> {
                WorkoutItem item = new WorkoutItem();
                item.setExerciseType(workoutItemRequest.exerciseType());
                item.setDurationMinutes(workoutItemRequest.durationMinutes());
                item.setCaloriesBurned(workoutItemRequest.caloriesBurned());
                item.setWorkoutSession(session);
                return item;
            })
            .toList();

        session.setWorkoutItems(items);

        WorkoutSession savedWorkoutSession = workoutSessionRepository.save(session);
        return toWorkoutSessionDTO(savedWorkoutSession);
    }

    // Get a workout session by its ID for a specific user
    public Optional<WorkoutSessionDTO> getWorkoutSessionById(Long userId, Long id) {
        
        return workoutSessionRepository.findById(id)
            .filter(w -> w.getUserId().equals(userId))
            .map(this::toWorkoutSessionDTO);
    }

    // Get all workout sessions for a user, with optional filtering by session type and date range
    public List<WorkoutSessionDTO> getWorkoutSessionsByUserId(Long userId, String sessionType, LocalDate startDate, LocalDate endDate) {
        
        List<WorkoutSession> sessions;

        if(sessionType != null && !sessionType.isBlank() && startDate != null && endDate != null) {
            sessions = workoutSessionRepository.findByUserIdAndSessionTypeIgnoreCaseAndDateBetween(userId, sessionType, startDate, endDate);

        } else if(sessionType != null && !sessionType.isBlank() && (startDate != null || endDate != null)) {
            sessions = workoutSessionRepository.findBySessionTypeIgnoreCaseAndUserId(sessionType, userId);

        } else if(startDate != null && endDate != null) {
            sessions = workoutSessionRepository.findByUserIdAndDateBetween(userId, startDate, endDate);

        } else {
            sessions = workoutSessionRepository.findByUserId(userId);
        }

        return sessions.stream().map(this::toWorkoutSessionDTO).toList();
    }

    // Update an existing workout session for a user
    public Optional<WorkoutSessionDTO> updateWorkoutSession(Long userId, Long id, WorkoutSessionRequest dto) {

        return workoutSessionRepository.findById(id)
            .filter(w -> w.getUserId().equals(userId))
            .map(session -> {
                session.setSessionType(dto.sessionType());

                session.setDate(dto.date());

                session.getWorkoutItems().clear();

                List<WorkoutItem> items = dto.workoutItems()
                    .stream()
                    .map(workoutItemRequest -> {
                        WorkoutItem item = new WorkoutItem();
                        item.setExerciseType(workoutItemRequest.exerciseType());
                        item.setDurationMinutes(workoutItemRequest.durationMinutes());
                        item.setCaloriesBurned(workoutItemRequest.caloriesBurned());
                        item.setWorkoutSession(session);
                        return item;
                    })
                    .toList();

                session.setWorkoutItems(items);

                WorkoutSession updatedWorkoutSession = workoutSessionRepository.save(session);
                return toWorkoutSessionDTO(updatedWorkoutSession);
            });
    }

    // Partially update an existing workout session for a user
    public Optional<WorkoutSessionDTO> patchWorkoutSession(Long userId, Long id, WorkoutSessionPatchRequest dto) {
        
        return workoutSessionRepository.findById(id)
            .filter(w -> w.getUserId().equals(userId))
            .map(session -> {

                if(dto.sessionType() != null && !dto.sessionType().isBlank()) {
                    session.setSessionType(dto.sessionType());
                }

                if(dto.date() != null) {
                    session.setDate(dto.date());
                }

                if(dto.workoutItems() != null) {
                    dto.workoutItems().forEach(itemPatch -> {
                        session.getWorkoutItems()
                            .stream()
                            .filter(existing -> existing.getId().equals(itemPatch.id()))
                            .findFirst()
                            .ifPresent(existing -> {
                                if(itemPatch.exerciseType() != null) {
                                    existing.setExerciseType(itemPatch.exerciseType());
                                }

                                if(itemPatch.durationMinutes() != null) {
                                    existing.setDurationMinutes(itemPatch.durationMinutes());
                                }

                                if(itemPatch.caloriesBurned() != null) {
                                    existing.setCaloriesBurned(itemPatch.caloriesBurned());
                                }
                            });
                    });
                }

                WorkoutSession updatedSession = workoutSessionRepository.save(session);
                return toWorkoutSessionDTO(updatedSession);
            });
    }

    // Delete a workout session by its ID for a specific user
    public boolean deleteWorkoutSession(Long userId, Long id) {

        return workoutSessionRepository.findById(id)
            .filter(w -> w.getUserId().equals(userId))
            .map(session -> {
                workoutSessionRepository.delete(session);
                return true;
            })
            .orElse(false);
    }

    // Helper methods to convert between entities and DTOs
    private WorkoutItemDTO toWorkoutItemDTO(WorkoutItem item) {
        
        return new WorkoutItemDTO(
            item.getId(),
            item.getExerciseType(),
            item.getDurationMinutes(),
            item.getCaloriesBurned()
        );
    }

    // Helper method to convert a WorkoutSession entity to a WorkoutSessionDTO, including total calories calculation
    private WorkoutSessionDTO toWorkoutSessionDTO(WorkoutSession session) {

        List<WorkoutItemDTO> items = session.getWorkoutItems()
            .stream()
            .map(this::toWorkoutItemDTO)
            .toList();

        Double totalCalories = session.getWorkoutItems()
            .stream()
            .mapToDouble(WorkoutItem::getCaloriesBurned)
            .sum();

        return new WorkoutSessionDTO(
            session.getId(),
            session.getUserId(),
            session.getSessionType(),
            session.getDate(),
            totalCalories,
            items
        );
    }
}