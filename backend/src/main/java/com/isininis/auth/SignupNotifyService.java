package com.isininis.auth;

import com.isininis.domain.UserAccount;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Service
public class SignupNotifyService {
    private static final Logger log = LoggerFactory.getLogger(SignupNotifyService.class);
    private static final ZoneId ZONE = ZoneId.of("Europe/Istanbul");
    private static final DateTimeFormatter WHEN = DateTimeFormatter.ofPattern("d MMMM yyyy, HH:mm")
            .withLocale(Locale.forLanguageTag("tr-TR"))
            .withZone(ZONE);

    private final ObjectProvider<JavaMailSender> mailSender;
    private final String mailFrom;
    private final String mailPassword;
    private final String notifyTo;

    public SignupNotifyService(ObjectProvider<JavaMailSender> mailSender,
                               @Value("${isinis.mail-from}") String mailFrom,
                               @Value("${isinis.mail-password}") String mailPassword,
                               @Value("${isinis.signup-notify-to}") String notifyTo) {
        this.mailSender = mailSender;
        this.mailFrom = mailFrom;
        this.mailPassword = mailPassword;
        this.notifyTo = notifyTo == null ? "" : notifyTo.trim();
    }

    public void registered(UserAccount account, String method) {
        if (account == null || account.getEmail() == null || account.getEmail().isBlank() || notifyTo.isBlank()) {
            return;
        }
        if (mailPassword == null || mailPassword.isBlank() || mailSender.getIfAvailable() == null) {
            log.warn("Yeni kayıt bildirimi gönderilemedi: posta ayarı yok.");
            return;
        }
        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setFrom(mailFrom);
            mail.setTo(notifyTo);
            mail.setSubject("İşin İş: yeni kayıt");
            mail.setText("""
                    Yeni bir kullanıcı kaydoldu.

                    E-posta: %s
                    Yöntem: %s
                    Zaman: %s
                    """.formatted(
                    account.getEmail(),
                    method == null || method.isBlank() ? "Bilinmiyor" : method.trim(),
                    WHEN.format(Instant.now())));
            mailSender.getObject().send(mail);
        } catch (RuntimeException ex) {
            log.warn("Yeni kayıt bildirimi gönderilemedi: {}", ex.getMessage());
        }
    }
}
