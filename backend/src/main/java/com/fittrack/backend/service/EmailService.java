package com.fittrack.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Kullanicilara hesap dogrulama ve bilgilendirme e-postalari gonderen servis sinifi.
 */
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    // application.properties icindeki gonderici mail adresini otomatik okur
    @Value("${spring.mail.username}")
    private String fromEmail;

    /**
     * Kayit olan kullanicinin e-posta adresine hesap aktivasyon linki gonderir.
     */
    public void sendVerificationEmail(String toEmail, String firstName, String verificationLink) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject("FitTrack - Hesap Dogrulama");
        message.setText(
                "Merhaba " + firstName + ",\n\n" +
                        "FitTrack platformuna hos geldiniz! Hesabinizi aktif hale getirmek icin asagidaki baglantiya tiklayin:\n\n" +
                        verificationLink + "\n\n" +
                        "Iyi antrenmanlar dileriz,\nFitTrack Ekibi"
        );

        mailSender.send(message);
    }
}