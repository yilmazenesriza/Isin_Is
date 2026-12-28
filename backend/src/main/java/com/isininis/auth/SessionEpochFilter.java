package com.isininis.auth;

import com.isininis.domain.UserAccount;
import com.isininis.repo.UserAccountRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;

@Component
public class SessionEpochFilter extends OncePerRequestFilter {
    public static final String SESSION_EPOCH = "SESSION_EPOCH";
    private static final String LAST_SEEN_WRITE = "LAST_SEEN_WRITE";
    private static final Logger log = LoggerFactory.getLogger(SessionEpochFilter.class);

    private final UserAccountRepository users;
    private final LoginLogService loginLog;

    public SessionEpochFilter(UserAccountRepository users, LoginLogService loginLog) {
        this.users = users;
        this.loginLog = loginLog;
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
            if (user == null || !user.isActive() || actual != user.getSessionEpoch()) {
                SecurityContextHolder.clearContext();
                if (session != null) {
                    session.invalidate();
                }
            } else if (session != null) {
                touch(session);
            }
        }
        filterChain.doFilter(request, response);
    }

    private void touch(HttpSession session) {
        Instant now = Instant.now();
        Object stamp = session.getAttribute(LAST_SEEN_WRITE);
        if (stamp instanceof Instant last && last.isAfter(now.minus(Duration.ofMinutes(2)))) {
            return;
        }
        try {
            loginLog.touch(session.getId(), now);
            session.setAttribute(LAST_SEEN_WRITE, now);
        } catch (RuntimeException ex) {
            log.debug("Son görülme yazılamadı");
        }
    }
}
