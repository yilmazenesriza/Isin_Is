package com.isininis.auth;

import com.isininis.domain.UserAccount;
import com.isininis.repo.UserAccountRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CurrentUser {
    private final UserAccountRepository users;

    public CurrentUser(UserAccountRepository users) {
        this.users = users;
    }

    public UserAccount require() {
        UserAccount account = optional();
        if (account == null) {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.isAuthenticated() && authentication.getName() != null
                    && !"anonymousUser".equals(authentication.getName())) {
                UserAccount existing = users.findByEmail(authentication.getName()).orElse(null);
                if (existing != null && !existing.isEmailVerified()) {
                    throw new IllegalArgumentException("E-postanı doğrulaman gerekiyor.");
                }
            }
            throw new IllegalArgumentException("Giriş yapman gerekiyor.");
        }
        return account;
    }

    public UserAccount optional() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || authentication.getName() == null
                || "anonymousUser".equals(authentication.getName())) {
            return null;
        }
        UserAccount account = users.findByEmail(authentication.getName()).orElse(null);
        if (account == null || !account.isEmailVerified() || !account.isActive()) {
            return null;
        }
        return account;
    }
}
