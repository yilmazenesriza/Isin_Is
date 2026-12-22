package com.isininis.auth;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SsoTicketsTest {
    private static final String SECRET = "local-shared-sso-secret-change-me-32b";

    @Test
    void roundTrip() {
        String ticket = SsoTickets.issue(SECRET, "enes@example.com", "Enes", Instant.now().plusSeconds(60));
        SsoTickets.Payload payload = SsoTickets.parse(SECRET, ticket);
        assertEquals("enes@example.com", payload.email());
        assertEquals("Enes", payload.name());
    }

    @Test
    void rejectsTampering() {
        String ticket = SsoTickets.issue(SECRET, "enes@example.com", "Enes", Instant.now().plusSeconds(60));
        assertThrows(IllegalArgumentException.class, () -> SsoTickets.parse(SECRET, ticket + "x"));
    }

    @Test
    void rejectsExpired() {
        String ticket = SsoTickets.issue(SECRET, "enes@example.com", "Enes", Instant.now().minusSeconds(5));
        assertThrows(IllegalArgumentException.class, () -> SsoTickets.parse(SECRET, ticket));
    }
}
