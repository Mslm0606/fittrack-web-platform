package com.fittrack.backend.dto;

import lombok.Builder;
import lombok.Data;
import java.util.Map;

@Data
@Builder
public class RankLevelResponse {

    private String userFullName;
    private int overallLevel;
    private String rankTitle;
    private String nextRankTitle;
    private int levelsToNextRank;
    private Map<String, Integer> muscleGroupLevels;
    private Map<String, Double> muscleGroupRecentAvgVolume;
    // Yeni Simetri ve Kas Dengesi Alanlari
    private int symmetryPercentage;
    private String physiqueTitle;
    private String weakestMuscleGroup;
}