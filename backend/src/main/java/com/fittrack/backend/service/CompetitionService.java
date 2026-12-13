package com.fittrack.backend.service;

import com.fittrack.backend.dto.LeaderboardEntryDto;
import com.fittrack.backend.dto.RankLevelResponse;
import com.fittrack.backend.dto.WeeklyCompetitionResponse;
import com.fittrack.backend.entity.Exercise;
import com.fittrack.backend.entity.User;
import com.fittrack.backend.entity.WorkoutLog;
import com.fittrack.backend.repository.ExerciseRepository;
import com.fittrack.backend.repository.UserRepository;
import com.fittrack.backend.repository.WorkoutLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.IsoFields;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CompetitionService {

    private final UserRepository userRepository;
    private final WorkoutLogRepository workoutLogRepository;
    private final ExerciseRepository exerciseRepository;
    private final GamificationService gamificationService;

    public WeeklyCompetitionResponse getWeeklyLeagueLeaderboard(String userEmail) {
        User currentUser = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("Kullanici bulunamadi!"));

        RankLevelResponse myRankInfo = gamificationService.calculateUserRankAndLevels(userEmail);
        String targetLeague = myRankInfo.getRankTitle();

        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate weekEnd = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));

        LocalDateTime weekStartDateTime = weekStart.atStartOfDay();
        LocalDateTime weekEndDateTime = weekEnd.atTime(LocalTime.MAX);

        Exercise weeklyExercise = selectWeeklyFeaturedExercise(today);

        List<User> allUsers = userRepository.findAll();
        List<LeaderboardEntryDto> leagueEntries = new ArrayList<>();

        for (User u : allUsers) {
            RankLevelResponse uRank = gamificationService.calculateUserRankAndLevels(u.getEmail());
            if (!uRank.getRankTitle().equals(targetLeague)) {
                continue;
            }

            List<WorkoutLog> uLogs = workoutLogRepository.findByUserIdOrderByWorkoutDateDesc(u.getId());

            double weeklyVolume = uLogs.stream()
                    .filter(l -> weeklyExercise != null && l.getExercise().getId().equals(weeklyExercise.getId()))
                    .filter(l -> l.getWorkoutDate() != null
                            && !l.getWorkoutDate().isBefore(weekStartDateTime)
                            && !l.getWorkoutDate().isAfter(weekEndDateTime))
                    .mapToDouble(l -> l.getTotalVolume() != null ? l.getTotalVolume() : 0.0)
                    .sum();

            double maxWeight = uLogs.stream()
                    .filter(l -> weeklyExercise != null && l.getExercise().getId().equals(weeklyExercise.getId()))
                    .filter(l -> l.getWorkoutDate() != null
                            && !l.getWorkoutDate().isBefore(weekStartDateTime)
                            && !l.getWorkoutDate().isAfter(weekEndDateTime))
                    .mapToDouble(l -> l.getWeight() != null ? l.getWeight() : 0.0)
                    .max()
                    .orElse(0.0);

            List<String> badges = calculateUserBadges(uLogs);

            leagueEntries.add(LeaderboardEntryDto.builder()
                    .userFullName(u.getFirstName() + " " + u.getLastName())
                    .overallLevel(uRank.getOverallLevel())
                    .rankTitle(uRank.getRankTitle())
                    .weeklyExerciseVolumeKg(Math.round(weeklyVolume * 100.0) / 100.0)
                    .maxWeightUsedKg(maxWeight)
                    .badges(badges)
                    .build());
        }

        leagueEntries.sort(Comparator.comparingDouble(LeaderboardEntryDto::getWeeklyExerciseVolumeKg).reversed());

        int myPosition = 1;
        double myWeeklyVol = 0.0;

        for (int i = 0; i < leagueEntries.size(); i++) {
            LeaderboardEntryDto entry = leagueEntries.get(i);
            entry.setRankPosition(i + 1);
            if (entry.getUserFullName().equals(currentUser.getFirstName() + " " + currentUser.getLastName())) {
                myPosition = i + 1;
                myWeeklyVol = entry.getWeeklyExerciseVolumeKg();
            }
        }

        List<WorkoutLog> myAllLogs = workoutLogRepository.findByUserIdOrderByWorkoutDateDesc(currentUser.getId());

        return WeeklyCompetitionResponse.builder()
                .competitionTitle(targetLeague + " Haftalik Meydan Okumasi")
                .targetExerciseName(weeklyExercise != null ? weeklyExercise.getName() : "Barbell Bench Press")
                .targetMuscleGroup(weeklyExercise != null ? weeklyExercise.getMuscleGroup() : "Chest")
                .userRankLeague(targetLeague)
                .weekStartDate(weekStart)
                .weekEndDate(weekEnd)
                .myCurrentPosition(myPosition)
                .myWeeklyVolumeKg(myWeeklyVol)
                .myEarnedBadges(calculateUserBadges(myAllLogs))
                .leaderboard(leagueEntries)
                .build();
    }

    public List<String> calculateUserBadges(List<WorkoutLog> logs) {
        List<String> badges = new ArrayList<>();
        if (logs.isEmpty()) return badges;

        boolean has100KgClub = logs.stream().anyMatch(l -> l.getWeight() != null && l.getWeight() >= 100.0);
        boolean hasVolumeMonster = logs.stream().anyMatch(l -> l.getTotalVolume() != null && l.getTotalVolume() >= 3000.0);
        boolean hasHeavyPusher = logs.stream().anyMatch(l ->
                l.getExercise().getMuscleGroup().equalsIgnoreCase("Chest") && l.getWeight() != null && l.getWeight() >= 80.0);
        boolean hasIronBack = logs.stream().anyMatch(l ->
                l.getExercise().getMuscleGroup().equalsIgnoreCase("Back") && l.getWeight() != null && l.getWeight() >= 90.0);

        if (has100KgClub) badges.add("100kg Club");
        if (hasVolumeMonster) badges.add("Volume Monster");
        if (hasHeavyPusher) badges.add("Heavy Pusher");
        if (hasIronBack) badges.add("Iron Back");
        if (logs.size() >= 5) badges.add("Consistency King");

        return badges;
    }

    private Exercise selectWeeklyFeaturedExercise(LocalDate date) {
        List<Exercise> exercises = exerciseRepository.findAll();
        if (exercises.isEmpty()) return null;
        int weekOfYear = date.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR);
        return exercises.get(weekOfYear % exercises.size());
    }
}