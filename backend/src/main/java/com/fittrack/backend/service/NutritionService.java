package com.fittrack.backend.service;

import com.fittrack.backend.dto.*;
import com.fittrack.backend.entity.NutritionLog;
import com.fittrack.backend.entity.User;
import com.fittrack.backend.repository.NutritionLogRepository;
import com.fittrack.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Gunluk ogun kayitlari, makro/mikro besin takibi ve gunluk kalori ozeti is mantigini yonetir.
 */
@Service
@RequiredArgsConstructor
public class NutritionService {

    private final NutritionLogRepository nutritionRepository;
    private final UserRepository userRepository;

    public NutritionLogResponse addNutritionLog(String userEmail, NutritionLogRequest request) {
        User user = getUserByEmail(userEmail);

        NutritionLog log = NutritionLog.builder()
                .user(user)
                .mealType(request.getMealType())
                .foodName(request.getFoodName())
                .calories(request.getCalories())
                .proteinGrams(request.getProteinGrams())
                .carbsGrams(request.getCarbsGrams())
                .fatGrams(request.getFatGrams())
                .fiberGrams(request.getFiberGrams())
                .sugarGrams(request.getSugarGrams())
                .sodiumMg(request.getSodiumMg())
                .micronutrients(request.getMicronutrients())
                .logDate(request.getLogDate() != null ? request.getLogDate() : LocalDate.now())
                .build();

        NutritionLog saved = nutritionRepository.save(log);
        return mapToResponse(saved);
    }

    public DailyNutritionSummaryResponse getDailySummary(String userEmail, LocalDate date) {
        User user = getUserByEmail(userEmail);
        LocalDate targetDate = (date != null) ? date : LocalDate.now();

        List<NutritionLog> logs = nutritionRepository.findByUserIdAndLogDateOrderByCreatedAtAsc(user.getId(), targetDate);

        double totalCalories = logs.stream().mapToDouble(l -> l.getCalories() != null ? l.getCalories() : 0.0).sum();
        double totalProtein = logs.stream().mapToDouble(l -> l.getProteinGrams() != null ? l.getProteinGrams() : 0.0).sum();
        double totalCarbs = logs.stream().mapToDouble(l -> l.getCarbsGrams() != null ? l.getCarbsGrams() : 0.0).sum();
        double totalFat = logs.stream().mapToDouble(l -> l.getFatGrams() != null ? l.getFatGrams() : 0.0).sum();
        double totalFiber = logs.stream().mapToDouble(l -> l.getFiberGrams() != null ? l.getFiberGrams() : 0.0).sum();
        double totalSodium = logs.stream().mapToDouble(l -> l.getSodiumMg() != null ? l.getSodiumMg() : 0.0).sum();

        List<NutritionLogResponse> mealList = logs.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return DailyNutritionSummaryResponse.builder()
                .date(targetDate)
                .totalCalories(totalCalories)
                .totalProteinGrams(totalProtein)
                .totalCarbsGrams(totalCarbs)
                .totalFatGrams(totalFat)
                .totalFiberGrams(totalFiber)
                .totalSodiumMg(totalSodium)
                .meals(mealList)
                .build();
    }

    public void deleteNutritionLog(String userEmail, Long logId) {
        User user = getUserByEmail(userEmail);
        NutritionLog log = nutritionRepository.findById(logId)
                .orElseThrow(() -> new RuntimeException("Beslenme kaydi bulunamadi!"));

        if (!log.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Sadece kendi beslenme kaydinizi silebilirsiniz!");
        }
        nutritionRepository.delete(log);
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Kullanici bulunamadi!"));
    }

    private NutritionLogResponse mapToResponse(NutritionLog log) {
        return NutritionLogResponse.builder()
                .id(log.getId())
                .mealType(log.getMealType())
                .foodName(log.getFoodName())
                .calories(log.getCalories())
                .proteinGrams(log.getProteinGrams())
                .carbsGrams(log.getCarbsGrams())
                .fatGrams(log.getFatGrams())
                .fiberGrams(log.getFiberGrams())
                .sugarGrams(log.getSugarGrams())
                .sodiumMg(log.getSodiumMg())
                .micronutrients(log.getMicronutrients())
                .logDate(log.getLogDate())
                .createdAt(log.getCreatedAt())
                .build();
    }
    public List<NutritionLogResponse> getAllUserNutritionLogs(String userEmail) {
        User user = getUserByEmail(userEmail);
        return nutritionRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
}