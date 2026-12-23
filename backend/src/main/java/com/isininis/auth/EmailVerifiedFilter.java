package com.isininis.auth;

import com.isininis.domain.UserAccount;
import com.isininis.repo.UserAccountRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class EmailVerifiedFilter extends OncePerRequestFilter {
    private final UserAccountRepository users;

    public EmailVerifiedFilter(UserAccountRepository users) {
        this.users = users;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String path = request.getRequestURI() == null ? "" : request.getRequestURI();
        if (authentication != null && authentication.isAuthenticated() && authentication.getName() != null
                && !"anonymousUser".equals(authentication.getName())
                && path.startsWith("/api/")
                && !path.startsWith("/api/auth/")) {
            UserAccount user = users.findByEmail(authentication.getName()).orElse(null);
            if (user == null || !user.isEmailVerified()) {
                response.setStatus(403);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"message\":\"E-postanı doğrulaman gerekiyor.\"}");
                return;
            }
        }
        filterChain.doFilter(request, response);
    }
}
