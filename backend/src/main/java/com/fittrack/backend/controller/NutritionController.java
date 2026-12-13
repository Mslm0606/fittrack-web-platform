package com.fittrack.backend.controller;

import com.fittrack.backend.dto.DailyNutritionSummaryResponse;
import com.fittrack.backend.dto.NutritionLogRequest;
import com.fittrack.backend.dto.NutritionLogResponse;
import com.fittrack.backend.service.NutritionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.time.LocalDate;

/**
 * Gunluk ogun, makro/mikro besin kaydi ve gunluk kalori ozeti API uclari.
 */
@RestController
@RequestMapping("/api/nutrition")
@RequiredArgsConstructor
public class NutritionController {

    private final NutritionService nutritionService;

    // 1. Yeni Ogun Kaydi Ekleme (POST /api/nutrition/logs)
    @PostMapping("/logs")
    public ResponseEntity<NutritionLogResponse> addLog(
            Authentication authentication,
            @Valid @RequestBody NutritionLogRequest request) {
        return ResponseEntity.ok(nutritionService.addNutritionLog(authentication.getName(), request));
    }


    // 2. Gunluk Kalori & Makro Ozeti Getirme (GET /api/nutrition/daily?date=2026-12-13)
    @GetMapping("/daily")
    public ResponseEntity<DailyNutritionSummaryResponse> getDailySummary(
            Authentication authentication,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(nutritionService.getDailySummary(authentication.getName(), date));
    }

    // 3. Ogun Kaydi Silme (DELETE /api/nutrition/logs/{id})
    @DeleteMapping("/logs/{id}")
    public ResponseEntity<String> deleteLog(
            Authentication authentication,
            @PathVariable Long id) {
        nutritionService.deleteNutritionLog(authentication.getName(), id);
        return ResponseEntity.ok("Beslenme kaydi basariyla silindi.");
    }
    // Tum beslenme gecmisini listeleme (GET /api/nutrition/logs)
    @GetMapping("/logs")
    public ResponseEntity<List<NutritionLogResponse>> getAllLogs(Authentication authentication) {
        return ResponseEntity.ok(nutritionService.getAllUserNutritionLogs(authentication.getName()));
    }

}