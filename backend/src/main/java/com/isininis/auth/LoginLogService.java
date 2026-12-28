package com.isininis.auth;

import com.isininis.domain.UserAccount;
import com.isininis.domain.UserLoginEvent;
import com.isininis.repo.UserAccountRepository;
import com.isininis.repo.UserLoginEventRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class LoginLogService {
    private final UserAccountRepository users;
    private final UserLoginEventRepository events;
    private final Duration onlineWindow;

    public LoginLogService(UserAccountRepository users, UserLoginEventRepository events,
                           @Value("${server.servlet.session.timeout:30m}") Duration sessionTimeout) {
        this.users = users;
        this.events = events;
        this.onlineWindow = sessionTimeout == null || sessionTimeout.isZero() || sessionTimeout.isNegative()
                ? Duration.ofMinutes(30)
                : sessionTimeout;
    }

    @Transactional
    public void recordLogin(UserAccount user, String sessionId) {
        if (user == null || user.getId() == null || sessionId == null || sessionId.isBlank()) {
            return;
        }
        if (events.findBySessionId(sessionId).isPresent()) {
            return;
        }
        UserAccount managed = users.findById(user.getId()).orElse(null);
        if (managed == null) {
            return;
        }
        Instant now = Instant.now();
        UserLoginEvent event = new UserLoginEvent();
        event.setUser(managed);
        event.setSessionId(sessionId);
        event.setLoginAt(now);
        event.setLastSeenAt(now);
        events.save(event);
        managed.setLastLoginAt(now);
    }

    @Transactional
    public void recordLogout(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            return;
        }
        UserLoginEvent event = events.findBySessionId(sessionId).orElse(null);
        if (event == null || event.getLogoutAt() != null) {
            return;
        }
        Instant now = Instant.now();
        event.setLogoutAt(now);
        UserAccount user = event.getUser();
        if (user != null && (user.getLastLogoutAt() == null || now.isAfter(user.getLastLogoutAt()))) {
            user.setLastLogoutAt(now);
        }
    }

    @Transactional
    public void touch(String sessionId, Instant seenAt) {
        if (sessionId == null || sessionId.isBlank() || seenAt == null) {
            return;
        }
        UserLoginEvent event = events.findBySessionId(sessionId).orElse(null);
        if (event == null || event.getLogoutAt() != null) {
            return;
        }
        if (event.getLastSeenAt() == null || seenAt.isAfter(event.getLastSeenAt())) {
            event.setLastSeenAt(seenAt);
        }
    }

    @Transactional
    public void endOpenSessions(Long userId) {
        if (userId == null) {
            return;
        }
        Instant now = Instant.now();
        boolean closed = false;
        for (UserLoginEvent event : events.findOpen(userId)) {
            event.setLogoutAt(now);
            closed = true;
        }
        if (closed) {
            users.findById(userId).ifPresent(user -> user.setLastLogoutAt(now));
        }
    }

    @Transactional
    public void closeStale() {
        Instant now = Instant.now();
        Instant cutoff = now.minus(onlineWindow);
        for (UserLoginEvent event : events.findByLogoutAtIsNullAndLastSeenAtBefore(cutoff)) {
            Instant inferred = event.getLastSeenAt().plus(onlineWindow);
            if (inferred.isAfter(now)) {
                inferred = now;
            }
            event.setLogoutAt(inferred);
            UserAccount user = event.getUser();
            if (user != null && (user.getLastLogoutAt() == null || inferred.isAfter(user.getLastLogoutAt()))) {
                user.setLastLogoutAt(inferred);
            }
        }
    }

    @Transactional(readOnly = true)
    public Set<Long> onlineUserIds(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Set.of();
        }
        List<Long> online = events.findOnlineUserIds(ids, Instant.now().minus(onlineWindow));
        return new HashSet<>(online);
    }

    @Transactional(readOnly = true)
    public List<UserLoginEvent> recent(Long userId) {
        return events.findRecent(userId, PageRequest.of(0, 40));
    }

    @Transactional(readOnly = true)
    public List<UserLoginEvent> exportRecent(Long userId) {
        return events.findRecent(userId, PageRequest.of(0, 100));
    }
}
