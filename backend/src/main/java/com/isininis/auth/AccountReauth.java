package com.isininis.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.time.Instant;

public final class AccountReauth {
    public static final String INTENT_EMAIL = "ACCOUNT_REAUTH_EMAIL";
    public static final String READY_UNTIL = "ACCOUNT_REAUTH_UNTIL";

    private AccountReauth() {
    }

    public static void begin(HttpServletRequest request, String email) {
        request.getSession(true).setAttribute(INTENT_EMAIL, email);
    }

    public static String consumeIntent(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Object value = session.getAttribute(INTENT_EMAIL);
        session.removeAttribute(INTENT_EMAIL);
        return value instanceof String email ? email : null;
    }

    public static void markReady(HttpServletRequest request) {
        request.getSession(true).setAttribute(READY_UNTIL, Instant.now().plusSeconds(300).toEpochMilli());
    }

    public static boolean ready(HttpServletRequest request) {
        if (request == null) {
            return false;
        }
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }
        Object value = session.getAttribute(READY_UNTIL);
        if (!(value instanceof Long until)) {
            return false;
        }
        return Instant.now().toEpochMilli() <= until;
    }
}
