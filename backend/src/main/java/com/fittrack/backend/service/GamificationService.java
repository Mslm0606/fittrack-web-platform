package com.fittrack.backend.service;

import com.fittrack.backend.dto.RankLevelResponse;
import com.fittrack.backend.entity.User;
import com.fittrack.backend.entity.WorkoutLog;
import com.fittrack.backend.repository.UserRepository;
import com.fittrack.backend.repository.WorkoutLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GamificationService {

    private final UserRepository userRepository;
    private final WorkoutLogRepository workoutLogRepository;

    // Her 250 kg son 3 antrenman ortalama tonaji = 1 Level
    private static final double VOLUME_PER_LEVEL = 250.0;
    private static final List<String> TRACKED_MUSCLES = List.of("Chest", "Back", "Legs", "Shoulders", "Arms");

    public RankLevelResponse calculateUserRankAndLevels(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("Kullanici bulunamadi!"));

        // Loglar tarihe gore yeniden eskiye sirali gelir
        List<WorkoutLog> allLogs = workoutLogRepository.findByUserIdOrderByWorkoutDateDesc(user.getId());

        Map<String, Integer> muscleLevels = new LinkedHashMap<>();
        Map<String, Double> muscleRecentAvgVolume = new LinkedHashMap<>();

        int totalLevel = 0;

        for (String muscle : TRACKED_MUSCLES) {
            // Ilgili kas grubunun son 3 antrenman kaydini al (Level Up / Level Down dinamigi icin)
            List<WorkoutLog> recentLogs = allLogs.stream()
                    .filter(log -> log.getExercise().getMuscleGroup().equalsIgnoreCase(muscle))
                    .limit(3)
                    .collect(Collectors.toList());

            if (recentLogs.isEmpty()) {
                muscleLevels.put(muscle, 1);
                muscleRecentAvgVolume.put(muscle, 0.0);
                totalLevel += 1;
            } else {
                double avgVolume = recentLogs.stream()
                        .mapToDouble(log -> log.getTotalVolume() != null ? log.getTotalVolume() : 0.0)
                        .average()
                        .orElse(0.0);

                double roundedAvg = Math.round(avgVolume * 100.0) / 100.0;
                // Agirlik artarsa level yukselir, son 3 antrenmanda agirlik duserse level duser (minimum Level 1)
                int calculatedLevel = Math.max(1, (int) (roundedAvg / VOLUME_PER_LEVEL) + 1);

                muscleLevels.put(muscle, calculatedLevel);
                muscleRecentAvgVolume.put(muscle, roundedAvg);
                totalLevel += calculatedLevel;
            }
        }

        String currentRank = determineRank(totalLevel);
        String nextRank = determineNextRank(totalLevel);
        int levelsNeeded = calculateLevelsToNextRank(totalLevel);

        // Kas Dengesi ve Simetri Skoru Hesabi
        int maxMuscleLvl = Collections.max(muscleLevels.values());
        int minMuscleLvl = Collections.min(muscleLevels.values());
        String weakestMuscle = muscleLevels.entrySet().stream()
                .min(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("Legs");

        int symmetryPct;
        String physiqueTitle;

        if (maxMuscleLvl <= 1) {
            symmetryPct = 100;
            physiqueTitle = "Fresh Starter (Dengeli Baslangic)";
        } else {
            double ratio = (double) minMuscleLvl / maxMuscleLvl;
            symmetryPct = (int) Math.max(20, Math.min(100, Math.round(ratio * 100)));

            if (symmetryPct >= 80) {
                physiqueTitle = "Aesthetic Symmetry (Kusursuz Oran)";
            } else if (weakestMuscle.equalsIgnoreCase("Legs") && maxMuscleLvl - minMuscleLvl >= 3) {
                physiqueTitle = "Top-Heavy Warning (No Skip Leg Day!)";
            } else {
                physiqueTitle = "Asymmetric Build (Odak Bolgesi: " + weakestMuscle + ")";
            }
        }

        return RankLevelResponse.builder()
                .userFullName(user.getFirstName() + " " + user.getLastName())
                .overallLevel(totalLevel)
                .rankTitle(currentRank)
                .nextRankTitle(nextRank)
                .levelsToNextRank(levelsNeeded)
                .muscleGroupLevels(muscleLevels)
                .muscleGroupRecentAvgVolume(muscleRecentAvgVolume)
                .symmetryPercentage(symmetryPct)
                .physiqueTitle(physiqueTitle)
                .weakestMuscleGroup(weakestMuscle)
                .build();
    }

    private String determineRank(int level) {
        if (level >= 35) return "Master Olympia";
        if (level >= 25) return "Diamond Titan";
        if (level >= 15) return "Platinum Beast";
        if (level >= 10) return "Gold Grinder";
        if (level >= 5) return "Silver Athlete";
        return "Bronze Lifter";
    }

    private String determineNextRank(int level) {
        if (level >= 35) return "MAX RANK";
        if (level >= 25) return "Master Olympia";
        if (level >= 15) return "Diamond Titan";
        if (level >= 10) return "Platinum Beast";
        if (level >= 5) return "Gold Grinder";
        return "Silver Athlete";
    }

    private int calculateLevelsToNextRank(int level) {
        if (level >= 35) return 0;
        if (level >= 25) return 35 - level;
        if (level >= 15) return 25 - level;
        if (level >= 10) return 15 - level;
        if (level >= 5) return 10 - level;
        return 5 - level;
    }
}