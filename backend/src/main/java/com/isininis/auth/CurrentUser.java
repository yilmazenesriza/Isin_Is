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
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || authentication.getName() == null) {
            throw new IllegalArgumentException("Giriş yapman gerekiyor.");
        }
        UserAccount account = users.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("Giriş yapman gerekiyor."));
        if (!account.isEmailVerified()) {
            throw new IllegalArgumentException("E-postanı doğrulaman gerekiyor.");
        }
        return account;
    }
}
