package com.fittrack.backend.repository;

import com.fittrack.backend.entity.Exercise;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ExerciseRepository extends JpaRepository<Exercise, Long> {
    boolean existsByNameIgnoreCase(String name);
    List<Exercise> findByMuscleGroupIgnoreCase(String muscleGroup);
}