package com.fittrack.backend.service;

import com.fittrack.backend.dto.*;
import com.fittrack.backend.entity.*;
import com.fittrack.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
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

    // --- ANTRENMAN LOG (TONAJ HESAPLAMA + PR ALGILAMA) ISLEMLERI ---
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

        // 1. Yeni kayit eklenmeden once bu egzersizdeki eski en iyi agirlik ve tonaji bul
        List<WorkoutLog> previousLogs = logRepository.findByUserIdOrderByWorkoutDateDesc(user.getId())
                .stream()
                .filter(l -> l.getExercise().getId().equals(exercise.getId()))
                .toList();

        double prevMaxWeight = previousLogs.stream()
                .mapToDouble(l -> l.getWeight() != null ? l.getWeight() : 0.0)
                .max()
                .orElse(0.0);

        double prevMaxVolume = previousLogs.stream()
                .mapToDouble(l -> l.getTotalVolume() != null ? l.getTotalVolume() : 0.0)
                .max()
                .orElse(0.0);

        // 2. Yeni kaydi olustur ve kaydet
        WorkoutLog log = WorkoutLog.builder()
                .user(user)
                .routine(routine)
                .exercise(exercise)
                .sets(request.getSets())
                .reps(request.getReps())
                .weight(request.getWeight())
                .build();

        WorkoutLog savedLog = logRepository.save(log);

        // 3. Kaydedilen degerleri eski rekorlarla kiyasla
        double currentVolume = savedLog.getTotalVolume() != null
                ? savedLog.getTotalVolume()
                : (request.getSets() * request.getReps() * request.getWeight());

        boolean isWeightPR = !previousLogs.isEmpty() && request.getWeight() > prevMaxWeight;
        boolean isVolumePR = !previousLogs.isEmpty() && currentVolume > prevMaxVolume;

        String prMsg = null;
        if (isWeightPR && isVolumePR) {
            prMsg = "DOUBLE PR! Yeni Agirlik (" + request.getWeight() + " kg) ve Tonaj (" + currentVolume + " kg) Rekoru!";
        } else if (isWeightPR) {
            prMsg = "NEW WEIGHT PR! Eski rekor: " + prevMaxWeight + " kg -> Yeni: " + request.getWeight() + " kg";
        } else if (isVolumePR) {
            prMsg = "NEW VOLUME PR! Eski tonaj: " + prevMaxVolume + " kg -> Yeni: " + currentVolume + " kg";
        }

        WorkoutLogResponse response = mapToResponse(savedLog);
        response.setNewWeightPR(isWeightPR);
        response.setNewVolumePR(isVolumePR);
        response.setPreviousMaxWeight(prevMaxWeight);
        response.setPrBannerMessage(prMsg);
        return response;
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
    public MuscleProgressResponse getMuscleProgressHistory(String userEmail, String muscleGroup) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("Kullanici bulunamadi!"));

        // Grafigin soldan saga (eskiden yeniye) cizilmesi icin tarihe gore artan sirala
        List<WorkoutLog> filteredLogs = logRepository.findByUserIdOrderByWorkoutDateDesc(user.getId())
                .stream()
                .filter(log -> muscleGroup == null || muscleGroup.equalsIgnoreCase("ALL")
                        || log.getExercise().getMuscleGroup().equalsIgnoreCase(muscleGroup))
                .sorted(Comparator.comparing(WorkoutLog::getWorkoutDate))
                .toList();

        List<MuscleProgressPointDto> points = new ArrayList<>();
        double previousVolume = 0.0;
        double peakVolume = 0.0;

        for (int i = 0; i < filteredLogs.size(); i++) {
            WorkoutLog log = filteredLogs.get(i);
            double vol = log.getTotalVolume() != null ? log.getTotalVolume() : 0.0;
            double weight = log.getWeight() != null ? log.getWeight() : 0.0;

            if (vol > peakVolume) {
                peakVolume = vol;
            }

            double changePct = 0.0;
            if (i > 0 && previousVolume > 0) {
                changePct = Math.round(((vol - previousVolume) / previousVolume) * 10000.0) / 100.0;
            }

            points.add(MuscleProgressPointDto.builder()
                    .date(log.getWorkoutDate() != null ? log.getWorkoutDate().toLocalDate() : LocalDate.now())
                    .exerciseName(log.getExercise().getName())
                    .totalVolumeKg(vol)
                    .maxWeightKg(weight)
                    .changePercentage(changePct)
                    .build());

            previousVolume = vol;
        }

        double currentVol = points.isEmpty() ? 0.0 : points.get(points.size() - 1).getTotalVolumeKg();
        double firstVol = points.isEmpty() ? 0.0 : points.get(0).getTotalVolumeKg();
        double overallTrend = (points.size() > 1 && firstVol > 0)
                ? Math.round(((currentVol - firstVol) / firstVol) * 10000.0) / 100.0
                : 0.0;

        return MuscleProgressResponse.builder()
                .muscleGroup(muscleGroup == null ? "ALL" : muscleGroup)
                .currentVolumeKg(currentVol)
                .allTimePeakVolumeKg(peakVolume)
                .overallTrendPercentage(overallTrend)
                .historyPoints(points)
                .build();
    }

}