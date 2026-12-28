package com.isininis.web;

import com.isininis.auth.AdminAccounts;
import com.isininis.auth.AccountReauth;
import com.isininis.auth.AuthService;
import com.isininis.auth.BotChallengeService;
import com.isininis.auth.EmailVerificationService;
import com.isininis.auth.PasswordResetService;
import com.isininis.auth.RequestLimiter;
import com.isininis.domain.UserAccount;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService auth;
    private final PasswordResetService resets;
    private final ObjectProvider<ClientRegistrationRepository> googleClients;
    private final AdminAccounts admins;
    private final RequestLimiter limiter;
    private final EmailVerificationService verification;
    private final BotChallengeService challenges;

    public AuthController(AuthService auth, PasswordResetService resets,
                          ObjectProvider<ClientRegistrationRepository> googleClients,
                          AdminAccounts admins, RequestLimiter limiter, EmailVerificationService verification,
                          BotChallengeService challenges) {
        this.auth = auth;
        this.resets = resets;
        this.googleClients = googleClients;
        this.admins = admins;
        this.limiter = limiter;
        this.verification = verification;
        this.challenges = challenges;
    }

    @GetMapping("/challenge")
    public Map<String, String> challenge(HttpServletRequest request) {
        limiter.check("challenge-ip", request, "", 80, Duration.ofMinutes(15));
        return challenges.issue();
    }

    @PostMapping("/register")
    public Map<String, String> register(@RequestBody Credentials body, HttpServletRequest request) {
        limiter.check("register-ip", request, "", 10, Duration.ofHours(1));
        limiter.check("register", request, body.email(), 5, Duration.ofHours(1));
        challenges.verify(body.challengeId(), body.challengeAnswer(), body.website());
        auth.register(body.email(), body.password(),
                Boolean.TRUE.equals(body.acceptPrivacy()), Boolean.TRUE.equals(body.acceptTerms()));
        return Map.of("message", "Doğrulama bağlantısı e-postana gönderildi. Gelen kutunu kontrol et.");
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Credentials body, HttpServletRequest request, HttpServletResponse response) {
        limiter.check("login-ip", request, "", 20, Duration.ofMinutes(15));
        limiter.check("login", request, body.email(), 8, Duration.ofMinutes(15));
        challenges.verify(body.challengeId(), body.challengeAnswer(), body.website());
        return session(auth.login(body.email(), body.password(), request, response));
    }

    @PostMapping("/forgot-password")
    public Map<String, String> forgot(@RequestBody Credentials body, HttpServletRequest request) {
        limiter.check("forgot-ip", request, "", 10, Duration.ofHours(1));
        limiter.check("forgot", request, body.email(), 5, Duration.ofHours(1));
        challenges.verify(body.challengeId(), body.challengeAnswer(), body.website());
        resets.requestReset(body.email());
        return Map.of("message", "Hesap varsa sıfırlama bağlantısı e-postana gönderildi.");
    }

    @PostMapping("/reset-password")
    public Map<String, String> reset(@RequestBody ResetBody body, HttpServletRequest request) {
        limiter.check("reset", request, "", 10, Duration.ofMinutes(15));
        resets.reset(body.token(), body.password());
        return Map.of("message", "Şifre güncellendi. Giriş yapabilirsin.");
    }

    @PostMapping("/verify-email")
    public Map<String, String> verifyEmail(@RequestBody TokenBody body, HttpServletRequest request) {
        limiter.check("verify", request, "", 10, Duration.ofMinutes(15));
        verification.verify(body == null ? null : body.token());
        return Map.of("message", "E-posta doğrulandı. Giriş yap, profilini kaydet ve sana uyan ilanları gör.");
    }

    @PostMapping("/resend-verification")
    public Map<String, String> resendVerification(@RequestBody Credentials body, HttpServletRequest request) {
        limiter.check("resend-ip", request, "", 8, Duration.ofHours(1));
        limiter.check("resend", request, body.email(), 3, Duration.ofHours(1));
        challenges.verify(body.challengeId(), body.challengeAnswer(), body.website());
        verification.resend(body.email());
        return Map.of("message", "Hesap doğrulanmamışsa yeni bağlantı e-postana gönderildi.");
    }

    @PostMapping("/logout")
    public Map<String, String> logout(HttpServletRequest request) {
        auth.logout(request);
        return Map.of("message", "Çıkış yapıldı.");
    }

    @GetMapping("/me")
    public Map<String, Object> me() {
        return session(auth.me());
    }

    @GetMapping("/providers")
    public Map<String, Boolean> providers() {
        return Map.of("google", googleClients.getIfAvailable() != null);
    }

    @PostMapping("/consent-intent")
    public Map<String, String> consentIntent(@RequestBody Credentials body, HttpServletRequest request) {
        limiter.check("consent-ip", request, "", 20, Duration.ofHours(1));
        AuthService.requireConsent(Boolean.TRUE.equals(body.acceptPrivacy()), Boolean.TRUE.equals(body.acceptTerms()));
        auth.rememberConsent(request);
        return Map.of("message", "Onay kaydedildi.");
    }

    @PostMapping("/accept-legal")
    public Map<String, Object> acceptLegal() {
        return session(auth.acceptLegalNow());
    }

    private Map<String, Object> session(UserAccount account) {
        UserAccount synced = admins.sync(account);
        return Map.of(
                "email", synced.getEmail(),
                "google", synced.getGoogleSubject() != null && !synced.getGoogleSubject().isBlank(),
                "password", synced.getPasswordHash() != null && !synced.getPasswordHash().isBlank(),
                "privacyAccepted", synced.getPrivacyAcceptedAt() != null,
                "termsAccepted", synced.getTermsAcceptedAt() != null,
                "admin", synced.isAdmin(),
                "reauthReady", AccountReauth.ready(currentRequest())
        );
    }

    private static HttpServletRequest currentRequest() {
        var attrs = org.springframework.web.context.request.RequestContextHolder.getRequestAttributes();
        if (attrs instanceof org.springframework.web.context.request.ServletRequestAttributes servlet) {
            return servlet.getRequest();
        }
        return null;
    }

    public record Credentials(String email, String password, Boolean acceptPrivacy, Boolean acceptTerms,
                              String challengeId, String challengeAnswer, String website) {}

    public record ResetBody(String token, String password) {}

    public record TokenBody(String token) {}
}
