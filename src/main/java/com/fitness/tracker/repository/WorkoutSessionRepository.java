package com.fitness.tracker.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.fitness.tracker.model.WorkoutSession;

@Repository
public interface WorkoutSessionRepository extends JpaRepository<WorkoutSession, Long> {

    public List<WorkoutSession> findByUserId(Long userId);

    public List<WorkoutSession> findBySessionTypeIgnoreCaseAndUserId(String sessionType, Long userId);

    public List<WorkoutSession> findByUserIdAndDateBetween(Long userId, LocalDate startDate, LocalDate endDate);

    public List<WorkoutSession> findByUserIdAndSessionTypeIgnoreCaseAndDateBetween(Long userId, String sessionType, LocalDate startDate, LocalDate endDate);
}