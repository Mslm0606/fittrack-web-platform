package com.fittrack.backend.controller;

import com.fittrack.backend.dto.RegisterRequest;
import com.fittrack.backend.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.fittrack.backend.dto.AuthResponse;
import com.fittrack.backend.dto.LoginRequest;

/**
 * Kullanici kayit ve e-posta dogrulama API uc noktalarini (Endpoints) saglar.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor

public class AuthController {

    private final AuthService authService;

    // POST http://localhost:8080/api/auth/register
    @PostMapping("/register")
    public ResponseEntity<String> register(@Valid @RequestBody RegisterRequest request) {
        String response = authService.register(request);
        return ResponseEntity.ok(response);
    }

    // GET http://localhost:8080/api/auth/verify?token=...
    @GetMapping("/verify")
    public ResponseEntity<String> verifyEmail(@RequestParam String token) {
        String response = authService.verifyEmail(token);
        return ResponseEntity.ok(response);
    }
    /**
     * Kullanici giris uc noktasi (POST /api/auth/login).
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }
}