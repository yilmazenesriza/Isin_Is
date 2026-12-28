package com.isininis.auth;

import com.isininis.domain.Enums;
import com.isininis.domain.JobMatch;
import com.isininis.domain.JobPosting;
import com.isininis.domain.Profile;
import com.isininis.domain.QueryRun;
import com.isininis.domain.UserAccount;
import com.isininis.query.QueryService;
import com.isininis.repo.JobMatchRepository;
import com.isininis.repo.ProfileRepository;
import com.isininis.repo.QueryRunRepository;
import com.isininis.repo.UserAccountRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.InternetAddress;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
public class DailyDigestService {
    private static final Logger log = LoggerFactory.getLogger(DailyDigestService.class);
    private static final ZoneId ZONE = ZoneId.of("Europe/Istanbul");
    private static final int MAIL_LIMIT = 25;

    private final UserAccountRepository users;
    private final ProfileRepository profiles;
    private final JobMatchRepository matches;
    private final QueryRunRepository runs;
    private final QueryService queries;
    private final CurrentUser currentUser;
    private final ObjectProvider<JavaMailSender> mailSender;
    private final String mailFrom;
    private final String mailPassword;
    private final String publicUrl;
    private final AtomicBoolean running = new AtomicBoolean(false);

    public DailyDigestService(UserAccountRepository users, ProfileRepository profiles, JobMatchRepository matches,
                              QueryRunRepository runs, QueryService queries, CurrentUser currentUser,
                              ObjectProvider<JavaMailSender> mailSender,
                              @Value("${isinis.mail-from}") String mailFrom,
                              @Value("${isinis.mail-password}") String mailPassword,
                              @Value("${isinis.public-url}") String publicUrl) {
        this.users = users;
        this.profiles = profiles;
        this.matches = matches;
        this.runs = runs;
        this.queries = queries;
        this.currentUser = currentUser;
        this.mailSender = mailSender;
        this.mailFrom = mailFrom;
        this.mailPassword = mailPassword;
        this.publicUrl = publicUrl == null ? "https://isinis.com.tr" : publicUrl.replaceAll("/$", "");
    }

    @Transactional(readOnly = true)
    public Map<String, Object> current() {
        return view(currentUser.require());
    }

    @Transactional
    public Map<String, Object> save(Integer hour, Integer minute) {
        if (hour == null || minute == null || hour < 0 || hour > 23 || minute < 0 || minute > 59) {
            throw new IllegalArgumentException("Mail saati 00:00 ile 23:59 arasında olmalı.");
        }
        UserAccount user = currentUser.require();
        user.setDigestHour(hour);
        user.setDigestMinute(minute);
        users.save(user);
        return view(user);
    }

    @Scheduled(cron = "0 * * * * *", zone = "Europe/Istanbul")
    public void tick() {
        if (!running.compareAndSet(false, true)) {
            return;
        }
        try {
            ZonedDateTime now = ZonedDateTime.now(ZONE);
            Instant slot = now.withSecond(0).withNano(0).toInstant();
            List<Long> busy = new ArrayList<>();
            for (UserAccount user : users.findAll()) {
                try {
                    if (processIfDue(user, now, slot) == DigestOutcome.BUSY) {
                        busy.add(user.getId());
                    }
                } catch (RuntimeException ex) {
                    log.warn("Günlük sorgulama {} için tamamlanamadı: {}", user.getId(), ex.getMessage());
                }
            }
            retryBusy(busy, now, slot);
        } finally {
            running.set(false);
        }
    }

    private void retryBusy(List<Long> busy, ZonedDateTime now, Instant slot) {
        for (int attempt = 0; attempt < 8 && !busy.isEmpty(); attempt++) {
            try {
                Thread.sleep(15_000);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return;
            }
            List<Long> stillBusy = new ArrayList<>();
            for (Long userId : busy) {
                UserAccount user = users.findById(userId).orElse(null);
                try {
                    if (processIfDue(user, now, slot) == DigestOutcome.BUSY) {
                        stillBusy.add(userId);
                    }
                } catch (RuntimeException ex) {
                    log.warn("Günlük sorgulama {} için tamamlanamadı: {}", userId, ex.getMessage());
                }
            }
            busy = stillBusy;
        }
    }

