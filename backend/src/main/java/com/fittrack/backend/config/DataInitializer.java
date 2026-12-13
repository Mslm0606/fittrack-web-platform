package com.fittrack.backend.config;

import com.fittrack.backend.entity.Exercise;
import com.fittrack.backend.repository.ExerciseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final ExerciseRepository exerciseRepository;

    @Override
    public void run(String... args) {
        if (exerciseRepository.count() <= 1) {
            List<Exercise> defaultExercises = List.of(
                    Exercise.builder().name("Barbell Bench Press").muscleGroup("Chest").description("Temel gogus itis hareketi").build(),
                    Exercise.builder().name("Lat Pulldown").muscleGroup("Back").description("Genis tutus sirt cekis hareketi").build(),
                    Exercise.builder().name("Barbell Row").muscleGroup("Back").description("Serbest agirlik sirt kalinlik hareketi").build(),
                    Exercise.builder().name("Overhead Dumbbell Press").muscleGroup("Shoulders").description("Omuz hipertrofi itis hareketi").build(),
                    Exercise.builder().name("Dumbbell Lateral Raise").muscleGroup("Shoulders").description("Yan omuz izolasyon hareketi").build(),
                    Exercise.builder().name("Barbell Squat").muscleGroup("Legs").description("Temel alt vucut bilesik hareketi").build(),
                    Exercise.builder().name("Romanian Deadlift").muscleGroup("Legs").description("Arka bacak ve kalca hareketi").build(),
                    Exercise.builder().name("Barbell Bicep Curl").muscleGroup("Arms").description("On kol hipertrofi hareketi").build(),
                    Exercise.builder().name("Triceps Rope Pushdown").muscleGroup("Arms").description("Arka kol izolasyon hareketi").build()
            );

            for (Exercise ex : defaultExercises) {
                if (!exerciseRepository.existsByNameIgnoreCase(ex.getName())) {
                    exerciseRepository.save(ex);
                }
            }
        }
    }
}