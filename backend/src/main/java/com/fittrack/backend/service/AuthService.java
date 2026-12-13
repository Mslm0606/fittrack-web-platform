package com.fittrack.backend.service;

import com.fittrack.backend.dto.AuthResponse;
import com.fittrack.backend.dto.LoginRequest;
import com.fittrack.backend.dto.RegisterRequest;
import com.fittrack.backend.entity.Role;
import com.fittrack.backend.entity.User;
import com.fittrack.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Kayit, giris, sifre hashleme, JWT uretimi ve e-posta dogrulama is mantigini yoneten servis sinifi.
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final JwtService jwtService;

    /**
     * Yeni kullanici olusturur, sifresini BCrypt ile hashler ve dogrulama e-postasi gonderir.
     */
    public String register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Bu e-posta adresi zaten kayitli!");
        }

        String token = UUID.randomUUID().toString();

        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.USER)
                .isVerified(false)
                .verificationToken(token)
                .build();

        userRepository.save(user);

        String verifyLink = "http://localhost:8080/api/auth/verify?token=" + token;
        emailService.sendVerificationEmail(user.getEmail(), user.getFirstName(), verifyLink);

        return "Kayit basarili! Lutfen e-posta kutunuza gelen link ile hesabinizi dogrulayin.";
    }

    /**
     * E-posta dogrulama linkine tiklandiginda kullanici hesabini aktif eder.
     */
    public String verifyEmail(String token) {
        User user = userRepository.findByVerificationToken(token)
                .orElseThrow(() -> new RuntimeException("Gecersiz veya suresi dolmus dogrulama kodu!"));

        user.setVerified(true);
        user.setVerificationToken(null);
        userRepository.save(user);

        return "E-posta adresiniz basariyla dogrulandi! Artik giris yapabilirsiniz.";
    }

    /**
     * Kullanici bilgilerini dogrular, hesap onayli ise JWT token dondurur.
     */
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("E-posta adresi veya sifre hatali!"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("E-posta adresi veya sifre hatali!");
        }

        if (!user.isVerified()) {
            throw new RuntimeException("Giris yapabilmek icin lutfen once e-posta adresinizi dogrulayin!");
        }

        String jwtToken = jwtService.generateToken(user.getEmail(), user.getRole().name());

        return AuthResponse.builder()
                .token(jwtToken)
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .role(user.getRole().name())
                .build();
    }
}