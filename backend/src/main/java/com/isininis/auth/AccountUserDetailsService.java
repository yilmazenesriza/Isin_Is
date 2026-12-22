package com.isininis.auth;

import com.isininis.domain.UserAccount;
import com.isininis.repo.UserAccountRepository;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AccountUserDetailsService implements UserDetailsService {
    private final UserAccountRepository users;

    public AccountUserDetailsService(UserAccountRepository users) {
        this.users = users;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        UserAccount account = users.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("Kullanıcı bulunamadı."));
        boolean googleOnly = account.getPasswordHash() == null || account.getPasswordHash().isBlank();
        return User.withUsername(account.getEmail())
                .password(googleOnly ? "{noop}google-only-account" : account.getPasswordHash())
                .authorities(AuthorityUtils.createAuthorityList("ROLE_USER"))
                .disabled(googleOnly)
                .build();
    }
}
