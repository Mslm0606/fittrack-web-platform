package com.fittrack.backend.repository;

import com.fittrack.backend.entity.WorkoutLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WorkoutLogRepository extends JpaRepository<WorkoutLog, Long> {
    List<WorkoutLog> findByUserIdOrderByWorkoutDateDesc(Long userId);
}