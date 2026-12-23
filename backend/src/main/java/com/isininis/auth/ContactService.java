package com.isininis.auth;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class ContactService {
    private static final Logger log = LoggerFactory.getLogger(ContactService.class);

    private final ObjectProvider<JavaMailSender> mailSender;
    private final String mailFrom;
    private final String mailPassword;
    private final String contactTo;

    public ContactService(ObjectProvider<JavaMailSender> mailSender,
                          @Value("${isinis.mail-from}") String mailFrom,
                          @Value("${isinis.mail-password}") String mailPassword,
                          @Value("${isinis.contact-to}") String contactTo) {
        this.mailSender = mailSender;
        this.mailFrom = mailFrom;
        this.mailPassword = mailPassword;
        this.contactTo = contactTo;
    }

    public void send(String name, String email, String message) {
        String cleanName = require(name, "Ad gerekli.", 120).replaceAll("[\\r\\n]+", " ");
        String cleanEmail = AuthService.normalizeEmail(email);
        String cleanMessage = require(message, "Mesaj gerekli.", 2000);
        if (cleanMessage.length() < 10) {
            throw new IllegalArgumentException("Mesaj en az 10 karakter olmalı.");
        }
        if (mailPassword == null || mailPassword.isBlank() || mailSender.getIfAvailable() == null) {
            throw new IllegalArgumentException("İleti şu an gönderilemiyor. " + contactTo + " adresine yazabilirsin.");
        }
        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setFrom(mailFrom);
            mail.setTo(contactTo);
            mail.setReplyTo(cleanEmail);
            mail.setSubject("İşin İş iletişim: " + cleanName);
            mail.setText("""
                    Ad: %s
                    E-posta: %s

                    %s
                    """.formatted(cleanName, cleanEmail, cleanMessage));
            mailSender.getObject().send(mail);
        } catch (RuntimeException ex) {
            log.warn("İletişim e-postası gönderilemedi: {}", ex.getMessage());
            throw new IllegalArgumentException("İleti gönderilemedi. " + contactTo + " adresine yazabilirsin.");
        }
    }

    private static String require(String value, String error, int max) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(error);
        }
        String clean = value.trim();
        if (clean.length() > max) {
            throw new IllegalArgumentException("Metin çok uzun.");
        }
        return clean;
    }
}
