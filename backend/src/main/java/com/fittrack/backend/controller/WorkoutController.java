package com.fittrack.backend.controller;

import com.fittrack.backend.dto.*;
import com.fittrack.backend.entity.Exercise;
import com.fittrack.backend.entity.WorkoutRoutine;
import com.fittrack.backend.service.WorkoutService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Egzersiz, antrenman rutini ve tonaj hesaplamali antrenman kaydi (CRUD) API uclari.
 */
@RestController
@RequestMapping("/api/workouts")
@RequiredArgsConstructor
public class WorkoutController {

    private final WorkoutService workoutService;

    // 1. Yeni Egzersiz Ekleme (POST /api/workouts/exercises)
    @PostMapping("/exercises")
    public ResponseEntity<Exercise> createExercise(@Valid @RequestBody ExerciseRequest request) {
        return ResponseEntity.ok(workoutService.createExercise(request));
    }

    // 2. Tum Egzersizleri Listeleme (GET /api/workouts/exercises)
    @GetMapping("/exercises")
    public ResponseEntity<List<Exercise>> getAllExercises() {
        return ResponseEntity.ok(workoutService.getAllExercises());
    }

    // 3. Kullaniciya Ozel Rutin Olusturma (POST /api/workouts/routines)
    @PostMapping("/routines")
    public ResponseEntity<WorkoutRoutine> createRoutine(
            Authentication authentication,
            @Valid @RequestBody RoutineRequest request) {
        return ResponseEntity.ok(workoutService.createRoutine(authentication.getName(), request));
    }

    // 4. Kullanicinin Rutinlerini Getirme (GET /api/workouts/routines)
    @GetMapping("/routines")
    public ResponseEntity<List<WorkoutRoutine>> getUserRoutines(Authentication authentication) {
        return ResponseEntity.ok(workoutService.getUserRoutines(authentication.getName()));
    }

    // 5. Antrenman Kaydi Girme & Otomatik Tonaj Hesaplama (POST /api/workouts/logs)
    @PostMapping("/logs")
    public ResponseEntity<WorkoutLogResponse> logWorkout(
            Authentication authentication,
            @Valid @RequestBody WorkoutLogRequest request) {
        return ResponseEntity.ok(workoutService.logWorkout(authentication.getName(), request));
    }

    // 6. Kullanicinin Antrenman Gecmisini Listeleme (GET /api/workouts/logs)
    @GetMapping("/logs")
    public ResponseEntity<List<WorkoutLogResponse>> getUserLogs(Authentication authentication) {
        return ResponseEntity.ok(workoutService.getUserWorkoutLogs(authentication.getName()));
    }

    // 7. Antrenman Kaydi Silme (DELETE /api/workouts/logs/{id})
    @DeleteMapping("/logs/{id}")
    public ResponseEntity<String> deleteWorkoutLog(
            Authentication authentication,
            @PathVariable Long id) {
        workoutService.deleteWorkoutLog(authentication.getName(), id);
        return ResponseEntity.ok("Antrenman kaydi basariyla silindi.");
    }
    // Rutin Silme (DELETE /api/workouts/routines/{id})
    @DeleteMapping("/routines/{id}")
    public ResponseEntity<String> deleteRoutine(
            Authentication authentication,
            @PathVariable Long id) {
        workoutService.deleteRoutine(authentication.getName(), id);
        return ResponseEntity.ok("Antrenman rutini basariyla silindi.");
    }
    @GetMapping("/progress")
    public ResponseEntity<MuscleProgressResponse> getMuscleProgress(
            Authentication authentication,
            @RequestParam(defaultValue = "ALL") String muscleGroup) {
        return ResponseEntity.ok(workoutService.getMuscleProgressHistory(authentication.getName(), muscleGroup));
    }
}