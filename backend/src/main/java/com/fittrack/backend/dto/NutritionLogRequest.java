package com.fittrack.backend.dto;

import com.fittrack.backend.entity.MealType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;

@Data
public class NutritionLogRequest {

    @NotNull(message = "Ogun tipi zorunludur (BREAKFAST, LUNCH, DINNER, SNACK, PRE_WORKOUT, POST_WORKOUT).")
    private MealType mealType;

    @NotBlank(message = "Yiyecek/ogun adi bos birakilamaz.")
    private String foodName;

    private Double calories; // Opsiyonel: Gonderilmezse protein*4 + carbs*4 + fat*9 ile hesaplanir

    @NotNull(message = "Protein miktari zorunludur.")
    @Min(value = 0, message = "Protein 0 veya daha buyuk olmalidir.")
    private Double proteinGrams;

    @NotNull(message = "Karbonhidrat miktari zorunludur.")
    @Min(value = 0, message = "Karbonhidrat 0 veya daha buyuk olmalidir.")
    private Double carbsGrams;

    @NotNull(message = "Yag miktari zorunludur.")
    @Min(value = 0, message = "Yag 0 veya daha buyuk olmalidir.")
    private Double fatGrams;

    // Opsiyonel Mikro Besinler
    private Double fiberGrams;
    private Double sugarGrams;
    private Double sodiumMg;
    private String micronutrients;

    private LocalDate logDate; // Bos birakilirsa bugunun tarihi atanir
}