package com.fittrack.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Kullaniciya ozel antrenman programi/rutini (Orn: Push Day, Pull Day) sinifi.
 */
@Entity
@Table(name = "workout_routines")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkoutRoutine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name; // Orn: Push Hypertrophy, Upper Body

    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}