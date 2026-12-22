package com.isininis.match;

import com.isininis.domain.Enums;
import com.isininis.domain.Profile;
import com.isininis.source.FetchedJob;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CriteriaMatcherTest {
    private final CriteriaMatcher matcher = new CriteriaMatcher();

    @Test
    void listsJavaRoleAndExplainsTheLanguage() {
        Decision decision = matcher.evaluate(profile(), job(
                "Java geliştirici",
                "Ankara ofisinde Java ve Spring Boot ile çalışacak ekip arkadaşı arıyoruz. En az 2 yıl deneyim."));
        assertTrue(decision.listed());
        assertTrue(decision.reasons().stream().anyMatch(reason -> reason.code().equals("YETENEK") && reason.detail().contains("Java")));
        assertTrue(decision.reasons().stream().anyMatch(reason -> reason.code().equals("YETENEK") && reason.detail().contains("Spring Boot")));
    }

    @Test
    void dropsListingWhenKpssIsBelowTheBar() {
        Profile profile = profile();
        profile.setKpssP3(60.0);
        Decision decision = matcher.evaluate(profile, job(
                "Uzman yardımcısı",
                "KPSS P3 puanı 70 ve üzeri olan bilgisayar mühendisliği mezunları başvurabilir."));
        assertFalse(decision.listed());
    }

    @Test
    void keepsDecimalKpssWhenItClearsTheBar() {
        Profile profile = profile();
        profile.setKpssP3(70.5);
        Decision decision = matcher.evaluate(profile, job(
                "Bilişim personeli",
                "KPSS P3 70 puan şartı vardır. Bilgisayar mühendisliği mezunları değerlendirilecektir."));
        assertTrue(decision.listed());
    }

    @Test
    void keepsListingWhenKpssClearsTheBar() {
        Decision decision = matcher.evaluate(profile(), job(
                "Bilişim personeli",
                "KPSS P3 70 puan şartı vardır. Bilgisayar mühendisliği mezunları değerlendirilecektir."));
        assertTrue(decision.listed());
        assertTrue(decision.reasons().stream().anyMatch(reason -> reason.code().equals("KPSS") && reason.detail().contains("78")));
    }

    @Test
    void dropsCandidateOutsideAgeRange() {
        Profile profile = profile();
        profile.setBirthDate(LocalDate.now().minusYears(45));
        Decision decision = matcher.evaluate(profile, job(
                "Yazılım uzmanı",
                "Java bilen, 18-35 yaş aralığındaki adaylar başvurabilir."));
        assertFalse(decision.listed());
    }

    @Test
    void doesNotMatchAnotherEngineeringBranchFromTheWordEngineer() {
        Profile profile = profile();
        profile.setProgrammingLanguages(List.of());
        profile.setSkills(List.of());
        profile.setKeywords(List.of());
        Decision decision = matcher.evaluate(profile, job("Gıda Mühendisi", "Üretim hattında görev alacak mühendis aranıyor."));
        assertFalse(decision.listed());
    }

    @Test
    void doesNotListAnotherProfessionJustBecauseKpssClears() {
        Profile profile = profile();
        profile.setDepartment("Elektrik Elektronik Mühendisliği");
        profile.setProgrammingLanguages(List.of());
        profile.setSkills(List.of());
        profile.setKeywords(List.of());
        Decision decision = matcher.evaluate(profile, job(
                "Karayolları - İnşaat Mühendisi",
                "İnşaat Mühendisliği lisans programından mezun olmak. KPSS P3 puanı en az 70 olmalıdır."));
        assertFalse(decision.listed());
    }

    @Test
    void listsElectricalEngineerRoleInsideAGeneralAnnouncement() {
        Profile profile = profile();
        profile.setDepartment("Elektrik Elektronik Mühendisliği");
        profile.setProgrammingLanguages(List.of());
        profile.setSkills(List.of());
        profile.setKeywords(List.of());
        Decision decision = matcher.evaluate(profile, job(
                "Karayolları - Elektrik-Elektronik Mühendisi",
                "Elektrik ve Elektronik Mühendisliği lisans programından mezun olmak. KPSS P3 en az 70 puan."));
        assertTrue(decision.listed());
        assertTrue(decision.reasons().stream().anyMatch(reason -> reason.code().equals("KPSS")));
        assertTrue(decision.verdict().equals("UYGUN"));
    }

    @Test
    void marksLicenseRequirementAsNeedsReview() {
        Profile profile = profile();
        profile.setDepartment("Elektrik Elektronik Mühendisliği");
        profile.setProgrammingLanguages(List.of());
        profile.setSkills(List.of());
        profile.setKeywords(List.of());
        Decision decision = matcher.evaluate(profile, job(
                "Karayolları - İnşaat Teknikeri",
                "Elektrik Elektronik Mühendisliği. KPSS P3 en az 70. B sınıfı sürücü belgesine sahip olmak."));
        assertTrue(decision.listed());
        assertTrue(decision.needsReview());
        assertTrue(decision.verdict().equals("KONTROL"));
    }

    @Test
    void matchesOccupationEvenWhenDepartmentDiffers() {
        Profile profile = profile();
        profile.setDepartment("Elektrik Elektronik Mühendisliği");
        profile.setOccupations(List.of("Yazılım Geliştirici", "Elektrik Elektronik Mühendisi"));
        profile.setProgrammingLanguages(List.of());
        profile.setSkills(List.of());
        profile.setKeywords(List.of());
        Decision decision = matcher.evaluate(profile, job(
                "Yazılım Geliştirici",
                "İstanbul'da full stack yazılım geliştirici aranıyor."));
        assertTrue(decision.listed());
        assertTrue(decision.reasons().stream().anyMatch(reason -> reason.code().equals("MESLEK")));
    }

    @Test
    void matchesTurkishSoftwareTitleFromAnEnglishKeyword() {
        Profile profile = profile();
        profile.setProgrammingLanguages(List.of());
        profile.setSkills(List.of());
        profile.setDepartment("");
        profile.setKeywords(List.of("Software"));
        Decision decision = matcher.evaluate(profile, job("Yazılım Uzmanı", "Ankara ofisinde ekip arkadaşı arıyoruz."));
        assertTrue(decision.listed());
    }

    @Test
    void doesNotTreatJavascriptAsJava() {
        Profile profile = profile();
        profile.setProgrammingLanguages(List.of());
        profile.setSkills(List.of("Java"));
        profile.setDepartment("");
        profile.setKeywords(List.of());
        Decision decision = matcher.evaluate(profile, job("Frontend", "Javascript ve React bilgisi aranmaktadır."));
        assertFalse(decision.listed());
    }

    @Test
    void doesNotMatchComputerEngineerFromTheWordComputerInAnUnrelatedSentence() {
        Profile profile = profile();
        profile.setOccupations(List.of("Bilgisayar Mühendisi"));
        profile.setProgrammingLanguages(List.of());
        profile.setSkills(List.of());
        profile.setKeywords(List.of());
        Decision decision = matcher.evaluate(profile, job(
                "4 ZABITA MEMURU ALACAK",
                "KPSS sonuç belgesinin ÖSYM web sitesinden alınan doğrulama kodlu bilgisayar çıktısı. Lise mezunu olmak."));
        assertFalse(decision.reasons().stream().anyMatch(reason -> reason.code().equals("BOLUM") || reason.code().equals("MESLEK")));
    }

    @Test
    void stillMatchesComputerOperatorTitles() {
        Profile profile = profile();
        profile.setProgrammingLanguages(List.of());
        profile.setSkills(List.of());
        profile.setKeywords(List.of());
        Decision decision = matcher.evaluate(profile, job(
                "Bilgisayar İşletmeni",
                "KPSS P3 en az 70 puan. Ankara."));
        assertTrue(decision.listed());
        assertTrue(decision.reasons().stream().anyMatch(reason -> reason.code().equals("BOLUM")));
    }

    @Test
    void dropsListingOutsidePreferredCities() {
        Profile profile = profile();
        profile.setPreferredCities(List.of("İstanbul", "Bursa"));
        Decision decision = matcher.evaluate(profile, job(
                "Java geliştirici",
                "Ankara ofisinde Java ve Spring Boot ile çalışacak ekip arkadaşı arıyoruz.",
                "Ankara"));
        assertFalse(decision.listed());
    }

    @Test
    void keepsListingInAPreferredCity() {
        Profile profile = profile();
        profile.setPreferredCities(List.of("İstanbul", "Bursa"));
        Decision decision = matcher.evaluate(profile, job(
                "Java geliştirici",
                "İstanbul ofisinde Java ve Spring Boot ile çalışacak ekip arkadaşı arıyoruz.",
                "İstanbul(Asya)"));
        assertTrue(decision.listed());
    }

    @Test
    void listsWhenExperienceSummaryTermAppearsInThePosting() {
        Profile profile = profile();
        profile.setSkills(List.of());
        profile.setProgrammingLanguages(List.of());
        profile.setKeywords(List.of());
        profile.setDepartment("");
        profile.setExperienceSummary("Sisoft üzerinde Full Stack Java Developer olarak çalıştım.");
        Decision decision = matcher.evaluate(profile, job(
                "Uygulama uzmanı",
                "Ankara ofisinde Sisoft hastane bilgi sistemi deneyimi olan ekip arkadaşı arıyoruz."));
        assertTrue(decision.listed());
        assertTrue(decision.reasons().stream().anyMatch(reason ->
                reason.code().equals("DENEYIM") && reason.detail().contains("Sisoft")));
    }

    @Test
    void keepsListingWhenAnnouncementMentionsGenderAndFlagsReview() {
        Decision decision = matcher.evaluate(profile(), job(
                "Java geliştirici",
                "Kadın adaylar başvurabilir. Ankara ofisinde Java ve Spring Boot ile çalışacak ekip arkadaşı arıyoruz."));
        assertTrue(decision.listed());
        assertTrue(decision.needsReview());
        assertTrue(decision.reasons().stream().anyMatch(reason ->
                reason.code().equals("KONTROL") && reason.detail().contains("cinsiyet")));
    }

    private Profile profile() {
        Profile profile = new Profile();
        profile.setFullName("Ada");
        profile.setBirthDate(LocalDate.now().minusYears(27));
        profile.setGender(Enums.Gender.ERKEK);
        profile.setCity("Ankara");
        profile.setPreferredCities(List.of("Ankara"));
        profile.setEducationLevel(Enums.EducationLevel.LISANS);
        profile.setDepartment("Bilgisayar Mühendisliği");
        profile.setKpssP3(78.0);
        profile.setExperienceYears(3);
        profile.setSkills(List.of("Spring Boot"));
        profile.setProgrammingLanguages(List.of("Java"));
        profile.setKeywords(List.of("backend"));
        profile.setTarget(Enums.Target.HER_IKISI);
        return profile;
    }

    private FetchedJob job(String title, String summary) {
        return job(title, summary, "Ankara");
    }

    private FetchedJob job(String title, String summary, String city) {
        return new FetchedJob(Enums.JobSource.KARIYER_NET, "1", title, "Örnek", city,
                "https://example.test", null, null, summary, Enums.Sector.OZEL, false);
    }
}
