package com.fittrack.backend.dto;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class LeaderboardEntryDto {
    private int rankPosition;
    private String userFullName;
    private int overallLevel;
    private String rankTitle;
    private double weeklyExerciseVolumeKg;
    private double maxWeightUsedKg;
    private List<String> badges;
}