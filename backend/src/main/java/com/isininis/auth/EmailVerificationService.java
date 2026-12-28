package com.isininis.auth;

import com.isininis.domain.EmailVerificationToken;
import com.isininis.domain.UserAccount;
import com.isininis.repo.EmailVerificationTokenRepository;
import com.isininis.repo.UserAccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.InternetAddress;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class EmailVerificationService {
    private static final Logger log = LoggerFactory.getLogger(EmailVerificationService.class);
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserAccountRepository users;
    private final EmailVerificationTokenRepository tokens;
    private final ObjectProvider<JavaMailSender> mailSender;
    private final String publicUrl;
    private final String mailFrom;
    private final String mailPassword;

    public EmailVerificationService(UserAccountRepository users, EmailVerificationTokenRepository tokens,
                                    ObjectProvider<JavaMailSender> mailSender,
                                    @Value("${isinis.public-url}") String publicUrl,
                                    @Value("${isinis.mail-from}") String mailFrom,
                                    @Value("${isinis.mail-password}") String mailPassword) {
        this.users = users;
        this.tokens = tokens;
        this.mailSender = mailSender;
        this.publicUrl = publicUrl.replaceAll("/$", "");
        this.mailFrom = mailFrom;
        this.mailPassword = mailPassword;
    }

    @Transactional
    public void send(UserAccount user) {
        if (user == null || user.isEmailVerified()) {
            return;
        }
        if (mailPassword == null || mailPassword.isBlank() || mailSender.getIfAvailable() == null) {
            throw new IllegalArgumentException("Doğrulama e-postası şu an gönderilemiyor.");
        }
        tokens.deleteByUserId(user.getId());
        String raw = newToken();
        EmailVerificationToken token = new EmailVerificationToken();
        token.setUser(user);
        token.setTokenHash(sha256(raw));
        token.setExpiresAt(Instant.now().plusSeconds(30 * 60));
        token.setUsed(false);
        tokens.save(token);
        String link = publicUrl + "/eposta-dogrula#token=" + raw;
        sendMail(user.getEmail(), link);
    }

    @Transactional
    public void resend(String email) {
        String normalized = AuthService.normalizeEmail(email);
        UserAccount user = users.findByEmail(normalized).orElse(null);
        if (user == null || user.isEmailVerified()) {
            return;
        }
        send(user);
    }

    @Transactional
    public void verify(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            throw new IllegalArgumentException("Doğrulama bağlantısı geçersiz.");
        }
        EmailVerificationToken token = tokens.findByTokenHash(sha256(rawToken.trim()))
                .orElseThrow(() -> new IllegalArgumentException("Doğrulama bağlantısı geçersiz."));
        if (token.isUsed() || token.getExpiresAt().isBefore(Instant.now())) {
            throw new IllegalArgumentException("Doğrulama bağlantısının süresi dolmuş.");
        }
        UserAccount user = token.getUser();
        token.setUsed(true);
        tokens.save(token);
        user.setEmailVerified(true);
        users.save(user);
        tokens.deleteByUserId(user.getId());
    }

    private void sendMail(String to, String link) {
        try {
            String html = new String(new ClassPathResource("mail/verification.html").getInputStream().readAllBytes(), StandardCharsets.UTF_8)
                    .replace("{{verifyUrl}}", escape(link))
                    .replace("{{homeUrl}}", escape(publicUrl));
            String plain = """
                    İşin İş hesabın hazır.

                    Mesleğini, bölümünü ve şehrini yazman yeterli. Kamu ve özel ilanlar profilinle karşılaştırılır. Üyelik ücretsizdir, CV istenmez.

                    Hesabını doğrula:
                    %s

                    Bağlantı 30 dakika geçerlidir. Bu kaydı sen yapmadıysan bu e-postayı yok say.
                    """.formatted(link);
            var message = mailSender.getObject().createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());
            helper.setFrom(new InternetAddress(mailFrom, "İşin İş", StandardCharsets.UTF_8.name()));
            helper.setTo(to);
            helper.setSubject("Hesabın hazır — sana uyan ilanlar bir adım ötede");
            helper.setText(plain, html);
            mailSender.getObject().send(message);
        } catch (MessagingException | IOException | RuntimeException ex) {
            log.warn("Doğrulama e-postası gönderilemedi: {}", ex.getMessage());
            throw new IllegalArgumentException("Doğrulama e-postası gönderilemedi.");
        }
    }

    private static String escape(String value) {
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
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
