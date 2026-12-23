package com.isininis.auth;

import com.isininis.domain.PasswordResetToken;
import com.isininis.domain.UserAccount;
import com.isininis.repo.PasswordResetTokenRepository;
import com.isininis.repo.UserAccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class PasswordResetService {
    private static final Logger log = LoggerFactory.getLogger(PasswordResetService.class);
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserAccountRepository users;
    private final PasswordResetTokenRepository tokens;
    private final PasswordEncoder passwords;
    private final ObjectProvider<JavaMailSender> mailSender;
    private final String publicUrl;
    private final String mailFrom;
    private final String mailPassword;

    public PasswordResetService(UserAccountRepository users, PasswordResetTokenRepository tokens,
                                PasswordEncoder passwords, ObjectProvider<JavaMailSender> mailSender,
                                @Value("${isinis.public-url}") String publicUrl,
                                @Value("${isinis.mail-from}") String mailFrom,
                                @Value("${isinis.mail-password}") String mailPassword) {
        this.users = users;
        this.tokens = tokens;
        this.passwords = passwords;
        this.mailSender = mailSender;
        this.publicUrl = publicUrl.replaceAll("/$", "");
        this.mailFrom = mailFrom;
        this.mailPassword = mailPassword;
    }

    @Transactional
    public void requestReset(String email) {
        if (mailPassword == null || mailPassword.isBlank() || mailSender.getIfAvailable() == null) {
            throw new IllegalArgumentException("Şifre sıfırlama e-postası şu an gönderilemiyor.");
        }
        String normalized = AuthService.normalizeEmail(email);
        UserAccount user = users.findByEmail(normalized).orElse(null);
        if (user == null) {
            return;
        }
        if (user.getPasswordHash() == null || user.getPasswordHash().isBlank()) {
            send(user.getEmail(), """
                    Bu hesap Google ile açılmış. Şifre sıfırlamak yerine Google ile giriş yap.

                    %s/giris
                    """.formatted(publicUrl));
            return;
        }
        tokens.deleteByUserId(user.getId());
        String raw = newToken();
        PasswordResetToken token = new PasswordResetToken();
        token.setUser(user);
        token.setTokenHash(sha256(raw));
        token.setExpiresAt(Instant.now().plusSeconds(30 * 60));
        token.setUsed(false);
        tokens.save(token);
        send(user.getEmail(), """
                Şifreni sıfırlamak için bu bağlantıyı aç:

                %s/sifre-yenile?token=%s

                Bağlantı 30 dakika geçerlidir. Bu isteği sen yapmadıysan bu e-postayı yok say.
                """.formatted(publicUrl, raw));
    }

    @Transactional
    public void reset(String rawToken, String password) {
        AuthService.validatePassword(password);
        if (rawToken == null || rawToken.isBlank()) {
            throw new IllegalArgumentException("Sıfırlama bağlantısı geçersiz.");
        }
        PasswordResetToken token = tokens.findByTokenHash(sha256(rawToken.trim()))
                .orElseThrow(() -> new IllegalArgumentException("Sıfırlama bağlantısı geçersiz."));
        if (token.isUsed() || token.getExpiresAt().isBefore(Instant.now())) {
            throw new IllegalArgumentException("Sıfırlama bağlantısının süresi dolmuş.");
        }
        UserAccount user = token.getUser();
        user.setPasswordHash(passwords.encode(password));
        user.setSessionEpoch(user.getSessionEpoch() + 1);
        users.save(user);
        tokens.deleteByUserId(user.getId());
    }

    private void send(String to, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(mailFrom);
            message.setTo(to);
            message.setSubject("İşin İş şifre sıfırlama");
            message.setText(body);
            mailSender.getObject().send(message);
        } catch (RuntimeException ex) {
            log.warn("Sıfırlama e-postası gönderilemedi: {}", ex.getMessage());
            throw new IllegalArgumentException("Şifre sıfırlama e-postası gönderilemedi.");
        }
    }

    private static String newToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static String sha256(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }
}