    private DigestOutcome processIfDue(UserAccount user, ZonedDateTime now, Instant slot) {
        if (user == null || !user.isActive() || !user.isEmailVerified()) {
            return DigestOutcome.SKIPPED;
        }
        int hour = clampHour(user.getDigestHour());
        int minute = clampMinute(user.getDigestMinute());
        ZonedDateTime slotTime = now.toLocalDate().atTime(hour, minute).atZone(ZONE);
        if (now.isBefore(slotTime) || !now.isBefore(slotTime.plusMinutes(15))) {
            return DigestOutcome.SKIPPED;
        }
        Instant slotStart = slotTime.toInstant();
        if (user.getLastDigestAt() != null && !user.getLastDigestAt().isBefore(slotStart)) {
            return DigestOutcome.SKIPPED;
        }
        Profile profile = profiles.findByUserId(user.getId()).orElse(null);
        if (profile == null || profile.getId() == null || !profile.readyToQuery()) {
            markDigest(user.getId(), Instant.now());
            return DigestOutcome.DONE;
        }
        Set<Long> previousJobs = previousJobIds(profile.getId());
        QueryRun run = queries.runScheduled(profile.getId());
        if (run == null) {
            return DigestOutcome.BUSY;
        }
        Instant finished = Instant.now();
        if (run.getStatus() != Enums.QueryStatus.DONE) {
            log.warn("Günlük sorgulama {} için tarama tamamlanamadı.", user.getId());
            markDigest(user.getId(), finished);
            return DigestOutcome.DONE;
        }
        List<JobMatch> fresh = newMatches(profile.getId(), previousJobs);
        log.info("Günlük sorgulama {} için bitti. Yeni ilan: {}.", user.getId(), fresh.size());
        if (!fresh.isEmpty()) {
            try {
                sendMail(user.getEmail(), fresh);
                Instant mailedAt = Instant.now();
                alignLastQuery(profile.getId(), mailedAt);
                log.info("Günlük ilan e-postası {} için gönderildi. Yeni ilan: {}.", user.getId(), fresh.size());
            } catch (RuntimeException ex) {
                log.warn("Günlük ilan e-postası {} için gönderilemedi: {}", user.getId(), ex.getMessage());
            }
        }
        markDigest(user.getId(), Instant.now());
        return DigestOutcome.DONE;
    }

    private Set<Long> previousJobIds(Long profileId) {
        Set<Long> ids = new HashSet<>();
        for (JobMatch match : matches.findRecentByProfileId(profileId)) {
            if (match.getJob() != null && match.getJob().getId() != null) {
                ids.add(match.getJob().getId());
            }
        }
        return ids;
    }

    private List<JobMatch> newMatches(Long profileId, Set<Long> previousJobs) {
        List<JobMatch> fresh = new ArrayList<>();
        for (JobMatch match : matches.findRecentByProfileId(profileId)) {
            JobPosting job = match.getJob();
            if (job == null || job.getId() == null || previousJobs.contains(job.getId())) {
                continue;
            }
            fresh.add(match);
        }
        return fresh;
    }

