package com.fittrack.backend.repository;

import com.fittrack.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

/**
 * User (Kullanici) tablosu uzerinde veritabani sorgularini yuruten Repository arayuzu.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    // E-posta adresine gore kullanici bulur (giris ve kayit kontrolu icin)
    Optional<User> findByEmail(String email);

    // Bu e-posta adresi daha once kayit olmus mu kontrol eder
    boolean existsByEmail(String email);

    // E-posta dogrulama linkindeki benzersiz koda gore kullaniciyi bulur
    Optional<User> findByVerificationToken(String token);
}