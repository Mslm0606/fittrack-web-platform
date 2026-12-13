package com.fittrack.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RoutineRequest {
    @NotBlank(message = "Rutin adi bos birakilamaz.")
    private String name;

    private String description;
}