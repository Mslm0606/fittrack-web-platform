package com.fittrack.backend.service;

import com.fittrack.backend.dto.DashboardResponse;
import com.fittrack.backend.entity.NutritionLog;
import com.fittrack.backend.entity.User;
import com.fittrack.backend.entity.WorkoutLog;
import com.fittrack.backend.repository.NutritionLogRepository;
import com.fittrack.backend.repository.UserRepository;
import com.fittrack.backend.repository.WorkoutLogRepository;
import com.fittrack.backend.repository.WorkoutRoutineRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Kullanicinin antrenman hacmi, kas grubu dagilimi, gunluk ortalama makro/kalori analizlerini
 * ve aktif istikrar serisini (Combo Streak) hesaplar.
 */
@Service
@RequiredArgsConstructor
public class DashboardService {

    private final UserRepository userRepository;
    private final WorkoutLogRepository workoutLogRepository;
    private final WorkoutRoutineRepository routineRepository;
    private final NutritionLogRepository nutritionLogRepository;

    public DashboardResponse getUserDashboard(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("Kullanici bulunamadi!"));

        // 1. Antrenman Verileri
        List<WorkoutLog> workoutLogs = workoutLogRepository.findByUserIdOrderByWorkoutDateDesc(user.getId());
        int routineCount = routineRepository.findByUserId(user.getId()).size();

        double totalVolume = workoutLogs.stream()
                .mapToDouble(log -> log.getTotalVolume() != null ? log.getTotalVolume() : 0.0)
                .sum();

        // Kas grubuna gore toplam tonaj gruplamasi (Orn: Chest -> 1200.0)
        Map<String, Double> volumeByMuscle = workoutLogs.stream()
                .collect(Collectors.groupingBy(
                        log -> log.getExercise().getMuscleGroup(),
                        Collectors.summingDouble(log -> log.getTotalVolume() != null ? log.getTotalVolume() : 0.0)
                ));

        // 2. Beslenme Verileri
        List<NutritionLog> nutritionLogs = nutritionLogRepository.findByUserId(user.getId());
        LocalDate today = LocalDate.now();

        double todayCalories = nutritionLogs.stream()
                .filter(log -> today.equals(log.getLogDate()))
                .mapToDouble(log -> log.getCalories() != null ? log.getCalories() : 0.0)
                .sum();

        // Kayit girilen benzersiz gun sayisi (Sifira bolunme hatasini onlemek icin en az 1)
        long distinctDays = nutritionLogs.stream()
                .map(NutritionLog::getLogDate)
                .distinct()
                .count();

        double avgCalories = 0.0;
        double avgProtein = 0.0;
        double avgCarbs = 0.0;
        double avgFat = 0.0;

        if (distinctDays > 0) {
            double totalCal = nutritionLogs.stream().mapToDouble(l -> l.getCalories() != null ? l.getCalories() : 0.0).sum();
            double totalPro = nutritionLogs.stream().mapToDouble(l -> l.getProteinGrams() != null ? l.getProteinGrams() : 0.0).sum();
            double totalCarb = nutritionLogs.stream().mapToDouble(l -> l.getCarbsGrams() != null ? l.getCarbsGrams() : 0.0).sum();
            double totalFat = nutritionLogs.stream().mapToDouble(l -> l.getFatGrams() != null ? l.getFatGrams() : 0.0).sum();

            avgCalories = roundToTwoDecimals(totalCal / distinctDays);
            avgProtein = roundToTwoDecimals(totalPro / distinctDays);
            avgCarbs = roundToTwoDecimals(totalCarb / distinctDays);
            avgFat = roundToTwoDecimals(totalFat / distinctDays);
        }

        // 3. Combo Streak (Istikrar Serisi) Hesabi
        int streakDays = calculateActiveStreakDays(workoutLogs, nutritionLogs);
        double multiplier = streakDays >= 7 ? 1.25 : (streakDays >= 3 ? 1.10 : 1.0);
        String streakBanner = streakDays >= 7
                ? "UNSTOPPABLE! (" + streakDays + " Gunluk Seri - 1.25x Bonus Aktif)"
                : (streakDays >= 3
                ? "ON FIRE! (" + streakDays + " Gunluk Seri - 1.10x Bonus Aktif)"
                : streakDays + " Gunluk Seri (3 Gune ulas, 1.10x carpan kazan!)");

        return DashboardResponse.builder()
                .userFullName(user.getFirstName() + " " + user.getLastName())
                .totalWorkoutSessions(workoutLogs.size())
                .totalRoutinesCount(routineCount)
                .allTimeTotalVolumeKg(roundToTwoDecimals(totalVolume))
                .volumeByMuscleGroup(volumeByMuscle)
                .trackedNutritionDays((int) distinctDays)
                .todayCalories(roundToTwoDecimals(todayCalories))
                .dailyAverageCalories(avgCalories)
                .dailyAverageProteinGrams(avgProtein)
                .dailyAverageCarbsGrams(avgCarbs)
                .dailyAverageFatGrams(avgFat)
                .currentStreakDays(streakDays)
                .streakMultiplier(multiplier)
                .streakStatusBanner(streakBanner)
                .build();
    }

    private int calculateActiveStreakDays(List<WorkoutLog> workouts, List<NutritionLog> nutritions) {
        Set<LocalDate> activeDates = new HashSet<>();
        workouts.forEach(w -> {
            if (w.getWorkoutDate() != null) activeDates.add(w.getWorkoutDate().toLocalDate());
        });
        nutritions.forEach(n -> {
            if (n.getLogDate() != null) activeDates.add(n.getLogDate());
        });

        int streak = 0;
        LocalDate checkDate = LocalDate.now();

        if (!activeDates.contains(checkDate)) {
            checkDate = checkDate.minusDays(1);
        }

        while (activeDates.contains(checkDate)) {
            streak++;
            checkDate = checkDate.minusDays(1);
        }
        return streak;
    }

    private double roundToTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}