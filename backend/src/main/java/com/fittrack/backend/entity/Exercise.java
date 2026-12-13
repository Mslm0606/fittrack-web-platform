package com.fittrack.backend.entity;
import jakarta.persistence.*;
import lombok.*;

/**
 * Sistemdeki temel hareket/egzersiz tanimlarini tutan Entity sinifi.
 */
@Entity
@Table(name = "exercises")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Exercise {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name; // Orn: Bench Press, Squat, Lat Pulldown

    @Column(nullable = false)
    private String muscleGroup; // Orn: Chest, Back, Legs, Shoulders, Arms

    private String description;
}