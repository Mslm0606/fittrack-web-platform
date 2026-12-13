package com.fittrack.backend.dto;

import com.fittrack.backend.entity.MealType;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class NutritionLogResponse {
    private Long id;
    private MealType mealType;
    private String foodName;
    private Double calories;
    private Double proteinGrams;
    private Double carbsGrams;
    private Double fatGrams;
    private Double fiberGrams;
    private Double sugarGrams;
    private Double sodiumMg;
    private String micronutrients;
    private LocalDate logDate;
    private LocalDateTime createdAt;
}