package com.isininis.web;

import com.isininis.auth.AuthService;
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

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService auth;
    private final ObjectProvider<ClientRegistrationRepository> googleClients;

    public AuthController(AuthService auth, ObjectProvider<ClientRegistrationRepository> googleClients) {
        this.auth = auth;
        this.googleClients = googleClients;
    }

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody Credentials body, HttpServletRequest request, HttpServletResponse response) {
        return session(auth.register(body.email(), body.password(), request, response));
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Credentials body, HttpServletRequest request, HttpServletResponse response) {
        return session(auth.login(body.email(), body.password(), request, response));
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

    private Map<String, Object> session(UserAccount account) {
        return Map.of(
                "email", account.getEmail(),
                "google", account.getGoogleSubject() != null && !account.getGoogleSubject().isBlank(),
                "password", account.getPasswordHash() != null && !account.getPasswordHash().isBlank()
        );
    }

    public record Credentials(String email, String password) {}
}
