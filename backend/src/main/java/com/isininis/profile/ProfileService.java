package com.isininis.profile;

import com.isininis.auth.CurrentUser;
import com.isininis.domain.Enums;
import com.isininis.domain.Profile;
import com.isininis.domain.UserAccount;
import com.isininis.repo.ProfileRepository;
import com.isininis.text.TextKit;
import com.isininis.web.ProfileRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Service
public class ProfileService {
    private final ProfileRepository profiles;
    private final CurrentUser currentUser;
    private final GuestProfiles guests;

    public ProfileService(ProfileRepository profiles, CurrentUser currentUser, GuestProfiles guests) {
        this.profiles = profiles;
        this.currentUser = currentUser;
        this.guests = guests;
    }

    @Transactional(readOnly = true)
    public Profile current() {
        UserAccount user = currentUser.optional();
        if (user != null) {
            return profiles.findByUserId(user.getId()).orElseGet(Profile::new);
        }
        return guests.current().orElseGet(Profile::new);
    }

    @Transactional
    public Profile save(ProfileRequest request) {
        UserAccount user = currentUser.optional();
        Profile profile = user != null
                ? profiles.findByUserId(user.getId()).orElseGet(() -> createEmpty(user))
                : guests.requireOrCreate();
        profile.setFullName(clean(request.fullName(), 80));
        profile.setBirthDate(request.birthDate());
        profile.setGender(Enums.Gender.BELIRTILMEDI);
        profile.setCity(clean(request.city(), 40));
        profile.setPreferredCities(TextKit.cleanList(request.preferredCities(), 8));
        profile.setEducationLevel(request.educationLevel() == null ? Enums.EducationLevel.LISANS : request.educationLevel());
        profile.setDepartment(clean(request.department(), 120));
        profile.setUniversity(clean(request.university(), 120));
        profile.setGraduationYear(request.graduationYear());
        profile.setKpssP1(score(request.kpssP1(), "KPSS P1"));
        profile.setKpssP2(score(request.kpssP2(), "KPSS P2"));
        profile.setKpssP3(score(request.kpssP3(), "KPSS P3"));
        profile.setKpssOnlisans(score(request.kpssOnlisans(), "KPSS önlisans"));
        profile.setKpssOrtaogretim(score(request.kpssOrtaogretim(), "KPSS ortaöğretim"));
        profile.setExperienceYears(years(request.experienceYears()));
        profile.setExperienceSummary(clean(request.experienceSummary(), 1500));
        profile.setOccupations(TextKit.cleanList(request.occupations(), 8));
        profile.setOsymNitelikCodes(cleanNitelik(request.osymNitelikCodes()));
        profile.setYdsScore(score(request.ydsScore(), "YDS"));
        profile.setAlesScore(score(request.alesScore(), "ALES"));
        profile.setLicenses(cleanLicenses(request.licenses()));
        profile.setSkills(TextKit.cleanList(mergeSkills(request.skills(), request.programmingLanguages()), 30));
        profile.setProgrammingLanguages(List.of());
        profile.setKeywords(TextKit.cleanList(request.keywords(), 12));
        profile.setTarget(request.target() == null ? Enums.Target.HER_IKISI : request.target());
        profile.setDisabilityReport(Boolean.TRUE.equals(request.disabilityReport()));
        profile.setUpdatedAt(Instant.now());
        validate(profile);
        return profiles.save(profile);
    }

    @Transactional(readOnly = true)
    public Profile requireReady() {
        Profile profile = current();
        if (profile.getId() == null) {
            throw new IllegalArgumentException("Önce profilini kaydet.");
        }
        if (!profile.readyToQuery()) {
            throw new IllegalArgumentException("Eşleştirme için şehir, bölüm, meslek, yetenek veya anahtar kelime gerekli. KPSS isteğe bağlıdır.");
        }
        return profile;
    }

    private List<String> mergeSkills(List<String> skills, List<String> programmingLanguages) {
        java.util.ArrayList<String> merged = new java.util.ArrayList<>();
        if (skills != null) {
            merged.addAll(skills);
        }
        if (programmingLanguages != null) {
            merged.addAll(programmingLanguages);
        }
        return merged;
    }

    private Profile createEmpty(UserAccount user) {
        Profile profile = new Profile();
        profile.setUser(user);
        return profiles.save(profile);
    }

    private void validate(Profile profile) {
        LocalDate today = LocalDate.now(ZoneId.of("Europe/Istanbul"));
        if (profile.getBirthDate() != null && (profile.getBirthDate().isAfter(today) || profile.getBirthDate().getYear() < today.getYear() - 80)) {
            throw new IllegalArgumentException("Doğum tarihi bugünden önce ve makul bir yaş aralığında olmalı.");
        }
        Integer year = profile.getGraduationYear();
        if (year != null && (year < 1970 || year > today.getYear() + 6)) {
            throw new IllegalArgumentException("Mezuniyet yılı geçersiz.");
        }
    }

    private Double score(Double value, String label) {
        if (value == null) {
            return null;
        }
        if (value < 0 || value > 100) {
            throw new IllegalArgumentException(label + " 0 ile 100 arasında olmalı.");
        }
        return Math.round(value * 100_000d) / 100_000d;
    }

    private Integer years(Integer value) {
        if (value != null && (value < 0 || value > 50)) {
            throw new IllegalArgumentException("Deneyim yılı 0 ile 50 arasında olmalı.");
        }
        return value;
    }

    private String clean(String value, int max) {
        if (value == null) {
            return "";
        }
        return TextKit.clip(value, max);
    }

    private boolean notBlank(String value) {
        return value != null && !value.isBlank();
    }

    private static final java.util.Set<String> ALLOWED_LICENSES = java.util.Set.of(
            "A", "B", "BE", "C", "CE", "D", "D1", "DE", "G"
    );

    private List<String> cleanNitelik(List<String> values) {
        java.util.LinkedHashSet<String> out = new java.util.LinkedHashSet<>();
        if (values == null) {
            return new java.util.ArrayList<>();
        }
        for (String value : values) {
            if (value == null) {
                continue;
            }
            String code = value.trim().replaceAll("[^0-9]", "");
            if (code.length() >= 3 && code.length() <= 6) {
                out.add(code);
            }
            if (out.size() >= 20) {
                break;
            }
        }
        return new java.util.ArrayList<>(out);
    }

    private List<String> cleanLicenses(List<String> values) {
        if (values == null) {
            return null;
        }
        // TextKit.cleanList tek harfleri (B, A…) atıyor; ehliyet sınıfları ayrı işlenir.
        java.util.LinkedHashSet<String> out = new java.util.LinkedHashSet<>();
        for (String value : values) {
            if (value == null) {
                continue;
            }
            String code = value.toUpperCase(java.util.Locale.ROOT).replaceAll("[^A-Z0-9]", "").trim();
            if (ALLOWED_LICENSES.contains(code)) {
                out.add(code);
            }
            if (out.size() >= 12) {
                break;
            }
        }
        return new java.util.ArrayList<>(out);
    }
}
