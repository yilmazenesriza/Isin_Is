package com.isininis.query;

import com.isininis.auth.AdminAccounts;
import com.isininis.auth.CurrentUser;
import com.isininis.auth.SubscriptionService;
import com.isininis.domain.AppSetting;
import com.isininis.domain.Enums;
import com.isininis.domain.Profile;
import com.isininis.domain.QueryRun;
import com.isininis.domain.UserAccount;
import com.isininis.profile.ProfileService;
import com.isininis.repo.AppSettingRepository;
import com.isininis.repo.QueryRunRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;

@Service
public class QuerySettingsService {
    public static final String COOLDOWN_KEY = "queryCooldownMinutes";
    public static final int DEFAULT_MINUTES = 180;
    public static final int MAX_MINUTES = 7 * 24 * 60;

    private final AppSettingRepository settings;
    private final QueryRunRepository runs;
    private final ProfileService profiles;
    private final CurrentUser currentUser;
    private final AdminAccounts admins;
    private final SubscriptionService subscriptions;
    private final com.isininis.profile.GuestProfiles guests;

    public QuerySettingsService(AppSettingRepository settings, QueryRunRepository runs, ProfileService profiles,
                                CurrentUser currentUser, AdminAccounts admins, SubscriptionService subscriptions,
                                com.isininis.profile.GuestProfiles guests) {
        this.settings = settings;
        this.runs = runs;
        this.profiles = profiles;
        this.currentUser = currentUser;
        this.admins = admins;
        this.subscriptions = subscriptions;
        this.guests = guests;
    }

    @Transactional(readOnly = true)
    public int cooldownMinutes() {
        return settings.findById(COOLDOWN_KEY)
                .map(AppSetting::getValue)
                .map(this::parseMinutes)
                .orElse(DEFAULT_MINUTES);
    }

    @Transactional
    public int saveCooldownMinutes(int minutes) {
        admins.requireAdmin(currentUser.require());
        if (minutes < 0 || minutes > MAX_MINUTES) {
            throw new IllegalArgumentException("Sorgulama aralığı 0 ile 10080 dakika arasında olmalı.");
        }
        AppSetting setting = settings.findById(COOLDOWN_KEY).orElseGet(AppSetting::new);
        setting.setKey(COOLDOWN_KEY);
        setting.setValue(Integer.toString(minutes));
        settings.save(setting);
        return minutes;
    }

    @Transactional(readOnly = true)
    public QueryLimit currentLimit() {
        UserAccount user = currentUser.optional();
        if (user == null) {
            Profile guest = guests.current().orElse(null);
            boolean used = guest != null && guests.queryUsed(guest.getId());
            return new QueryLimit(false, 0, null, 0, true, used);
        }
        user = admins.sync(user);
        int minutes = cooldownMinutes();
        Profile profile = profiles.current();
        QueryRun latest = profile.getId() == null
                ? null
                : runs.findTopByProfileIdAndStatusOrderByIdDesc(profile.getId(), Enums.QueryStatus.DONE).orElse(null);
        boolean paid = subscriptions.active(user);
        Instant nextAllowedAt = paid ? null : nextAllowedAt(user, latest, minutes);
        long remaining = nextAllowedAt == null ? 0 : Math.max(0, Duration.between(Instant.now(), nextAllowedAt).getSeconds());
        return new QueryLimit(user.isAdmin() || paid, paid ? 0 : minutes, nextAllowedAt, remaining, false, false);
    }

    public void assertAllowed(UserAccount user, Long profileId) {
        UserAccount synced = admins.sync(user);
        if (synced.isAdmin() || subscriptions.active(synced)) {
            return;
        }
        int minutes = cooldownMinutes();
        if (minutes <= 0 || profileId == null) {
            return;
        }
        QueryRun latest = runs.findTopByProfileIdAndStatusOrderByIdDesc(profileId, Enums.QueryStatus.DONE).orElse(null);
        Instant nextAllowedAt = nextAllowedAt(synced, latest, minutes);
        if (nextAllowedAt != null && Instant.now().isBefore(nextAllowedAt)) {
            throw new IllegalArgumentException(waitMessage(nextAllowedAt));
        }
    }

    Instant nextAllowedAt(UserAccount user, QueryRun latest, int minutes) {
        if (user.isAdmin() || minutes <= 0 || latest == null || latest.getStartedAt() == null) {
            return null;
        }
        return latest.getStartedAt().plus(Duration.ofMinutes(minutes));
    }

    private int parseMinutes(String raw) {
        try {
            int value = Integer.parseInt(raw);
            if (value < 0 || value > MAX_MINUTES) {
                return DEFAULT_MINUTES;
            }
            return value;
        } catch (NumberFormatException ex) {
            return DEFAULT_MINUTES;
        }
    }

    private String waitMessage(Instant nextAllowedAt) {
        long seconds = Math.max(1, Duration.between(Instant.now(), nextAllowedAt).getSeconds());
        long totalMinutes = Math.max(1, (seconds + 59) / 60);
        long hours = totalMinutes / 60;
        long minutes = totalMinutes % 60;
        if (hours > 0 && minutes > 0) {
            return "Yeni sorgulama için " + hours + " saat " + minutes + " dakika beklemen gerekiyor.";
        }
        if (hours > 0) {
            return "Yeni sorgulama için " + hours + " saat beklemen gerekiyor.";
        }
        return "Yeni sorgulama için " + Math.max(1, minutes) + " dakika beklemen gerekiyor.";
    }

    public record QueryLimit(boolean admin, int cooldownMinutes, Instant nextAllowedAt, long remainingSeconds,
                             boolean guest, boolean guestQueryUsed) {
    }
}
