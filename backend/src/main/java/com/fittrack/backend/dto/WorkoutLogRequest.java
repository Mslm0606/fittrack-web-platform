package com.fittrack.backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class WorkoutLogRequest {
    private Long routineId; // Opsiyonel: Bir rutine bagliysa ID'si gonderilir

    @NotNull(message = "Egzersiz ID zorunludur.")
    private Long exerciseId;

    @NotNull(message = "Set sayisi zorunludur.")
    @Min(value = 1, message = "Set sayisi en az 1 olmalidir.")
    private Integer sets;

    @NotNull(message = "Tekrar sayisi zorunludur.")
    @Min(value = 1, message = "Tekrar sayisi en az 1 olmalidir.")
    private Integer reps;

    @NotNull(message = "Agirlik zorunludur.")
    @Min(value = 0, message = "Agirlik 0 veya daha buyuk olmalidir.")
    private Double weight;
}