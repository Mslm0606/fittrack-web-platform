package com.fittrack.backend.dto;

import lombok.Builder;
import lombok.Data;
import java.util.Map;

/**
 * Kullanicinin antrenman tonaj analizini ve beslenme ortalamalarini tek bir ozet JSON olarak doner.
 */
@Data
@Builder
public class DashboardResponse {

    private String userFullName;

    // --- ANTRENMAN ANALIZI ---
    private int totalWorkoutSessions;
    private int totalRoutinesCount;
    private double allTimeTotalVolumeKg;
    private Map<String, Double> volumeByMuscleGroup; // Orn: {"Chest": 1200.0, "Back": 2450.0}

    // --- BESLENME ANALIZI ---
    private int trackedNutritionDays;
    private double todayCalories;
    private double dailyAverageCalories;
    private double dailyAverageProteinGrams;
    private double dailyAverageCarbsGrams;
    private double dailyAverageFatGrams;
    // Combo Streak (Istikrar Serisi) Alanlari
    private int currentStreakDays;
    private double streakMultiplier;
    private String streakStatusBanner;
}