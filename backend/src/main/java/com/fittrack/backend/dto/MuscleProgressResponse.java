package com.fittrack.backend.dto;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class MuscleProgressResponse {
    private String muscleGroup;
    private double currentVolumeKg;
    private double allTimePeakVolumeKg;
    private double overallTrendPercentage; // Ilk antrenmandan son antrenmana toplam degisim %
    private List<MuscleProgressPointDto> historyPoints;
}