package com.fittrack.backend.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;

/**
 * Belirli bir gune ait toplam kalori, makro/mikro degerleri ve ogun listesini donen ozet DTO.
 */
@Data
@Builder
public class DailyNutritionSummaryResponse {
    private LocalDate date;
    private Double totalCalories;
    private Double totalProteinGrams;
    private Double totalCarbsGrams;
    private Double totalFatGrams;
    private Double totalFiberGrams;
    private Double totalSodiumMg;
    private List<NutritionLogResponse> meals;
}