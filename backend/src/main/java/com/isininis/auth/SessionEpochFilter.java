package com.isininis.auth;

import com.isininis.domain.UserAccount;
import com.isininis.repo.UserAccountRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class SessionEpochFilter extends OncePerRequestFilter {
    public static final String SESSION_EPOCH = "SESSION_EPOCH";

    private final UserAccountRepository users;

    public SessionEpochFilter(UserAccountRepository users) {
        this.users = users;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated() && authentication.getName() != null
                && !"anonymousUser".equals(authentication.getName())) {
            UserAccount user = users.findByEmail(authentication.getName()).orElse(null);
            HttpSession session = request.getSession(false);
            Object stored = session == null ? null : session.getAttribute(SESSION_EPOCH);
            int actual = stored instanceof Integer value ? value : 0;
            if (user == null || actual != user.getSessionEpoch()) {
                SecurityContextHolder.clearContext();
                if (session != null) {
                    session.invalidate();
                }
            }
        }
        filterChain.doFilter(request, response);
    }
}
