package com.isininis.auth;

import com.isininis.domain.Profile;
import com.isininis.domain.UserAccount;
import com.isininis.domain.UserLoginEvent;
import com.isininis.repo.ProfileRepository;
import com.isininis.repo.UserAccountRepository;
import com.isininis.text.TextKit;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class MemberAdminService {
    private final UserAccountRepository users;
    private final ProfileRepository profiles;
    private final CurrentUser currentUser;
    private final AdminAccounts admins;
    private final LoginLogService loginLog;

    public MemberAdminService(UserAccountRepository users, ProfileRepository profiles, CurrentUser currentUser,
                              AdminAccounts admins, LoginLogService loginLog) {
        this.users = users;
        this.profiles = profiles;
        this.currentUser = currentUser;
        this.admins = admins;
        this.loginLog = loginLog;
    }

    @Transactional
    public List<MemberSummary> list(String query) {
        loginLog.closeStale();
        UserAccount actor = currentUser.require();
        String needle = needle(query);
        List<UserAccount> accounts = users.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
        List<Long> ids = accounts.stream().map(UserAccount::getId).toList();
        Map<Long, Profile> byUser = profilesByUser(ids);
        Set<Long> online = loginLog.onlineUserIds(ids);
        List<MemberSummary> rows = new ArrayList<>();
        for (UserAccount account : accounts) {
            Profile profile = byUser.get(account.getId());
            if (!needle.isEmpty() && !matches(account, profile, needle)) {
                continue;
            }
            rows.add(summary(actor, account, profile, online.contains(account.getId())));
            if (rows.size() >= 300) {
                break;
            }
        }
        return rows;
    }

    @Transactional
    public MemberDetail get(long id) {
        loginLog.closeStale();
        UserAccount actor = currentUser.require();
        UserAccount account = users.findById(id).orElseThrow(() -> new IllegalArgumentException("Üye bulunamadı."));
        Profile profile = profiles.findByUserId(account.getId()).orElse(null);
        boolean online = loginLog.onlineUserIds(List.of(account.getId())).contains(account.getId());
        return detail(actor, account, profile, online);
    }

    @Transactional
    public MemberDetail update(long id, String email, String fullName, Boolean admin, Boolean active) {
        UserAccount actor = currentUser.require();
        UserAccount account = users.findById(id).orElseThrow(() -> new IllegalArgumentException("Üye bulunamadı."));
        String normalized = AuthService.normalizeEmail(email);
        if (admins.isBootstrap(account) && !normalized.equals(account.getEmail())) {
            throw new IllegalArgumentException("Ana admin hesabının e-postası değiştirilemez.");
        }
        users.findByEmail(normalized).ifPresent(other -> {
            if (!other.getId().equals(account.getId())) {
                throw new IllegalArgumentException("Bu e-posta başka bir üyede kayıtlı.");
            }
        });
        boolean nextAdmin = admin == null ? account.isAdmin() : admin;
        boolean nextActive = active == null ? account.isActive() : active;
        if (admins.isBootstrap(account)) {
            nextAdmin = true;
            nextActive = true;
        }
        boolean self = actor.getId().equals(account.getId());
        if (self && account.isAdmin() && !nextAdmin) {
            throw new IllegalArgumentException("Kendi admin yetkini kaldıramazsın.");
        }
        if (self && account.isActive() && !nextActive) {
            throw new IllegalArgumentException("Kendi hesabını durduramazsın.");
        }
        boolean emailChanged = !normalized.equals(account.getEmail());
        boolean deactivated = account.isActive() && !nextActive;
        account.setEmail(normalized);
        account.setAdmin(nextAdmin);
        account.setActive(nextActive);
        if (emailChanged || deactivated) {
            account.setSessionEpoch(account.getSessionEpoch() + 1);
            loginLog.endOpenSessions(account.getId());
        }
        Profile profile = profiles.findByUserId(account.getId()).orElseGet(() -> createProfile(account));
        profile.setFullName(TextKit.clip(fullName, 80));
        profile.setUpdatedAt(Instant.now());
        profiles.save(profile);
        users.save(account);
        boolean online = !deactivated && loginLog.onlineUserIds(List.of(account.getId())).contains(account.getId());
        return detail(actor, account, profile, online);
    }

    private Profile createProfile(UserAccount account) {
        Profile profile = new Profile();
        profile.setUser(account);
        return profiles.save(profile);
    }

    private Map<Long, Profile> profilesByUser(List<Long> ids) {
        Map<Long, Profile> byUser = new HashMap<>();
        if (ids.isEmpty()) {
            return byUser;
        }
        for (Profile profile : profiles.findByUserIds(ids)) {
            if (profile.getUser() != null && profile.getUser().getId() != null) {
                byUser.put(profile.getUser().getId(), profile);
            }
        }
        return byUser;
    }

    private static boolean matches(UserAccount account, Profile profile, String needle) {
        if (account.getEmail() != null && account.getEmail().contains(needle)) {
            return true;
        }
        String name = profile == null || profile.getFullName() == null ? "" : profile.getFullName().toLowerCase(Locale.ROOT);
        return name.contains(needle);
    }

    private static String needle(String query) {
        if (query == null) {
            return "";
        }
        String trimmed = query.trim().toLowerCase(Locale.ROOT).replace("%", "").replace("_", "");
        return trimmed.length() > 80 ? trimmed.substring(0, 80) : trimmed;
    }

    private MemberSummary summary(UserAccount actor, UserAccount account, Profile profile, boolean online) {
        return new MemberSummary(
                account.getId(),
                account.getEmail(),
                profile == null || profile.getFullName() == null ? "" : profile.getFullName(),
                profile == null || profile.getCity() == null ? "" : profile.getCity(),
                account.isAdmin(),
                account.isActive(),
                online && account.isActive(),
                account.isEmailVerified(),
                account.getGoogleSubject() != null && !account.getGoogleSubject().isBlank(),
                account.getCreatedAt(),
                account.getLastLoginAt(),
                account.getLastLogoutAt(),
                account.getSubscriptionUntil(),
                actor.getId().equals(account.getId()),
                admins.isBootstrap(account)
        );
    }

    private MemberDetail detail(UserAccount actor, UserAccount account, Profile profile, boolean online) {
        List<LoginRow> logins = new ArrayList<>();
        for (UserLoginEvent event : loginLog.recent(account.getId())) {
            logins.add(new LoginRow(event.getLoginAt(), event.getLogoutAt()));
        }
        logins.sort(Comparator.comparing(LoginRow::loginAt, Comparator.nullsLast(Comparator.reverseOrder())));
        MemberSummary base = summary(actor, account, profile, online);
        return new MemberDetail(
                base.id(),
                base.email(),
                base.fullName(),
                base.city(),
                profile == null || profile.getDepartment() == null ? "" : profile.getDepartment(),
                base.admin(),
                base.active(),
                base.online(),
                base.emailVerified(),
                base.google(),
                base.createdAt(),
                base.lastLoginAt(),
                base.lastLogoutAt(),
                base.subscriptionUntil(),
                account.getPrivacyAcceptedAt(),
                account.getTermsAcceptedAt(),
                base.self(),
                base.protectedAdmin(),
                logins
        );
    }

    public record LoginRow(Instant loginAt, Instant logoutAt) {}

    public record MemberSummary(
            long id,
            String email,
            String fullName,
            String city,
            boolean admin,
            boolean active,
            boolean online,
            boolean emailVerified,
            boolean google,
            Instant createdAt,
            Instant lastLoginAt,
            Instant lastLogoutAt,
            Instant subscriptionUntil,
            boolean self,
            boolean protectedAdmin
    ) {}

    public record MemberDetail(
            long id,
            String email,
            String fullName,
            String city,
            String department,
            boolean admin,
            boolean active,
            boolean online,
            boolean emailVerified,
            boolean google,
            Instant createdAt,
            Instant lastLoginAt,
            Instant lastLogoutAt,
            Instant subscriptionUntil,
            Instant privacyAcceptedAt,
            Instant termsAcceptedAt,
            boolean self,
            boolean protectedAdmin,
            List<LoginRow> logins
    ) {}
}
