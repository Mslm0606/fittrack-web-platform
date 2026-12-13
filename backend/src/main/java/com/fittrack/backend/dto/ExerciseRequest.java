package com.fittrack.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ExerciseRequest {
    @NotBlank(message = "Egzersiz adi bos birakilamaz.")
    private String name;

    @NotBlank(message = "Kas grubu bos birakilamaz.")
    private String muscleGroup;

    private String description;
}