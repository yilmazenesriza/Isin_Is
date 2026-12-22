package com.isininis.auth;

import com.isininis.domain.UserAccount;
import com.isininis.repo.UserAccountRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Component
public class AdminAccounts {
    private final UserAccountRepository users;
    private final String adminEmail;

    public AdminAccounts(UserAccountRepository users, @Value("${isinis.admin-email:}") String adminEmail) {
        this.users = users;
        this.adminEmail = adminEmail == null ? "" : adminEmail.trim().toLowerCase(Locale.ROOT);
    }

    @Transactional
    public UserAccount sync(UserAccount account) {
        if (account == null || adminEmail.isBlank()) {
            return account;
        }
        boolean shouldAdmin = adminEmail.equals(account.getEmail());
        if (account.isAdmin() != shouldAdmin) {
            account.setAdmin(shouldAdmin);
            return users.save(account);
        }
        return account;
    }

    public UserAccount requireAdmin(UserAccount account) {
        UserAccount synced = sync(account);
        if (synced == null || !synced.isAdmin()) {
            throw new IllegalArgumentException("Bu işlem için yetkin yok.");
        }
        return synced;
    }
}
