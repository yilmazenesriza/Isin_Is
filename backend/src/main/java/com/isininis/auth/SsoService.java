package com.isininis.auth;

import com.isininis.domain.Profile;
import com.isininis.domain.UserAccount;
import com.isininis.repo.ProfileRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class SsoService {
    private final CurrentUser currentUser;
    private final ProfileRepository profiles;
    private final String secret;

    public SsoService(CurrentUser currentUser, ProfileRepository profiles,
                      @Value("${isinis.sso-secret}") String secret) {
        this.currentUser = currentUser;
        this.profiles = profiles;
        this.secret = secret;
        if (secret == null || secret.length() < 32) {
            throw new IllegalStateException("SSO_SECRET en az 32 karakter olmalı.");
        }
    }

    public String issueTicket() {
        UserAccount user = currentUser.require();
        String name = profiles.findByUserId(user.getId())
                .map(Profile::getFullName)
                .filter(value -> value != null && !value.isBlank())
                .orElseGet(() -> user.getEmail().split("@")[0]);
        return SsoTickets.issue(secret, user.getEmail(), name, Instant.now().plusSeconds(90));
    }
}
