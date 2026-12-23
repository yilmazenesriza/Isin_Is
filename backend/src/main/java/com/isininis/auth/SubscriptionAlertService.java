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
import java.util.List;

@Service
public class SubscriptionAlertService {
    private static final Logger log = LoggerFactory.getLogger(SubscriptionAlertService.class);
    private static final ZoneId ZONE = ZoneId.of("Europe/Istanbul");

    private final UserAccountRepository users;
    private final ProfileRepository profiles;
    private final JobMatchRepository matches;
    private final ObjectProvider<JavaMailSender> mailSender;
    private final String mailFrom;
    private final String mailPassword;
    private final String publicUrl;

    public SubscriptionAlertService(UserAccountRepository users, ProfileRepository profiles, JobMatchRepository matches,
                                    ObjectProvider<JavaMailSender> mailSender,
                                    @Value("${isinis.mail-from}") String mailFrom,
                                    @Value("${isinis.mail-password}") String mailPassword,
                                    @Value("${isinis.public-url}") String publicUrl) {
        this.users = users;
        this.profiles = profiles;
        this.matches = matches;
        this.mailSender = mailSender;
        this.mailFrom = mailFrom;
        this.mailPassword = mailPassword;
        this.publicUrl = publicUrl == null ? "https://isinis.com.tr" : publicUrl.replaceAll("/$", "");
    }

    @Scheduled(cron = "0 15 8 * * *", zone = "Europe/Istanbul")
    @Transactional
    public void sendDailyAlerts() {
        if (mailPassword == null || mailPassword.isBlank() || mailSender.getIfAvailable() == null) {
            return;
        }
        Instant now = Instant.now();
        LocalDate today = LocalDate.now(ZONE);
        for (UserAccount user : users.findBySubscriptionUntilAfter(now)) {
            try {
                notifyUser(user, now, today);
            } catch (RuntimeException ex) {
                log.warn("Ücretli plan bildirimi gönderilemedi: {}", ex.getMessage());
            }
        }
    }

    private void notifyUser(UserAccount user, Instant now, LocalDate today) {
        Profile profile = profiles.findByUserId(user.getId()).orElse(null);
        if (profile == null || profile.getId() == null) {
            return;
        }
        Instant matchAfter = user.getLastMatchAlertAt() == null ? now.minusSeconds(24 * 3600) : user.getLastMatchAlertAt();
        List<JobMatch> fresh = matches.findNewByProfileId(profile.getId(), matchAfter);
        Instant deadlineAfter = user.getLastDeadlineAlertAt() == null ? Instant.EPOCH : user.getLastDeadlineAlertAt();
        boolean deadlineDue = deadlineAfter.isBefore(now.minusSeconds(20 * 3600));
        List<JobMatch> closing = deadlineDue
                ? matches.findDeadlinesByProfileId(profile.getId(), today, today.plusDays(3))
                : List.of();
        if (fresh.isEmpty() && closing.isEmpty()) {
            return;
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
        mailSender.getObject().send(mail);
        if (!fresh.isEmpty()) {
            user.setLastMatchAlertAt(now);
        }
        if (!closing.isEmpty()) {
            user.setLastDeadlineAlertAt(now);
        }
        users.save(user);
    }

    private static void appendMatch(StringBuilder body, JobMatch match) {
        String title = match.getJob() == null || match.getJob().getTitle() == null ? "İlan" : match.getJob().getTitle();
        body.append("- ").append(title);
        if (match.getJob() != null && match.getJob().getDeadline() != null) {
            body.append(" (son başvuru ").append(match.getJob().getDeadline()).append(')');
        }
        body.append('\n');
    }
}
