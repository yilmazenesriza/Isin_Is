package com.isininis.auth;

import com.isininis.domain.Profile;
import com.isininis.domain.UserAccount;
import com.isininis.repo.ProfileRepository;
import com.isininis.repo.UserAccountRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.regex.Pattern;

@Service
public class AuthService {
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final UserAccountRepository users;
    private final ProfileRepository profiles;
    private final PasswordEncoder passwords;
    private final AuthenticationManager authenticationManager;
    private final CurrentUser currentUser;
    private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();

    public AuthService(UserAccountRepository users, ProfileRepository profiles, PasswordEncoder passwords,
                       AuthenticationManager authenticationManager, CurrentUser currentUser) {
        this.users = users;
        this.profiles = profiles;
        this.passwords = passwords;
        this.authenticationManager = authenticationManager;
        this.currentUser = currentUser;
    }

    @Transactional
    public UserAccount register(String email, String password, HttpServletRequest request, HttpServletResponse response) {
        String normalized = normalizeEmail(email);
        validatePassword(password);
        if (users.existsByEmail(normalized)) {
            throw new IllegalArgumentException("Bu e-posta ile kayıt zaten var. Giriş yapmayı dene.");
        }
        UserAccount account = new UserAccount();
        account.setEmail(normalized);
        account.setPasswordHash(passwords.encode(password));
        users.save(account);
        createProfile(account);
        login(normalized, password, request, response);
        return account;
    }

    public UserAccount login(String email, String password, HttpServletRequest request, HttpServletResponse response) {
        String normalized = normalizeEmail(email);
        UserAccount existing = users.findByEmail(normalized).orElse(null);
        if (existing != null && (existing.getPasswordHash() == null || existing.getPasswordHash().isBlank())) {
            throw new IllegalArgumentException("Bu hesap Google ile açılmış. Google ile giriş yap.");
        }
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(normalized, password == null ? "" : password));
            establishSession(authentication, request, response);
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException("E-posta veya şifre hatalı.");
        }
        return users.findByEmail(normalized)
                .orElseThrow(() -> new IllegalArgumentException("E-posta veya şifre hatalı."));
    }

    @Transactional
    public UserAccount loginWithGoogle(String subject, String email, HttpServletRequest request, HttpServletResponse response) {
        if (subject == null || subject.isBlank()) {
            throw new IllegalArgumentException("Google hesabı doğrulanamadı.");
        }
        String normalized = normalizeEmail(email);
        UserAccount account = users.findByGoogleSubject(subject).orElse(null);
        if (account == null) {
            account = users.findByEmail(normalized).orElseGet(UserAccount::new);
            if (account.getGoogleSubject() != null && !subject.equals(account.getGoogleSubject())) {
                throw new IllegalArgumentException("Bu e-posta başka bir Google hesabına bağlı.");
            }
            if (account.getId() == null) {
                account.setEmail(normalized);
            }
            account.setGoogleSubject(subject);
        }
        users.save(account);
        if (profiles.findByUserId(account.getId()).isEmpty()) {
            createProfile(account);
        }
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                account.getEmail(), null, java.util.List.of(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_USER")));
        establishSession(authentication, request, response);
        return account;
    }

    public void logout(HttpServletRequest request) {
        SecurityContextHolder.clearContext();
        var session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    public UserAccount me() {
        return currentUser.require();
    }

    private void createProfile(UserAccount account) {
        Profile profile = new Profile();
        profile.setUser(account);
        profiles.save(profile);
    }

    private void establishSession(Authentication authentication, HttpServletRequest request, HttpServletResponse response) {
        request.getSession(true);
        request.changeSessionId();
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);
    }

    static String normalizeEmail(String email) {
        if (email == null) {
            throw new IllegalArgumentException("E-posta gerekli.");
        }
        String normalized = email.trim().toLowerCase(Locale.ROOT);
        if (!EMAIL.matcher(normalized).matches() || normalized.length() > 180) {
            throw new IllegalArgumentException("Geçerli bir e-posta yaz.");
        }
        return normalized;
    }

    static void validatePassword(String password) {
        if (password == null || password.length() < 8 || password.length() > 72) {
            throw new IllegalArgumentException("Şifre 8 ile 72 karakter arasında olmalı.");
        }
    }
}
