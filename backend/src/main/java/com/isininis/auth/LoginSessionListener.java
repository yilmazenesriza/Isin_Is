package com.isininis.auth;

import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class LoginSessionListener implements HttpSessionListener {
    private static final Logger log = LoggerFactory.getLogger(LoginSessionListener.class);

    private final LoginLogService logs;

    public LoginSessionListener(LoginLogService logs) {
        this.logs = logs;
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent event) {
        if (event.getSession() == null) {
            return;
        }
        try {
            logs.recordLogout(event.getSession().getId());
        } catch (RuntimeException ex) {
            log.warn("Çıkış zamanı yazılamadı");
        }
    }
}