    private void sendMail(String to, List<JobMatch> fresh) {
        if (mailPassword == null || mailPassword.isBlank() || mailSender.getIfAvailable() == null) {
            throw new IllegalArgumentException("Günlük ilan e-postası şu an gönderilemiyor.");
        }
        int total = fresh.size();
        List<JobMatch> shown = fresh.stream().limit(MAIL_LIMIT).toList();
        try {
            String html = new String(new ClassPathResource("mail/digest.html").getInputStream().readAllBytes(), StandardCharsets.UTF_8)
                    .replace("{{count}}", Integer.toString(total))
                    .replace("{{listings}}", listingHtml(shown, total))
                    .replace("{{listUrl}}", escape(publicUrl + "/ilanlar"))
                    .replace("{{homeUrl}}", escape(publicUrl));
            String plain = plainBody(shown, total);
            var message = mailSender.getObject().createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());
            helper.setFrom(new InternetAddress(mailFrom, "İşin İş", StandardCharsets.UTF_8.name()));
            helper.setTo(to);
            helper.setSubject("İşin İş: son sorgundan bu yana " + total + " yeni ilan");
            helper.setText(plain, html);
            mailSender.getObject().send(message);
        } catch (MessagingException | IOException | RuntimeException ex) {
            log.warn("Günlük ilan e-postası gönderilemedi: {}", ex.getMessage());
            throw new IllegalArgumentException("Günlük ilan e-postası gönderilemedi.");
        }
    }

    private void alignLastQuery(Long profileId, Instant mailedAt) {
        QueryRun latest = runs.findTopByProfileIdAndStatusOrderByIdDesc(profileId, Enums.QueryStatus.DONE).orElse(null);
        if (latest == null) {
            return;
        }
        Instant lastQuery = latest.getFinishedAt() != null ? latest.getFinishedAt() : latest.getStartedAt();
        if (lastQuery == null || lastQuery.isBefore(mailedAt)) {
            latest.setFinishedAt(mailedAt);
            runs.save(latest);
        }
    }

    private void markDigest(Long userId, Instant at) {
        users.findById(userId).ifPresent(user -> {
            user.setLastDigestAt(at);
            users.save(user);
        });
    }

    private Map<String, Object> view(UserAccount user) {
        Map<String, Object> body = new LinkedHashMap<>();
        int hour = clampHour(user.getDigestHour());
        int minute = clampMinute(user.getDigestMinute());
        body.put("hour", hour);
        body.put("minute", minute);
        body.put("time", String.format("%02d:%02d", hour, minute));
        body.put("email", user.getEmail());
        body.put("lastDigestAt", user.getLastDigestAt() == null ? null : user.getLastDigestAt().toString());
        return body;
    }

    private String listingHtml(List<JobMatch> shown, int total) {
        StringBuilder html = new StringBuilder();
        html.append("<table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" style=\"margin:0 0 8px;\">");
        for (JobMatch match : shown) {
            JobPosting job = match.getJob();
            html.append("<tr><td style=\"padding:12px 0;border-top:1px solid #ececec;font-family:Segoe UI,Arial,sans-serif;\">");
            html.append("<div style=\"font-size:16px;font-weight:700;color:#141414;\">").append(escape(title(job))).append("</div>");
            html.append("<div style=\"margin-top:4px;font-size:14px;color:#555555;\">")
                    .append(escape(city(job))).append(" · ").append(escape(company(job))).append("</div>");
            html.append("</td></tr>");
        }
        html.append("</table>");
        if (total > shown.size()) {
            html.append("<p style=\"margin:8px 0 0;font-size:14px;color:#555555;\">ve ")
                    .append(total - shown.size()).append(" ilan daha.</p>");
        }
        return html.toString();
    }

    private String plainBody(List<JobMatch> shown, int total) {
        StringBuilder body = new StringBuilder();
        body.append("Son sorgundan bu yana profiline uyan ").append(total).append(" yeni ilan var.\n\n");
        for (JobMatch match : shown) {
            JobPosting job = match.getJob();
            body.append("- ").append(title(job)).append('\n');
            body.append("  Şehir: ").append(city(job)).append('\n');
            body.append("  Firma: ").append(company(job)).append('\n');
        }
        if (total > shown.size()) {
            body.append("\nve ").append(total - shown.size()).append(" ilan daha.\n");
        }
        body.append("\nListe: ").append(publicUrl).append("/ilanlar\n");
        body.append("Mail saatini Hesap sayfasından değiştirebilirsin.\n");
        return body.toString();
    }

    private static String title(JobPosting job) {
        return job == null || job.getTitle() == null || job.getTitle().isBlank() ? "İlan" : job.getTitle();
    }

    private static String city(JobPosting job) {
        return job == null || job.getCity() == null || job.getCity().isBlank() ? "Belirtilmemiş" : job.getCity();
    }

    private static String company(JobPosting job) {
        return job == null || job.getOrganization() == null || job.getOrganization().isBlank()
                ? "Belirtilmemiş" : job.getOrganization();
    }

    private static int clampHour(int hour) {
        return hour < 0 || hour > 23 ? 8 : hour;
    }

    private static int clampMinute(int minute) {
        return minute < 0 || minute > 59 ? 15 : minute;
    }

    private static String escape(String value) {
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private enum DigestOutcome {
        SKIPPED, BUSY, DONE
    }
}
