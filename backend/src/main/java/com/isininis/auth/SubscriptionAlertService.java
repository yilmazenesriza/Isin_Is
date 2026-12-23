package com.isininis.auth;

import com.isininis.domain.JobMatch;
import com.isininis.domain.Profile;
import com.isininis.domain.UserAccount;
import com.isininis.repo.JobMatchRepository;
import com.isininis.repo.ProfileRepository;
import com.isininis.repo.UserAccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class SubscriptionAlertService {
    private static final Logger log = LoggerFactory.getLogger(SubscriptionAlertService.class);
    private static final ZoneId ZONE = ZoneId.of("Europe/Istanbul");

    private final UserAccountRepository users;
    private final ProfileRepository profiles;
    private final JobMatchRepository matches;
    private final ObjectProvider<JavaMailSender> mailSender;
    private final CurrentUser currentUser;
    private final AdminAccounts admins;
    private final SubscriptionService subscriptions;
    private final String mailFrom;
    private final String mailPassword;
    private final String publicUrl;

    public SubscriptionAlertService(UserAccountRepository users, ProfileRepository profiles, JobMatchRepository matches,
                                    ObjectProvider<JavaMailSender> mailSender, CurrentUser currentUser,
                                    AdminAccounts admins, SubscriptionService subscriptions,
                                    @Value("${isinis.mail-from}") String mailFrom,
                                    @Value("${isinis.mail-password}") String mailPassword,
                                    @Value("${isinis.public-url}") String publicUrl) {
        this.users = users;
        this.profiles = profiles;
        this.matches = matches;
        this.mailSender = mailSender;
        this.currentUser = currentUser;
        this.admins = admins;
        this.subscriptions = subscriptions;
        this.mailFrom = mailFrom;
        this.mailPassword = mailPassword;
        this.publicUrl = publicUrl == null ? "https://isinis.com.tr" : publicUrl.replaceAll("/$", "");
    }

    @Transactional
    public Map<String, Object> current() {
        return view(admins.sync(currentUser.require()));
    }

    @Transactional
    public Map<String, Object> save(Boolean matchAlerts, Boolean deadlineAlerts) {
        if (matchAlerts == null || deadlineAlerts == null) {
            throw new IllegalArgumentException("Bildirim tercihlerini seç.");
        }
        UserAccount user = admins.sync(currentUser.require());
        if (!entitled(user)) {
            throw new IllegalArgumentException("Bildirim ayarları ücretli planda açılır.");
        }
        user.setMatchAlertsEnabled(matchAlerts);
        user.setDeadlineAlertsEnabled(deadlineAlerts);
        users.save(user);
        return view(user);
    }

    @Scheduled(cron = "0 15 8 * * *", zone = "Europe/Istanbul")
    @Transactional
    public void sendDailyAlerts() {
        if (mailPassword == null || mailPassword.isBlank() || mailSender.getIfAvailable() == null) {
            return;
        }
        Instant now = Instant.now();
        LocalDate today = LocalDate.now(ZONE);
        for (UserAccount user : recipients(now)) {
            try {
                if (!user.isMatchAlertsEnabled() && !user.isDeadlineAlertsEnabled()) {
                    continue;
                }
                notifyUser(user, now, today, false);
            } catch (RuntimeException ex) {
                log.warn("Ücretli plan bildirimi gönderilemedi: {}", ex.getMessage());
            }
        }
    }

    @Transactional
    public Map<String, Object> sendNow() {
        return sendNow(admins.sync(currentUser.require()));
    }

    @Transactional
    public Map<String, Object> sendNow(UserAccount user) {
        if (user == null || !entitled(user)) {
            throw new IllegalArgumentException("Bu işlem için yetkin yok.");
        }
        if (!user.isMatchAlertsEnabled() && !user.isDeadlineAlertsEnabled()) {
            throw new IllegalArgumentException("Bildirimler kapalı. Hesap sayfasından açabilirsin.");
        }
        if (mailPassword == null || mailPassword.isBlank() || mailSender.getIfAvailable() == null) {
            throw new IllegalArgumentException("Bildirim e-postası şu an gönderilemiyor.");
        }
        AlertResult result = notifyUser(user, Instant.now(), LocalDate.now(ZONE), true);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("sent", result.sent());
        body.put("fresh", result.fresh());
        body.put("closing", result.closing());
        body.put("message", result.sent()
                ? "Bildirim e-postası gönderildi."
                : "Gönderilecek yeni eşleşme veya yaklaşan son başvuru yok.");
        return body;
    }

    private boolean entitled(UserAccount user) {
        return user != null && (user.isAdmin() || subscriptions.active(user));
    }

    private Map<String, Object> view(UserAccount user) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("entitled", entitled(user));
        body.put("email", user.getEmail());
        body.put("matchAlerts", user.isMatchAlertsEnabled());
        body.put("deadlineAlerts", user.isDeadlineAlertsEnabled());
        body.put("lastMatchAlertAt", user.getLastMatchAlertAt() == null ? null : user.getLastMatchAlertAt().toString());
        body.put("lastDeadlineAlertAt", user.getLastDeadlineAlertAt() == null ? null : user.getLastDeadlineAlertAt().toString());
        return body;
    }

    private List<UserAccount> recipients(Instant now) {
        Set<Long> seen = new LinkedHashSet<>();
        List<UserAccount> rows = new ArrayList<>();
        for (UserAccount user : users.findBySubscriptionUntilAfter(now)) {
            if (seen.add(user.getId())) {
                rows.add(user);
            }
        }
        for (UserAccount user : users.findByAdminTrue()) {
            if (seen.add(user.getId())) {
                rows.add(user);
            }
        }
        return rows;
    }

    private AlertResult notifyUser(UserAccount user, Instant now, LocalDate today, boolean manual) {
        Profile profile = profiles.findByUserId(user.getId()).orElse(null);
        if (profile == null || profile.getId() == null) {
            return new AlertResult(false, 0, 0);
        }
        Instant matchAfter = manual
                ? now.minusSeconds(7 * 24 * 3600)
                : (user.getLastMatchAlertAt() == null ? now.minusSeconds(24 * 3600) : user.getLastMatchAlertAt());
        List<JobMatch> fresh = user.isMatchAlertsEnabled()
                ? matches.findNewByProfileId(profile.getId(), matchAfter)
                : List.of();
        if (manual && user.isMatchAlertsEnabled() && fresh.isEmpty()) {
            fresh = matches.findRecentByProfileId(profile.getId()).stream().limit(12).toList();
        }
        Instant deadlineAfter = user.getLastDeadlineAlertAt() == null ? Instant.EPOCH : user.getLastDeadlineAlertAt();
        boolean deadlineDue = user.isDeadlineAlertsEnabled()
                && (manual || deadlineAfter.isBefore(now.minusSeconds(20 * 3600)));
        List<JobMatch> closing = deadlineDue
                ? matches.findDeadlinesByProfileId(profile.getId(), today, today.plusDays(3))
                : List.of();
        if (fresh.isEmpty() && closing.isEmpty()) {
            return new AlertResult(false, 0, 0);
        }
        StringBuilder body = new StringBuilder();
        body.append("İşin İş ücretli plan bildirimi\n\n");
        if (!fresh.isEmpty()) {
            body.append("Yeni uyan ilanlar:\n");
            fresh.stream().limit(12).forEach(match -> appendMatch(body, match));
            body.append('\n');
        }
        if (!closing.isEmpty()) {
            body.append("Son başvurusu yaklaşan ilanlar:\n");
            closing.stream().limit(12).forEach(match -> appendMatch(body, match));
            body.append('\n');
        }
        body.append("Liste: ").append(publicUrl).append("/ilanlar\n");
        body.append("Başvurudan önce ilanın kendi sayfasını aç.\n");
        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setFrom(mailFrom);
        mail.setTo(user.getEmail());
        mail.setSubject("İşin İş: yeni uyan ilanlar");
        mail.setText(body.toString());
        try {
            mailSender.getObject().send(mail);
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException("Bildirim e-postası gönderilemedi.");
        }
        if (!fresh.isEmpty()) {
            user.setLastMatchAlertAt(now);
        }
        if (!closing.isEmpty()) {
            user.setLastDeadlineAlertAt(now);
        }
        users.save(user);
        return new AlertResult(true, fresh.size(), closing.size());
    }

    private record AlertResult(boolean sent, int fresh, int closing) {}

    private static void appendMatch(StringBuilder body, JobMatch match) {
        String title = match.getJob() == null || match.getJob().getTitle() == null ? "İlan" : match.getJob().getTitle();
        body.append("- ").append(title);
        if (match.getJob() != null && match.getJob().getDeadline() != null) {
            body.append(" (son başvuru ").append(match.getJob().getDeadline()).append(')');
        }
        body.append('\n');
    }
}
