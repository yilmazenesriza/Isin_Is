package com.isininis.web;

import com.isininis.auth.AdminAccounts;
import com.isininis.auth.AuthService;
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

    public AuthController(AuthService auth, PasswordResetService resets,
                          ObjectProvider<ClientRegistrationRepository> googleClients,
                          AdminAccounts admins, RequestLimiter limiter) {
        this.auth = auth;
        this.resets = resets;
        this.googleClients = googleClients;
        this.admins = admins;
        this.limiter = limiter;
    }

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody Credentials body, HttpServletRequest request, HttpServletResponse response) {
        limiter.check("register", request, body.email(), 5, Duration.ofHours(1));
        return session(auth.register(body.email(), body.password(),
                Boolean.TRUE.equals(body.acceptPrivacy()), Boolean.TRUE.equals(body.acceptTerms()),
                request, response));
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Credentials body, HttpServletRequest request, HttpServletResponse response) {
        limiter.check("login", request, body.email(), 8, Duration.ofMinutes(15));
        return session(auth.login(body.email(), body.password(), request, response));
    }

    @PostMapping("/forgot-password")
    public Map<String, String> forgot(@RequestBody Credentials body, HttpServletRequest request) {
        limiter.check("forgot", request, body.email(), 5, Duration.ofHours(1));
        resets.requestReset(body.email());
        return Map.of("message", "Hesap varsa sıfırlama bağlantısı e-postana gönderildi.");
    }

    @PostMapping("/reset-password")
    public Map<String, String> reset(@RequestBody ResetBody body, HttpServletRequest request) {
        limiter.check("reset", request, "", 10, Duration.ofMinutes(15));
        resets.reset(body.token(), body.password());
        return Map.of("message", "Şifre güncellendi. Giriş yapabilirsin.");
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
                "admin", synced.isAdmin()
        );
    }

    public record Credentials(String email, String password, Boolean acceptPrivacy, Boolean acceptTerms) {}

    public record ResetBody(String token, String password) {}
}
