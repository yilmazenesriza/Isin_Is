package com.isininis.auth;

import com.isininis.domain.JobMatch;
import com.isininis.domain.Profile;
import com.isininis.domain.UserAccount;
import com.isininis.repo.JobMatchRepository;
import com.isininis.repo.EmailVerificationTokenRepository;
import com.isininis.repo.PasswordResetTokenRepository;
import com.isininis.repo.ProfileRepository;
import com.isininis.repo.QueryRunRepository;
import com.isininis.repo.UserAccountRepository;
import com.isininis.web.ApiResponses;
import jakarta.servlet.http.HttpServletRequest;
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
    private final AuthService auth;

    public AccountService(CurrentUser currentUser, UserAccountRepository users, ProfileRepository profiles,
                          JobMatchRepository matches, QueryRunRepository runs, PasswordResetTokenRepository resets,
                          EmailVerificationTokenRepository verifications, AuthService auth) {
        this.currentUser = currentUser;
        this.users = users;
        this.profiles = profiles;
        this.matches = matches;
        this.runs = runs;
        this.resets = resets;
        this.verifications = verifications;
        this.auth = auth;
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
        users.delete(user);
        auth.logout(request);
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
