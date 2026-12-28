package com.isininis.profile;

import com.isininis.domain.Enums;
import com.isininis.domain.Profile;
import com.isininis.domain.QueryRun;
import com.isininis.domain.UserAccount;
import com.isininis.repo.JobMatchRepository;
import com.isininis.repo.ProfileRepository;
import com.isininis.repo.QueryRunRepository;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class GuestProfiles {
    public static final String COOKIE = "ISINIS_GUEST";
    private static final Duration COOKIE_AGE = Duration.ofDays(30);
    private static final Duration KEEP_FOR = Duration.ofDays(30);

    private final ProfileRepository profiles;
    private final QueryRunRepository runs;
    private final JobMatchRepository matches;
    private final JdbcTemplate jdbc;
    private final boolean cookieSecure;

    public GuestProfiles(ProfileRepository profiles, QueryRunRepository runs, JobMatchRepository matches,
                         JdbcTemplate jdbc,
                         @Value("${server.servlet.session.cookie.secure:false}") boolean cookieSecure) {
        this.profiles = profiles;
        this.runs = runs;
        this.matches = matches;
        this.jdbc = jdbc;
        this.cookieSecure = cookieSecure;
    }

    @Transactional(readOnly = true)
    public Optional<Profile> current() {
        String token = readToken(currentRequest());
        if (token == null) {
            return Optional.empty();
        }
        return profiles.findByGuestToken(token);
    }

    @Transactional
    public Profile requireOrCreate() {
        HttpServletRequest request = currentRequest();
        HttpServletResponse response = currentResponse();
        String token = readToken(request);
        if (token != null) {
            Optional<Profile> existing = profiles.findByGuestToken(token);
            if (existing.isPresent()) {
                return existing.get();
            }
        }
        Profile profile = new Profile();
        profile.setGuestToken(UUID.randomUUID().toString().replace("-", ""));
        profile.setUpdatedAt(Instant.now());
        profile = profiles.save(profile);
        writeCookie(response, profile.getGuestToken());
        return profile;
    }

    public boolean queryUsed(Long profileId) {
        if (profileId == null) {
            return false;
        }
        QueryRun latest = runs.findTopByProfileIdOrderByIdDesc(profileId).orElse(null);
        return latest != null && latest.getStatus() != Enums.QueryStatus.FAILED;
    }

    public void assertCanQuery(Profile profile) {
        if (profile != null && queryUsed(profile.getId())) {
            throw new IllegalArgumentException(
                    "Bir kerelik sorgulama hakkını kullandın. Sonuçları görmeye devam edebilirsin. Yeniden taramak için üye ol.");
        }
    }

    @Transactional
    public void claim(UserAccount user, HttpServletRequest request, HttpServletResponse response) {
        if (user == null || user.getId() == null) {
            return;
        }
        String token = readToken(request);
        if (token == null) {
            return;
        }
        Profile guest = profiles.findByGuestToken(token).orElse(null);
        if (guest == null || guest.getId() == null) {
            clearCookie(response);
            return;
        }
        Profile member = profiles.findByUserId(user.getId()).orElseGet(() -> {
            Profile created = new Profile();
            created.setUser(user);
            return profiles.save(created);
        });
        if (!member.readyToQuery() && guest.readyToQuery()) {
            copy(guest, member);
            profiles.save(member);
            jdbc.update("update job_matches set profile_id = ? where profile_id = ?", member.getId(), guest.getId());
            jdbc.update("update query_runs set profile_id = ? where profile_id = ?", member.getId(), guest.getId());
        } else {
            matches.deleteAll(matches.findByProfileId(guest.getId()));
            matches.flush();
            runs.deleteByProfileId(guest.getId());
        }
        profiles.delete(guest);
        clearCookie(response);
    }

    @Scheduled(cron = "0 20 3 * * *", zone = "Europe/Istanbul")
    @Transactional
    public void purgeExpired() {
        Instant cutoff = Instant.now().minus(KEEP_FOR);
        List<Profile> expired = profiles.findByUserIsNullAndUpdatedAtBefore(cutoff);
        for (Profile guest : expired) {
            if (guest.getId() == null) {
                continue;
            }
            matches.deleteAll(matches.findByProfileId(guest.getId()));
            matches.flush();
            runs.deleteByProfileId(guest.getId());
            profiles.delete(guest);
        }
    }

    private void copy(Profile from, Profile to) {
        to.setFullName(from.getFullName());
        to.setBirthDate(from.getBirthDate());
        to.setGender(from.getGender());
        to.setCity(from.getCity());
        to.setPreferredCities(from.getPreferredCities());
        to.setEducationLevel(from.getEducationLevel());
        to.setDepartment(from.getDepartment());
        to.setUniversity(from.getUniversity());
        to.setGraduationYear(from.getGraduationYear());
        to.setKpssP1(from.getKpssP1());
        to.setKpssP2(from.getKpssP2());
        to.setKpssP3(from.getKpssP3());
        to.setKpssOnlisans(from.getKpssOnlisans());
        to.setKpssOrtaogretim(from.getKpssOrtaogretim());
        to.setExperienceYears(from.getExperienceYears());
        to.setExperienceSummary(from.getExperienceSummary());
        to.setOccupations(from.getOccupations());
        to.setYdsScore(from.getYdsScore());
        to.setAlesScore(from.getAlesScore());
        to.setLicenses(from.getLicenses());
        to.setSkills(from.getSkills());
        to.setProgrammingLanguages(from.getProgrammingLanguages());
        to.setKeywords(from.getKeywords());
        to.setTarget(from.getTarget());
        to.setDisabilityReport(from.getDisabilityReport());
        to.setUpdatedAt(Instant.now());
    }

    private void writeCookie(HttpServletResponse response, String token) {
        if (response == null || token == null) {
            return;
        }
        response.addHeader(HttpHeaders.SET_COOKIE, ResponseCookie.from(COOKIE, token)
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Lax")
                .path("/")
                .maxAge(COOKIE_AGE)
                .build()
                .toString());
    }

    private void clearCookie(HttpServletResponse response) {
        if (response == null) {
            return;
        }
        response.addHeader(HttpHeaders.SET_COOKIE, ResponseCookie.from(COOKIE, "")
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Lax")
                .path("/")
                .maxAge(Duration.ZERO)
                .build()
                .toString());
    }

    private static String readToken(HttpServletRequest request) {
        if (request == null || request.getCookies() == null) {
            return null;
        }
        for (Cookie cookie : request.getCookies()) {
            if (COOKIE.equals(cookie.getName()) && cookie.getValue() != null && !cookie.getValue().isBlank()) {
                String token = cookie.getValue().trim();
                return token.length() <= 64 ? token : null;
            }
        }
        return null;
    }

    private static HttpServletRequest currentRequest() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attrs == null ? null : attrs.getRequest();
    }

    private static HttpServletResponse currentResponse() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attrs == null ? null : attrs.getResponse();
    }
}
