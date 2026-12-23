package com.isininis.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class GoogleLoginSuccessHandler implements AuthenticationSuccessHandler {
    private final AuthService auth;

    public GoogleLoginSuccessHandler(AuthService auth) {
        this.auth = auth;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication)
            throws IOException {
        if (!(authentication.getPrincipal() instanceof OidcUser user) || user.getEmail() == null || user.getEmail().isBlank()) {
            response.sendRedirect("/giris?hata=google");
            return;
        }
        if (!Boolean.TRUE.equals(user.getEmailVerified())) {
            response.sendRedirect("/giris?hata=google");
            return;
        }
        try {
            String reauthEmail = AccountReauth.consumeIntent(request);
            if (reauthEmail != null) {
                if (!reauthEmail.equalsIgnoreCase(user.getEmail())) {
                    response.sendRedirect("/hesap?hata=dogrulama");
                    return;
                }
                auth.loginWithGoogle(user.getSubject(), user.getEmail(), request, response);
                AccountReauth.markReady(request);
                response.sendRedirect("/hesap?dogrulandi=1");
                return;
            }
            var account = auth.loginWithGoogle(user.getSubject(), user.getEmail(), request, response);
            if (account.getPrivacyAcceptedAt() == null || account.getTermsAcceptedAt() == null) {
                response.sendRedirect("/onay");
            } else {
                response.sendRedirect("/");
            }
        } catch (RuntimeException ex) {
            response.sendRedirect("/giris?hata=google");
        }
    }
}
