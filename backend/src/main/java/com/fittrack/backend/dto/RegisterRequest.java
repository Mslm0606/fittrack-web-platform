package com.fittrack.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Kullanici kayit formundan gelen verileri tasiyan ve dogrulayan (Validation) DTO sinifi.
 */
@Data
public class RegisterRequest {

    // Sadece harf ve bosluk kabul eder; rakam veya ozel karakter girilmesini engeller
    @NotBlank(message = "Ad alani bos birakilamaz.")
    @Pattern(regexp = "^[a-zA-ZçÇğĞıİöÖşŞüÜ\\s]+$", message = "Ad alanina rakam veya ozel karakter girilemez.")
    private String firstName;

    // Sadece harf ve bosluk kabul eder; rakam girilmesini engeller
    @NotBlank(message = "Soyad alani bos birakilamaz.")
    @Pattern(regexp = "^[a-zA-ZçÇğĞıİöÖşŞüÜ\\s]+$", message = "Soyad alanina rakam veya ozel karakter girilemez.")
    private String lastName;

    @NotBlank(message = "E-posta alani bos birakilamaz.")
    @Email(message = "Lutfen gecerli bir e-posta adresi giriniz.")
    private String email;

    @NotBlank(message = "Sifre alani bos birakilamaz.")
    @Size(min = 6, message = "Sifre en az 6 karakter olmalidir.")
    private String password;
}