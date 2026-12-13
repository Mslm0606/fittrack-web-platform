package com.fittrack.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Kullanicinin gunluk ogun, kalori, makro ve mikro besin kayitlarini tutan Entity sinifi.
 */
@Entity
@Table(name = "nutrition_logs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NutritionLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MealType mealType;

    @Column(nullable = false)
    private String foodName; // Orn: Tavuk Gogsu & Pirinc Pilavi

    @Column(nullable = false)
    private Double calories; // kcal (Bos birakilirsa makrolardan otomatik hesaplanir)

    // --- MAKRO BESINLER (Gram) ---
    @Column(nullable = false)
    private Double proteinGrams;

    @Column(nullable = false)
    private Double carbsGrams;

    @Column(nullable = false)
    private Double fatGrams;

    // --- MIKRO BESINLER & EK DETAYLAR ---
    private Double fiberGrams;      // Lif (g)
    private Double sugarGrams;      // Seker (g)
    private Double sodiumMg;        // Sodyum (mg)
    private String micronutrients;  // Orn: "5g Kreatin Monohidrat, C Vitamini, Cinko"

    @Column(nullable = false)
    private LocalDate logDate;      // Gunluk filtreleme icin tarih (YYYY-MM-DD)

    private LocalDateTime createdAt;

    @PrePersist
    @PreUpdate
    protected void calculateCaloriesAndDate() {
        // Kalori girilmediyse Atwater katsayilariyla (4-4-9) otomatik hesapla
        if (this.calories == null || this.calories <= 0) {
            double p = this.proteinGrams != null ? this.proteinGrams : 0.0;
            double c = this.carbsGrams != null ? this.carbsGrams : 0.0;
            double f = this.fatGrams != null ? this.fatGrams : 0.0;
            this.calories = (p * 4.0) + (c * 4.0) + (f * 9.0);
        }
        if (this.logDate == null) {
            this.logDate = LocalDate.now();
        }
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }
}