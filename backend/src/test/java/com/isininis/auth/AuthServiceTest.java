package com.isininis.auth;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AuthServiceTest {
    @Test
    void normalizesEmail() {
        assertEquals("enes@example.com", AuthService.normalizeEmail("  Enes@Example.COM "));
    }

    @Test
    void rejectsBadEmail() {
        assertThrows(IllegalArgumentException.class, () -> AuthService.normalizeEmail("not-an-email"));
    }

    @Test
    void rejectsShortPassword() {
        assertThrows(IllegalArgumentException.class, () -> AuthService.validatePassword("short"));
    }

    @Test
    void rejectsPasswordWithoutLetterOrDigit() {
        assertThrows(IllegalArgumentException.class, () -> AuthService.validatePassword("abcdefgh"));
        assertThrows(IllegalArgumentException.class, () -> AuthService.validatePassword("12345678"));
        AuthService.validatePassword("parola12");
    }

    @Test
    void rejectsRegisterWithoutLegalConsent() {
        assertThrows(IllegalArgumentException.class, () -> AuthService.requireConsent(false, true));
        assertThrows(IllegalArgumentException.class, () -> AuthService.requireConsent(true, false));
    }
}
