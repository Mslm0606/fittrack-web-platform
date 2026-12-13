package com.fittrack.backend.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
public class WeeklyCompetitionResponse {
    private String competitionTitle;
    private String targetExerciseName;
    private String targetMuscleGroup;
    private String userRankLeague;
    private LocalDate weekStartDate;
    private LocalDate weekEndDate;
    private int myCurrentPosition;
    private double myWeeklyVolumeKg;
    private List<String> myEarnedBadges;
    private List<LeaderboardEntryDto> leaderboard;
}