package com.fittrack.backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Veritabanindaki 'users' tablosunu temsil eden Entity sinifi.
 * Sporcularin ve yoneticilerin temel uyelik, guvenlik ve dogrulama bilgilerini tutar.
 */
@Entity
@Table(name = "users")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    // Her kullanici icin otomatik artan benzersiz kimlik numarasi (Primary Key)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Kullanicinin adi (bos birakilamaz)
    @Column(nullable = false, length = 50)
    private String firstName;

    // Kullanicinin soyadi (bos birakilamaz)
    @Column(nullable = false, length = 50)
    private String lastName;

    // Giris ve dogrulama icin kullanilacak benzersiz e-posta adresi
    @Column(nullable = false, unique = true, length = 100)
    private String email;

    // Veritabaninda kesinlikle duz metin degil, BCrypt ile hashlenerek saklanacak sifre
    @Column(nullable = false)
    private String password;

    // Kullanicinin sistemdeki yetkisi (Varsayilan olarak USER atanir)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.USER;

    // E-posta dogrulama linkine tiklanip tiklanmadigini tutar (Varsayilan: false)
    @Column(nullable = false)
    private boolean isVerified = false;

    // Kayit sirasinda e-posta ile gonderilecek benzersiz dogrulama kodu
    @Column(length = 100)
    private String verificationToken;

    // Hesabin olusturulma tarihi ve saati
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Kayit veritabanina ilk kez eklenmeden hemen once olusturma tarihini otomatik atar
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}