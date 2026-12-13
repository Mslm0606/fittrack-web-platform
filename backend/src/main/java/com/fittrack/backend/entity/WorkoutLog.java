package com.fittrack.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Kullanicinin yaptigi set, tekrar ve agirlik kayitlarini tutan ve toplam tonaji hesaplayan sinif.
 */
@Entity
@Table(name = "workout_logs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkoutLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "routine_id")
    private WorkoutRoutine routine;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exercise_id", nullable = false)
    private Exercise exercise;

    @Column(nullable = false)
    private Integer sets;

    @Column(nullable = false)
    private Integer reps;

    @Column(nullable = false)
    private Double weight; // kg cinsinden

    @Column(nullable = false)
    private Double totalVolume; // Otomatik hesaplanan toplam tonaj (sets * reps * weight)

    private LocalDateTime workoutDate;

    @PrePersist
    @PreUpdate
    protected void calculateVolumeAndDate() {
        if (this.sets != null && this.reps != null && this.weight != null) {
            this.totalVolume = this.sets * this.reps * this.weight;
        }
        if (this.workoutDate == null) {
            this.workoutDate = LocalDateTime.now();
        }
    }
}