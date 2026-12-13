package com.fittrack.backend.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;

@Data
@Builder
public class MuscleProgressPointDto {
    private LocalDate date;
    private String exerciseName;
    private double totalVolumeKg;
    private double maxWeightKg;
    private double changePercentage; // Hisse grafigi gibi onceki antrenmana gore +% veya -% degisim
}