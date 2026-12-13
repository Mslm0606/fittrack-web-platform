package com.fittrack.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

    /**
     * Kullanici giris (Login) isteginde gelen verileri tasiyan DTO sinifi.
     */
    @Data
    public class LoginRequest {

        @NotBlank(message = "E-posta alani bos birakilamaz.")
        @Email(message = "Gecerli bir e-posta adresi giriniz.")
        private String email;

        @NotBlank(message = "Sifre alani bos birakilamaz.")
        private String password;
    }
