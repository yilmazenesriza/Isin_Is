package com.isininis.auth;

import com.isininis.domain.Enums;
import com.isininis.domain.JobMatch;
import com.isininis.domain.JobPosting;
import com.isininis.domain.Profile;
import com.isininis.domain.QueryRun;
import com.isininis.domain.UserAccount;
import com.isininis.query.Deadlines;
import com.isininis.query.PublishedWindows;
import com.isininis.query.QueryService;
import com.isininis.query.WorkplaceModes;
import com.isininis.repo.JobMatchRepository;
import com.isininis.repo.ProfileRepository;
import com.isininis.repo.QueryRunRepository;
import com.isininis.repo.UserAccountRepository;
import com.isininis.text.SafeUrls;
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
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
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
    private static final int DEADLINE_LIMIT = 12;
    private static final int DEADLINE_DAYS = 3;
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("dd.MM.yyyy");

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
    public Map<String, Object> save(Boolean enabled, Integer hour, Integer minute, String publishedWindow,
                                    List<String> workplaceModes, List<String> sources) {
        if (enabled == null) {
            throw new IllegalArgumentException("Günlük ilan mailini isteyip istemediğini seç.");
        }
        if (hour == null || minute == null || hour < 0 || hour > 23 || minute < 0 || minute > 59) {
            throw new IllegalArgumentException("Mail saati 00:00 ile 23:59 arasında olmalı.");
        }
        String window = PublishedWindows.normalize(publishedWindow);
        String modes = workplaceModes == null ? "" : WorkplaceModes.normalize(workplaceModes);
        String selectedSources = sources == null ? "" : sourcesText(sources);
        UserAccount user = currentUser.require();
        boolean unchanged = user.isDigestEnabled() == enabled
                && clampHour(user.getDigestHour()) == hour
                && clampMinute(user.getDigestMinute()) == minute
                && window.equals(blank(user.getDigestPublishedWindow()))
                && modes.equals(blank(user.getDigestWorkplaceModes()))
                && selectedSources.equals(blank(user.getDigestSources()));
        if (unchanged) {
            return view(user);
        }
        if (changedToday(user)) {
            throw new IllegalArgumentException("Günlük ilan maili ayarını günde bir kez değiştirebilirsin. Yarın tekrar değiştirebilirsin.");
        }
        user.setDigestEnabled(enabled);
        user.setDigestHour(hour);
        user.setDigestMinute(minute);
        user.setDigestPublishedWindow(window);
        user.setDigestWorkplaceModes(modes);
        user.setDigestSources(selectedSources);
        user.setDigestSettingsChangedAt(Instant.now());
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
        if (user == null || !user.isActive() || !user.isEmailVerified() || !user.isDigestEnabled()) {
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
        if (digestedToday(user, now.toLocalDate())) {
            return DigestOutcome.SKIPPED;
        }
        Profile profile = profiles.findByUserId(user.getId()).orElse(null);
        if (profile == null || profile.getId() == null || !profile.readyToQuery()) {
            markDigest(user.getId(), Instant.now());
            return DigestOutcome.DONE;
        }
        Set<Long> previousJobs = previousJobIds(profile.getId());
        QueryRun run = queries.runScheduled(
                profile.getId(),
                sourceList(user.getDigestSources()),
                blank(user.getDigestPublishedWindow()),
                modeList(user.getDigestWorkplaceModes()));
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
        List<JobMatch> closing = closingMatches(profile.getId(), fresh);
        log.info("Günlük sorgulama {} için bitti. Yeni ilan: {}. Yaklaşan son başvuru: {}.",
                user.getId(), fresh.size(), closing.size());
        if (!fresh.isEmpty() || !closing.isEmpty()) {
            try {
                sendMail(user.getEmail(), fresh, closing);
                Instant mailedAt = Instant.now();
                alignLastQuery(profile.getId(), mailedAt);
                log.info("Günlük ilan e-postası {} için gönderildi. Yeni ilan: {}. Yaklaşan son başvuru: {}.",
                        user.getId(), fresh.size(), closing.size());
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

    private List<JobMatch> closingMatches(Long profileId, List<JobMatch> fresh) {
        LocalDate today = Deadlines.today();
        Set<Long> freshJobs = new HashSet<>();
        for (JobMatch match : fresh) {
            if (match.getJob() != null && match.getJob().getId() != null) {
                freshJobs.add(match.getJob().getId());
            }
        }
        List<JobMatch> closing = new ArrayList<>();
        for (JobMatch match : matches.findDeadlinesByProfileId(profileId, today, today.plusDays(DEADLINE_DAYS))) {
            JobPosting job = match.getJob();
            if (job == null || job.getId() == null || freshJobs.contains(job.getId())) {
                continue;
            }
            closing.add(match);
        }
        closing.sort(Comparator.comparing(match -> match.getJob().getDeadline(), Comparator.nullsLast(Comparator.naturalOrder())));
        return closing;
    }

    private void sendMail(String to, List<JobMatch> fresh, List<JobMatch> closing) {
        if (mailPassword == null || mailPassword.isBlank() || mailSender.getIfAvailable() == null) {
            throw new IllegalArgumentException("Günlük ilan e-postası şu an gönderilemiyor.");
        }
        int freshTotal = fresh.size();
        int closingTotal = closing.size();
        List<JobMatch> shownFresh = fresh.stream().limit(MAIL_LIMIT).toList();
        List<JobMatch> shownClosing = closing.stream().limit(DEADLINE_LIMIT).toList();
        try {
            String html = new String(new ClassPathResource("mail/digest.html").getInputStream().readAllBytes(), StandardCharsets.UTF_8)
                    .replace("{{preheader}}", escape(preheader(freshTotal, closingTotal)))
                    .replace("{{eyebrow}}", escape(eyebrow(freshTotal, closingTotal)))
                    .replace("{{headline}}", escape(headline(freshTotal, closingTotal)))
                    .replace("{{intro}}", escape(intro(freshTotal, closingTotal)))
                    .replace("{{listings}}", sectionHtml("Yeni ilanlar", shownFresh, freshTotal, false))
                    .replace("{{deadlines}}", sectionHtml("Yaklaşan son başvurular", shownClosing, closingTotal, true))
                    .replace("{{listUrl}}", escape(publicUrl + "/ilanlar"))
                    .replace("{{homeUrl}}", escape(publicUrl));
            String plain = plainBody(shownFresh, freshTotal, shownClosing, closingTotal);
            var message = mailSender.getObject().createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());
            helper.setFrom(new InternetAddress(mailFrom, "İşin İş", StandardCharsets.UTF_8.name()));
            helper.setTo(to);
            helper.setSubject(subject(freshTotal, closingTotal));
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
        body.put("enabled", user.isDigestEnabled());
        body.put("hour", hour);
        body.put("minute", minute);
        body.put("time", String.format("%02d:%02d", hour, minute));
        body.put("email", user.getEmail());
        body.put("lastDigestAt", user.getLastDigestAt() == null ? null : user.getLastDigestAt().toString());
        boolean locked = changedToday(user);
        body.put("canChange", !locked);
        body.put("changedToday", locked);
        body.put("publishedWindow", blank(user.getDigestPublishedWindow()));
        body.put("workplaceModes", modeList(user.getDigestWorkplaceModes()));
        body.put("sources", sourceList(user.getDigestSources()));
        return body;
    }

    private static List<String> sourceList(String stored) {
        String value = blank(stored);
        if (value.isEmpty()) {
            List<String> all = new ArrayList<>();
            for (Enums.JobSource source : Enums.JobSource.values()) {
                all.add(source.name());
            }
            return all;
        }
        return List.of(value.split(","));
    }

    private static String sourcesText(List<String> requested) {
        if (requested == null || requested.isEmpty()) {
            throw new IllegalArgumentException("En az bir kaynak seç.");
        }
        List<String> ordered = new ArrayList<>();
        for (Enums.JobSource source : Enums.JobSource.values()) {
            for (String raw : requested) {
                if (raw != null && source.name().equals(raw.trim())) {
                    ordered.add(source.name());
                    break;
                }
            }
        }
        if (ordered.isEmpty() || ordered.size() != requested.stream().filter(raw -> raw != null && !raw.isBlank()).count()) {
            throw new IllegalArgumentException("Kaynak seçimi geçersiz.");
        }
        if (ordered.size() == Enums.JobSource.values().length) {
            return "";
        }
        return String.join(",", ordered);
    }

    private static List<String> modeList(String stored) {
        String value = blank(stored);
        if (value.isEmpty()) {
            return List.of(WorkplaceModes.ONSITE, WorkplaceModes.REMOTE, WorkplaceModes.HYBRID);
        }
        return List.of(value.split(","));
    }

    private static String blank(String value) {
        return value == null ? "" : value.trim();
    }

    private static boolean changedToday(UserAccount user) {
        return onDay(user.getDigestSettingsChangedAt(), LocalDate.now(ZONE));
    }

    private static boolean digestedToday(UserAccount user, LocalDate today) {
        return onDay(user.getLastDigestAt(), today);
    }

    private static boolean onDay(Instant at, LocalDate day) {
        return at != null && at.atZone(ZONE).toLocalDate().equals(day);
    }

    private String sectionHtml(String heading, List<JobMatch> shown, int total, boolean deadlineSection) {
        if (shown.isEmpty()) {
            return "";
        }
        StringBuilder html = new StringBuilder();
        html.append("<p style=\"margin:22px 0 8px;font-size:13px;letter-spacing:.04em;text-transform:uppercase;color:#737373;\">")
                .append(escape(heading)).append("</p>");
        html.append("<table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" style=\"margin:0 0 8px;\">");
        for (JobMatch match : shown) {
            JobPosting job = match.getJob();
            html.append("<tr><td style=\"padding:14px 0;border-top:1px solid #ececec;font-family:Segoe UI,Arial,sans-serif;\">");
            html.append(titleHtml(job));
            html.append("<div style=\"margin-top:4px;font-size:14px;color:#555555;\">")
                    .append(escape(city(job))).append(" · ").append(escape(company(job))).append("</div>");
            String deadline = deadlineLabel(job);
            if (!deadline.isBlank()) {
                html.append("<div style=\"margin-top:6px;font-size:13px;font-weight:700;color:")
                        .append(deadlineSection ? "#8a4b00" : "#555555").append(";\">")
                        .append(escape(deadline)).append("</div>");
            }
            html.append("</td></tr>");
        }
        html.append("</table>");
        if (total > shown.size()) {
            html.append("<p style=\"margin:8px 0 0;font-size:14px;color:#555555;\">ve ")
                    .append(total - shown.size()).append(" ilan daha.</p>");
        }
        return html.toString();
    }

    private String titleHtml(JobPosting job) {
        String title = escape(title(job));
        String url = job == null ? "" : SafeUrls.httpsOnly(job.getUrl());
        if (url.isBlank()) {
            return "<div style=\"font-size:16px;font-weight:700;color:#141414;\">" + title + "</div>";
        }
        return "<a href=\"" + escape(url) + "\" style=\"font-size:16px;font-weight:700;color:#141400;text-decoration:none;\">"
                + title + "</a>";
    }

    private String plainBody(List<JobMatch> shownFresh, int freshTotal, List<JobMatch> shownClosing, int closingTotal) {
        StringBuilder body = new StringBuilder();
        body.append(intro(freshTotal, closingTotal)).append("\n\n");
        if (!shownFresh.isEmpty()) {
            body.append("Yeni ilanlar:\n");
            appendPlain(body, shownFresh, freshTotal);
            body.append('\n');
        }
        if (!shownClosing.isEmpty()) {
            body.append("Yaklaşan son başvurular:\n");
            appendPlain(body, shownClosing, closingTotal);
            body.append('\n');
        }
        body.append("Liste: ").append(publicUrl).append("/ilanlar\n");
        body.append("Mail saatini günde bir kez Hesap sayfasından değiştirebilirsin.\n");
        return body.toString();
    }

    private void appendPlain(StringBuilder body, List<JobMatch> shown, int total) {
        for (JobMatch match : shown) {
            JobPosting job = match.getJob();
            body.append("- ").append(title(job)).append('\n');
            body.append("  Şehir: ").append(city(job)).append('\n');
            body.append("  Firma: ").append(company(job)).append('\n');
            String deadline = deadlineLabel(job);
            if (!deadline.isBlank()) {
                body.append("  ").append(deadline).append('\n');
            }
            String url = job == null ? "" : SafeUrls.httpsOnly(job.getUrl());
            if (!url.isBlank()) {
                body.append("  ").append(url).append('\n');
            }
        }
        if (total > shown.size()) {
            body.append("ve ").append(total - shown.size()).append(" ilan daha.\n");
        }
    }

    private static String subject(int fresh, int closing) {
        if (fresh > 0 && closing > 0) {
            return "İşin İş: " + fresh + " yeni ilan ve " + closing + " yaklaşan son başvuru";
        }
        if (fresh > 0) {
            return "İşin İş: sana uyan " + fresh + " yeni ilan";
        }
        return "İşin İş: " + closing + " ilanın son başvurusu yaklaşıyor";
    }

    private static String preheader(int fresh, int closing) {
        if (fresh > 0 && closing > 0) {
            return "Profiline uyan yeni ilanlar ve son başvurusu yaklaşan ilanlar hazır.";
        }
        if (fresh > 0) {
            return "Son sorgundan bu yana profiline uyan yeni ilanlar var.";
        }
        return "Profiline uyan bazı ilanların son başvurusu yaklaşıyor.";
    }

    private static String eyebrow(int fresh, int closing) {
        if (fresh > 0 && closing > 0) {
            return "Günlük ilan maili";
        }
        if (fresh > 0) {
            return "Yeni ilanlar";
        }
        return "Son başvuru";
    }

    private static String headline(int fresh, int closing) {
        if (fresh > 0 && closing > 0) {
            return fresh + " yeni ilan, " + closing + " yaklaşan başvuru";
        }
        if (fresh > 0) {
            return "Sana uyan " + fresh + " yeni ilan";
        }
        return closing + " ilanın son başvurusu yaklaşıyor";
    }

    private static String intro(int fresh, int closing) {
        if (fresh > 0 && closing > 0) {
            return "Profiline göre kaynaklar tarandı. Aşağıda yeni eklenen ilanlar ve son başvurusu yaklaşanlar var.";
        }
        if (fresh > 0) {
            return "Profiline göre kaynaklar tarandı. Aşağıdaki ilanlar son sorgulamandan sonra eklendi.";
        }
        return "Profiline uyan ilanlardan bazılarının son başvuru tarihi yaklaşıyor. Kaçırmadan bakabilirsin.";
    }

    private static String deadlineLabel(JobPosting job) {
        if (job == null || job.getDeadline() == null) {
            return "";
        }
        LocalDate today = Deadlines.today();
        LocalDate deadline = job.getDeadline();
        if (deadline.equals(today)) {
            return "Son başvuru bugün";
        }
        if (deadline.equals(today.plusDays(1))) {
            return "Son başvuru yarın";
        }
        return "Son başvuru " + deadline.format(DAY);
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
