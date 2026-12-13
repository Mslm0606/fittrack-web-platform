package com.fittrack.backend.repository;

import com.fittrack.backend.entity.NutritionLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface NutritionLogRepository extends JpaRepository<NutritionLog, Long> {
    List<NutritionLog> findByUserId(Long userId);
    List<NutritionLog> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<NutritionLog> findByUserIdAndLogDateOrderByCreatedAtAsc(Long userId, LocalDate logDate);
}