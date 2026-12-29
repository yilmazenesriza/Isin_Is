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

import java.time.Instant;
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
    private final EmailVerificationService verification;
    private final PasswordEncoder passwordEncoder;
    private final LoginLogService loginLog;
    private final com.isininis.profile.GuestProfiles guests;
    private final SignupNotifyService signupNotify;
    private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();

    public AuthService(UserAccountRepository users, ProfileRepository profiles, PasswordEncoder passwords,
                       AuthenticationManager authenticationManager, CurrentUser currentUser,
                       EmailVerificationService verification, LoginLogService loginLog,
                       com.isininis.profile.GuestProfiles guests, SignupNotifyService signupNotify) {
        this.users = users;
        this.profiles = profiles;
        this.passwords = passwords;
        this.authenticationManager = authenticationManager;
        this.currentUser = currentUser;
        this.verification = verification;
        this.passwordEncoder = passwords;
        this.loginLog = loginLog;
        this.guests = guests;
        this.signupNotify = signupNotify;
    }

    @Transactional
    public void register(String email, String password, boolean acceptPrivacy, boolean acceptTerms) {
        String normalized = normalizeEmail(email);
        validatePassword(password);
        requireConsent(acceptPrivacy, acceptTerms);
        if (users.existsByEmail(normalized)) {
            throw new IllegalArgumentException("Kayıt tamamlanamadı. Bilgileri kontrol edip yeniden dene.");
        }
        UserAccount account = new UserAccount();
        account.setEmail(normalized);
        account.setPasswordHash(passwords.encode(password));
        account.setEmailVerified(false);
        acceptLegal(account);
        users.save(account);
        createProfile(account);
        verification.send(account);
        signupNotify.registered(account, "E-posta");
    }

    public UserAccount login(String email, String password, HttpServletRequest request, HttpServletResponse response) {
        String normalized = normalizeEmail(email);
        UserAccount existing = users.findByEmail(normalized).orElse(null);
        if (existing != null && (existing.getPasswordHash() == null || existing.getPasswordHash().isBlank())) {
            throw new IllegalArgumentException("E-posta veya şifre hatalı.");
        }
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(normalized, password == null ? "" : password));
            if (existing != null && !existing.isEmailVerified()) {
                SecurityContextHolder.clearContext();
                throw new UnverifiedEmailException();
            }
            if (existing != null && !existing.isActive()) {
                SecurityContextHolder.clearContext();
                throw new InactiveAccountException();
            }
            establishSession(authentication, request, response);
        } catch (UnverifiedEmailException ex) {
            throw new IllegalArgumentException("E-postanı doğrulaman gerekiyor. Gelen kutundaki bağlantıyı aç veya doğrulama bağlantısını yeniden gönder.");
        } catch (InactiveAccountException ex) {
            throw new IllegalArgumentException("Bu hesap durdurulmuş.");
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException("E-posta veya şifre hatalı.");
        }
        UserAccount account = users.findByEmail(normalized)
                .orElseThrow(() -> new IllegalArgumentException("E-posta veya şifre hatalı."));
        guests.claim(account, request, response);
        return account;
    }

    @Transactional
    public UserAccount loginWithGoogle(String subject, String email, HttpServletRequest request, HttpServletResponse response) {
        if (subject == null || subject.isBlank()) {
            throw new IllegalArgumentException("Google hesabı doğrulanamadı.");
        }
        String normalized = normalizeEmail(email);
        UserAccount account = users.findByGoogleSubject(subject).orElse(null);
        boolean created = false;
        if (account == null) {
            UserAccount existing = users.findByEmail(normalized).orElse(null);
            if (existing != null) {
                throw new IllegalArgumentException("Google ile giriş tamamlanamadı.");
            }
            account = new UserAccount();
            account.setEmail(normalized);
            account.setGoogleSubject(subject);
            account.setEmailVerified(true);
            created = true;
        }
        if (account.getId() != null && !account.isActive()) {
            throw new IllegalArgumentException("Bu hesap durdurulmuş.");
        }
        if (Boolean.TRUE.equals(request.getSession(true).getAttribute("LEGAL_CONSENT"))) {
            acceptLegal(account);
            request.getSession().removeAttribute("LEGAL_CONSENT");
        }
        users.save(account);
        if (profiles.findByUserId(account.getId()).isEmpty()) {
            createProfile(account);
        }
        if (created) {
            signupNotify.registered(account, "Google");
        }
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                account.getEmail(), null, java.util.List.of(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_USER")));
        establishSession(authentication, request, response);
        guests.claim(account, request, response);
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

    public void confirmSecret(UserAccount account, String password) {
        if (account.getPasswordHash() == null || account.getPasswordHash().isBlank()) {
            return;
        }
        if (password == null || !passwordEncoder.matches(password, account.getPasswordHash())) {
            throw new IllegalArgumentException("Şifre hatalı.");
        }
    }

    @Transactional
    public UserAccount acceptLegalNow() {
        UserAccount account = currentUser.require();
        acceptLegal(account);
        return users.save(account);
    }

    public void rememberConsent(HttpServletRequest request) {
        request.getSession(true).setAttribute("LEGAL_CONSENT", Boolean.TRUE);
    }

    public static void requireConsent(boolean acceptPrivacy, boolean acceptTerms) {
        if (!acceptPrivacy || !acceptTerms) {
            throw new IllegalArgumentException("Kayıt için aydınlatma metnini okuman ve kullanım koşullarını kabul etmen gerekir.");
        }
    }

    private static void acceptLegal(UserAccount account) {
        Instant now = Instant.now();
        if (account.getPrivacyAcceptedAt() == null) {
            account.setPrivacyAcceptedAt(now);
        }
        if (account.getTermsAcceptedAt() == null) {
            account.setTermsAcceptedAt(now);
        }
    }

    private void createProfile(UserAccount account) {
        Profile profile = new Profile();
        profile.setUser(account);
        profiles.save(profile);
    }

    private void establishSession(Authentication authentication, HttpServletRequest request, HttpServletResponse response) {
        request.getSession(true);
        request.changeSessionId();
        UserAccount account = users.findByEmail(authentication.getName()).orElse(null);
        request.getSession().setAttribute(SessionEpochFilter.SESSION_EPOCH, account == null ? 0 : account.getSessionEpoch());
        if (account != null) {
            loginLog.recordLogin(account, request.getSession().getId());
        }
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
        boolean letter = password.chars().anyMatch(Character::isLetter);
        boolean digit = password.chars().anyMatch(Character::isDigit);
        if (!letter || !digit) {
            throw new IllegalArgumentException("Şifre en az bir harf ve bir rakam içermeli.");
        }
    }

    private static final class InactiveAccountException extends RuntimeException {
    }

    private static final class UnverifiedEmailException extends RuntimeException {
    }
}
