package com.fittrack.backend.service;

import com.fittrack.backend.dto.*;
import com.fittrack.backend.entity.*;
import com.fittrack.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Egzersiz tanimlari, kullanici rutinleri ve otomatik tonaj hesaplamali antrenman kayitlarini yonetir.
 */
@Service
@RequiredArgsConstructor
public class WorkoutService {

    private final ExerciseRepository exerciseRepository;
    private final WorkoutRoutineRepository routineRepository;
    private final WorkoutLogRepository logRepository;
    private final UserRepository userRepository;

    // --- EGZERSIZ ISLEMLERI ---
    public Exercise createExercise(ExerciseRequest request) {
        if (exerciseRepository.existsByNameIgnoreCase(request.getName())) {
            throw new RuntimeException("Bu egzersiz sistemde zaten kayitli!");
        }
        Exercise exercise = Exercise.builder()
                .name(request.getName())
                .muscleGroup(request.getMuscleGroup())
                .description(request.getDescription())
                .build();
        return exerciseRepository.save(exercise);
    }

    public void deleteRoutine(String userEmail, Long routineId) {
        User user = getUserByEmail(userEmail);
        WorkoutRoutine routine = routineRepository.findById(routineId)
                .orElseThrow(() -> new RuntimeException("Antrenman rutini bulunamadi!"));
        if (!routine.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Sadece kendi rutininizi silebilirsiniz!");
        }
        routineRepository.delete(routine);
    }

    public List<Exercise> getAllExercises() {
        return exerciseRepository.findAll();
    }

    // --- ANTRENMAN RUTINI ISLEMLERI ---
    public WorkoutRoutine createRoutine(String userEmail, RoutineRequest request) {
        User user = getUserByEmail(userEmail);
        WorkoutRoutine routine = WorkoutRoutine.builder()
                .name(request.getName())
                .description(request.getDescription())
                .user(user)
                .build();
        return routineRepository.save(routine);
    }

    public List<WorkoutRoutine> getUserRoutines(String userEmail) {
        User user = getUserByEmail(userEmail);
        return routineRepository.findByUserId(user.getId());
    }

    // --- ANTRENMAN LOG (TONAJ HESAPLAMA) ISLEMLERI ---
    public WorkoutLogResponse logWorkout(String userEmail, WorkoutLogRequest request) {
        User user = getUserByEmail(userEmail);

        Exercise exercise = exerciseRepository.findById(request.getExerciseId())
                .orElseThrow(() -> new RuntimeException("Egzersiz bulunamadi!"));

        WorkoutRoutine routine = null;
        if (request.getRoutineId() != null) {
            routine = routineRepository.findById(request.getRoutineId())
                    .orElseThrow(() -> new RuntimeException("Antrenman rutini bulunamadi!"));
            if (!routine.getUser().getId().equals(user.getId())) {
                throw new RuntimeException("Bu rutine erisim yetkiniz yok!");
            }
        }

        WorkoutLog log = WorkoutLog.builder()
                .user(user)
                .routine(routine)
                .exercise(exercise)
                .sets(request.getSets())
                .reps(request.getReps())
                .weight(request.getWeight())
                .build();

        WorkoutLog savedLog = logRepository.save(log);
        return mapToResponse(savedLog);
    }

    public List<WorkoutLogResponse> getUserWorkoutLogs(String userEmail) {
        User user = getUserByEmail(userEmail);
        return logRepository.findByUserIdOrderByWorkoutDateDesc(user.getId())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public void deleteWorkoutLog(String userEmail, Long logId) {
        User user = getUserByEmail(userEmail);
        WorkoutLog log = logRepository.findById(logId)
                .orElseThrow(() -> new RuntimeException("Antrenman kaydi bulunamadi!"));

        if (!log.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Sadece kendi kaydinizi silebilirsiniz!");
        }
        logRepository.delete(log);
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Kullanici bulunamadi!"));
    }

    private WorkoutLogResponse mapToResponse(WorkoutLog log) {
        return WorkoutLogResponse.builder()
                .id(log.getId())
                .routineName(log.getRoutine() != null ? log.getRoutine().getName() : "Serbest Antrenman")
                .exerciseName(log.getExercise().getName())
                .muscleGroup(log.getExercise().getMuscleGroup())
                .sets(log.getSets())
                .reps(log.getReps())
                .weight(log.getWeight())
                .totalVolume(log.getTotalVolume())
                .workoutDate(log.getWorkoutDate())
                .build();
    }
}