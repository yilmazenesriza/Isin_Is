package com.isininis.auth;

import com.isininis.domain.JobMatch;
import com.isininis.domain.MerkeziPreferenceList;
import com.isininis.domain.Profile;
import com.isininis.domain.UserAccount;
import com.isininis.domain.UserLoginEvent;
import com.isininis.repo.JobMatchRepository;
import com.isininis.repo.EmailVerificationTokenRepository;
import com.isininis.repo.MerkeziPreferenceListRepository;
import com.isininis.repo.PasswordResetTokenRepository;
import com.isininis.repo.PaymentOrderRepository;
import com.isininis.repo.ProfileRepository;
import com.isininis.repo.QueryRunRepository;
import com.isininis.repo.UserAccountRepository;
import com.isininis.repo.UserLoginEventRepository;
import com.isininis.web.ApiResponses;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AccountService {
    private final CurrentUser currentUser;
    private final UserAccountRepository users;
    private final ProfileRepository profiles;
    private final JobMatchRepository matches;
    private final QueryRunRepository runs;
    private final PasswordResetTokenRepository resets;
    private final EmailVerificationTokenRepository verifications;
    private final PaymentOrderRepository payments;
    private final UserLoginEventRepository loginEvents;
    private final MerkeziPreferenceListRepository preferences;
    private final AuthService auth;
    private final PasswordEncoder passwords;

    public AccountService(CurrentUser currentUser, UserAccountRepository users, ProfileRepository profiles,
                          JobMatchRepository matches, QueryRunRepository runs, PasswordResetTokenRepository resets,
                          EmailVerificationTokenRepository verifications, PaymentOrderRepository payments,
                          UserLoginEventRepository loginEvents, MerkeziPreferenceListRepository preferences,
                          AuthService auth, PasswordEncoder passwords) {
        this.currentUser = currentUser;
        this.users = users;
        this.profiles = profiles;
        this.matches = matches;
        this.runs = runs;
        this.resets = resets;
        this.verifications = verifications;
        this.payments = payments;
        this.loginEvents = loginEvents;
        this.preferences = preferences;
        this.auth = auth;
        this.passwords = passwords;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> export(String confirmEmail, String password, HttpServletRequest request) {
        UserAccount user = currentUser.require();
        confirm(user, confirmEmail, password, request);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("email", user.getEmail());
        body.put("createdAt", user.getCreatedAt());
        body.put("privacyAcceptedAt", user.getPrivacyAcceptedAt());
        body.put("termsAcceptedAt", user.getTermsAcceptedAt());
        body.put("googleLinked", user.getGoogleSubject() != null && !user.getGoogleSubject().isBlank());
        body.put("subscriptionUntil", user.getSubscriptionUntil());
        body.put("subscriptionCancelAtPeriodEnd", user.isSubscriptionCancelAtPeriodEnd());
        body.put("subscriptionInterestAt", user.getSubscriptionInterestAt());
        body.put("matchAlertsEnabled", user.isMatchAlertsEnabled());
        body.put("deadlineAlertsEnabled", user.isDeadlineAlertsEnabled());
        body.put("lastMatchAlertAt", user.getLastMatchAlertAt());
        body.put("lastDeadlineAlertAt", user.getLastDeadlineAlertAt());
        body.put("digestEnabled", user.isDigestEnabled());
        body.put("digestHour", user.getDigestHour());
        body.put("digestMinute", user.getDigestMinute());
        body.put("digestPublishedWindow", user.getDigestPublishedWindow());
        body.put("digestWorkplaceModes", user.getDigestWorkplaceModes());
        body.put("digestSources", user.getDigestSources());
        body.put("lastDigestAt", user.getLastDigestAt());
        body.put("active", user.isActive());
        body.put("lastLoginAt", user.getLastLoginAt());
        body.put("lastLogoutAt", user.getLastLogoutAt());
        List<Map<String, Object>> loginRows = new ArrayList<>();
        for (UserLoginEvent event : loginEvents.findRecent(user.getId(), org.springframework.data.domain.PageRequest.of(0, 100))) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("loginAt", event.getLoginAt());
            row.put("logoutAt", event.getLogoutAt());
            loginRows.add(row);
        }
        body.put("logins", loginRows);
        Profile profile = profiles.findByUserId(user.getId()).orElse(null);
        body.put("profile", profile == null ? null : ApiResponses.ProfileResponse.from(profile));
        List<Map<String, Object>> matchRows = new ArrayList<>();
        if (profile != null && profile.getId() != null) {
            for (JobMatch match : matches.findByProfileId(profile.getId())) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("score", match.getScore());
                row.put("verdict", match.getVerdict());
                if (match.getJob() != null) {
                    row.put("title", match.getJob().getTitle());
                    row.put("url", match.getJob().getUrl());
                }
                matchRows.add(row);
            }
        }
        body.put("matches", matchRows);
        List<Map<String, Object>> preferenceRows = new ArrayList<>();
        for (MerkeziPreferenceList list : preferences.findByUserIdOrderByUpdatedAtDesc(user.getId())) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("catalog", list.getCatalogCode());
            row.put("codes", list.codeList());
            row.put("updatedAt", list.getUpdatedAt());
            preferenceRows.add(row);
        }
        body.put("merkeziPreferences", preferenceRows);
        return body;
    }

    @Transactional
    public void delete(String confirmEmail, String password, HttpServletRequest request) {
        UserAccount user = currentUser.require();
        confirm(user, confirmEmail, password, request);
        profiles.findByUserId(user.getId()).ifPresent(profile -> {
            if (profile.getId() != null) {
                matches.deleteAll(matches.findByProfileId(profile.getId()));
                runs.deleteByProfileId(profile.getId());
            }
            profiles.delete(profile);
        });
        resets.deleteByUserId(user.getId());
        verifications.deleteByUserId(user.getId());
        payments.deleteByUserId(user.getId());
        loginEvents.deleteByUserId(user.getId());
        preferences.deleteByUserId(user.getId());
        users.delete(user);
        auth.logout(request);
    }

    @Transactional
    public void changePassword(String currentPassword, String newPassword, HttpServletRequest request) {
        UserAccount user = currentUser.require();
        if (user.getPasswordHash() == null || user.getPasswordHash().isBlank()) {
            throw new IllegalArgumentException("Bu hesap Google ile açılmış. Şifre değiştirmek yerine Google ile giriş yap.");
        }
        auth.confirmSecret(user, currentPassword);
        AuthService.validatePassword(newPassword);
        if (passwords.matches(newPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Yeni şifre mevcut şifreden farklı olmalı.");
        }
        user.setPasswordHash(passwords.encode(newPassword));
        user.setSessionEpoch(user.getSessionEpoch() + 1);
        users.save(user);
        resets.deleteByUserId(user.getId());
        request.getSession(true).setAttribute(SessionEpochFilter.SESSION_EPOCH, user.getSessionEpoch());
    }

    private void confirm(UserAccount user, String confirmEmail, String password, HttpServletRequest request) {
        String expected = user.getEmail();
        String given = confirmEmail == null ? "" : confirmEmail.trim().toLowerCase();
        if (!expected.equals(given)) {
            throw new IllegalArgumentException("Onay için hesap e-postanı aynen yaz.");
        }
        if (user.getPasswordHash() == null || user.getPasswordHash().isBlank()) {
            if (!AccountReauth.ready(request)) {
                throw new IllegalArgumentException("Bu işlem için Google ile yeniden doğrula.");
            }
            return;
        }
        auth.confirmSecret(user, password);
    }
}
