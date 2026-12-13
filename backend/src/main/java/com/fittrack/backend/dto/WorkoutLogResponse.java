package com.fittrack.backend.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class WorkoutLogResponse {
    private Long id;
    private String routineName;
    private String exerciseName;
    private String muscleGroup;
    private Integer sets;
    private Integer reps;
    private Double weight;
    private Double totalVolume;
    private LocalDateTime workoutDate;
    // Yeni PR (Personal Record) Alanlari
    private boolean isNewWeightPR;
    private boolean isNewVolumePR;
    private Double previousMaxWeight;
    private String prBannerMessage;
}
