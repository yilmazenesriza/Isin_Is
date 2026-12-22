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
    void dropsVergiMufettisWhenKpssTypeNumberWasMistakenForTheBar() {
        Profile profile = liveProfile();
        profile.setKpssP1(74.0);
        profile.setKpssP2(74.0);
        profile.setKpssP3(74.0);
        Decision decision = matcher.evaluate(profile, job(
                "HAZİNE VE MALİYE BAKANLIĞI - VERGİ DENETİM KURULU BAŞKANLIĞI VERGİ MÜFETTİŞ YARDIMCILIĞI GİRİŞ SINAV DUYURUSU",
                "HAZİNE VE MALİYE BAKANLIĞI",
                vergiMufettisSummary(),
                "Ankara"));
        assertFalse(decision.listed());
    }

    @Test
    void keepsVergiMufettisWhenKpssClearsEighty() {
        Profile profile = liveProfile();
        profile.setKpssP1(80.0);
        profile.setKpssP2(80.0);
        profile.setKpssP3(80.0);
        Decision decision = matcher.evaluate(profile, job(
                "HAZİNE VE MALİYE BAKANLIĞI - VERGİ DENETİM KURULU BAŞKANLIĞI VERGİ MÜFETTİŞ YARDIMCILIĞI GİRİŞ SINAV DUYURUSU",
                "HAZİNE VE MALİYE BAKANLIĞI",
                vergiMufettisSummary(),
                "Ankara"));
        assertTrue(decision.listed());
        assertTrue(decision.reasons().stream().anyMatch(reason ->
                reason.code().equals("KPSS") && reason.detail().contains("80") && !reason.detail().contains("48")));
    }

    @Test
    void readsKpssBarWrittenBeforeTheWordKpss() {
        Profile profile = profile();
        profile.setKpssP3(74.0);
        Decision decision = matcher.evaluate(profile, job(
                "Uzman personel",
                "Bilgisayar mühendisliği mezunu olmak ve 80 puandan az olmamak üzere KPSS puanına sahip olmak."));
        assertFalse(decision.listed());
    }

    @Test
    void keepsAMultiRoleListingWhenTheLowerKpssBarIsCleared() {
        Profile profile = liveProfile();
        profile.setKpssP3(74.0);
        Decision decision = matcher.evaluate(profile, job(
                "ANKARA KALKINMA AJANSI - Personel Alımı",
                "ANKARA KALKINMA AJANSI",
                "Uzman personel için 80 puandan az olmamak üzere KPSS puanına sahip olmak. "
                        + "YDS İngilizce dilinden en az 70 puan. "
                        + "Destek Personeli için 70 puandan az olmamak üzere KPSS puanına sahip olmak. "
                        + "Güncel frontend teknolojilerine hâkim olmak.",
                "Ankara"));
        assertTrue(decision.listed());
        assertTrue(decision.reasons().stream().anyMatch(reason ->
                reason.code().equals("KPSS") && reason.detail().contains("70")));
    }

    @Test
    void doesNotTreatTheStatuteArticleNumberAsAKpssBar() {
        Profile profile = profile();
        profile.setKpssP3(50.0);
        Decision decision = matcher.evaluate(profile, job(
                "Bilgisayar mühendisi",
                "657 sayılı Kanunun 48 inci maddesindeki şartlar. KPSS P3 en az 70 puan. Bilgisayar mühendisliği."));
        assertFalse(decision.listed());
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
    void doesNotListAccountingRoleJustBecauseTheCompanyNameContainsSoftware() {
        Decision decision = matcher.evaluate(liveProfile(), job(
                "Muhasebe Uzmanı",
                "SEPETTAKİP YAZILIM TEKNOLOJİLERİ ANONİM ŞİRKETİ",
                "Tam Zamanlı OnSite Yazılım Bilişim Teknoloji Hizmetleri",
                "İstanbul(Asya)"));
        assertFalse(decision.listed());
    }

    @Test
    void doesNotListSalesDevelopmentRoleFromTheWordGelistirme() {
        Decision decision = matcher.evaluate(liveProfile(), job(
                "B2B Pazarlama ve Satış Geliştirme Sorumlusu",
                "MobiKob",
                "Ankara ofisinde satış geliştirme sorumlusu arıyoruz.",
                "Ankara"));
        assertFalse(decision.listed());
    }

    @Test
    void doesNotListCopierTechnicianFromSectorTags() {
        Decision decision = matcher.evaluate(liveProfile(), job(
                "Fotokopi Teknisyeni",
                "Beta Ofis Ekipmanları A.Ş.",
                "Tam Zamanlı OnSite Bilişim Makine ve Ekipmanları",
                "Ankara"));
        assertFalse(decision.listed());
    }

    @Test
    void doesNotListCollectionRoleJustBecauseTheCompanyNameContainsSoftware() {
        Decision decision = matcher.evaluate(liveProfile(), job(
                "Tahsilat Takip Uzmanı",
                "Gelişim Yazılım",
                "Tam Zamanlı Hybrid Bilişim Yazılım",
                "İstanbul(Avr.)"));
        assertFalse(decision.listed());
    }

    @Test
    void doesNotListHealthSalesOrNursingJobsFromTheWordSaglik() {
        Profile profile = liveProfile();
        assertFalse(matcher.evaluate(profile, job(
                "Bölge Satış Sorumlusu - Türkiye",
                "İnterhas Hayvan Sağlığı",
                "Tam Zamanlı OnSite Sağlık Veterinerler İlaç Sanayi",
                "İstanbul")).listed());
        assertFalse(matcher.evaluate(profile, job(
                "Muhasebe Uzmanı",
                "INFINITY CLINIC SAĞLIK HİZMETLERİ TİCARET ANONİM ŞİRKETİ",
                "Tam Zamanlı",
                "İstanbul(Avr.)")).listed());
        assertFalse(matcher.evaluate(profile, job(
                "Dış Destek Sağlık Çalışanı (Hemşire-Att-Paramedik)",
                "MERTEFE TURİZM GIDA DIŞ TİCARET LİMİTED ŞİRKETİ",
                "Hemşire ATT paramedik aranıyor.",
                "İstanbul")).listed());
        assertFalse(matcher.evaluate(profile, job(
                "Lojistik Elemanı",
                "Mozaik Medikal Sağlık Gereçleri ve Gıda Dağ. Paz.",
                "Ankara depo.",
                "Ankara")).listed());
    }

    @Test
    void doesNotListAccountingInspectorFromElektronikOrtamda() {
        Profile profile = liveProfile();
        profile.setKpssP3(74.0);
        Decision decision = matcher.evaluate(profile, job(
                "10 STAJYER MUHASEBAT KONTROLÖRÜ ALACAK",
                "HAZİNE VE MALİYE BAKANLIĞI",
                "Başvurular Kariyer Kapısı üzerinden elektronik ortamda yapılacaktır. KPSS P3 en az 70. Lisans mezunu olmak.",
                "Ankara"));
        assertFalse(decision.listed());
    }

    @Test
    void listsHbysAndHealthSoftwareRoles() {
        Profile profile = liveProfile();
        Decision hbys = matcher.evaluate(profile, job(
                "Yazılım Destek Uzmanı / Hbys - Avrupa Yakası",
                "Gizli Firma",
                "İstanbul hastanelerinde HBYS destek uzmanı arıyoruz.",
                "İstanbul"));
        assertTrue(hbys.listed());
        assertTrue(hbys.reasons().stream().anyMatch(reason ->
                reason.code().equals("KELIME") && reason.detail().toLowerCase().contains("hbys")));
        Decision hospitalIt = matcher.evaluate(profile, job(
                "Hastane Bilgi Yönetim Sistemi Uzmanı",
                "Sisoft Sağlık Bilgi Sistemleri",
                "Ankara hastane bilgi sistemi kurulumu.",
                "Ankara"));
        assertTrue(hospitalIt.listed());
    }

    @Test
    void listsBilgiIslemRoles() {
        Decision decision = matcher.evaluate(liveProfile(), job(
                "Kıdemli Bilgi İşlem Uzmanı",
                "Nova Fashion Group",
                "İstanbul ofisinde bilgi işlem uzmanı arıyoruz.",
                "İstanbul"));
        assertTrue(decision.listed());
        assertTrue(decision.reasons().stream().anyMatch(reason ->
                reason.code().equals("BOLUM") || reason.code().equals("MESLEK")));
    }

    @Test
    void dropsDisabilityOnlyJavaRoleWhenProfileHasNoDisabilityReport() {
        Decision decision = matcher.evaluate(liveProfile(), job(
                "Java Developer",
                "Omuz Omuza Engelsiz İnsan Kaynakları",
                "Tam Zamanlı Remote Bilişim. Engelli Java Developer arıyoruz. Engellilik derecesi min.%40 ve İŞKUR'a kayıtlı raporu olan.",
                "İstanbul"));
        assertFalse(decision.listed());
    }

    @Test
    void listsDisabilityOnlyJavaRoleWhenProfileHasDisabilityReport() {
        Profile profile = liveProfile();
        profile.setDisabilityReport(true);
        Decision decision = matcher.evaluate(profile, job(
                "Java Developer",
                "Omuz Omuza Engelsiz İnsan Kaynakları",
                "Tam Zamanlı Remote Bilişim. Engelli Java Developer arıyoruz. Engellilik derecesi min.%40 ve İŞKUR'a kayıtlı raporu olan.",
                "İstanbul"));
        assertTrue(decision.listed());
        assertTrue(decision.reasons().stream().anyMatch(reason -> reason.code().equals("ENGELLI")));
    }

    @Test
    void stillListsOrdinaryJavaRoleWhenDisabilityReportIsUnchecked() {
        Decision decision = matcher.evaluate(liveProfile(), job(
                "Java Developer",
                "Ankara ofisinde Java ve Spring Boot ile çalışacak ekip arkadaşı arıyoruz."));
        assertTrue(decision.listed());
        assertFalse(decision.reasons().stream().anyMatch(reason -> reason.code().equals("ENGELLI")));
    }

    @Test
    void listsSoftwareDeveloperTitle() {
        Decision decision = matcher.evaluate(liveProfile(), job(
                "Yazılım Geliştirme Uzmanı",
                "Mavili Elektronik",
                "İstanbul ofisinde ekip arkadaşı arıyoruz.",
                "İstanbul"));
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
        return job(title, "Örnek", summary, city);
    }

    private FetchedJob job(String title, String organization, String summary, String city) {
        return new FetchedJob(Enums.JobSource.KARIYER_NET, "1", title, organization, city,
                "https://example.test", null, null, summary, Enums.Sector.OZEL, false);
    }

    private String vergiMufettisSummary() {
        return "KPSS Puan Yılı, Türleri ve Taban Puanı: ÖSYM tarafından 2025 ve 2026 yıllarında yapılan "
                + "Kamu Personel Seçme Sınavı'nın; hukuk, siyasal bilgiler, iktisat, işletme, iktisadi ve idari "
                + "bilimler fakülteleri mezunları için KPSSP17, KPSSP18, KPSSP22, KPSSP23, KPSSP27, KPSSP28, "
                + "KPSSP47 ve KPSSP48 puan türlerinin herhangi birinden 80 ve üzeri puan almış olmak kaydıyla. "
                + "endüstri mühendisliği, elektrik-elektronik mühendisliği, elektrik mühendisliği, inşaat mühendisliği, "
                + "makine mühendisliği, bilgisayar mühendisliği, yazılım mühendisliği, bilişim sistemleri mühendisliği "
                + "bölümü mezunları için KPSSP1, KPSSP2 ve KPSSP3 puan türlerinin herhangi birinden 80 ve üzeri puan "
                + "almış olmak kaydıyla. 657 sayılı Devlet Memurları Kanunu'nun 48'inci maddesinde yazılı nitelikleri haiz olmak.";
    }

    private Profile liveProfile() {
        Profile profile = profile();
        profile.setCity("İstanbul");
        profile.setPreferredCities(List.of("İstanbul", "Ankara"));
        profile.setOccupations(List.of("Yazılım Geliştirme Uzmanı", "Elektrik-Elektronik Mühendisi", "Bilgisayar Mühendisi"));
        profile.setSkills(List.of("Java", "JavaScript", "Oracle", "PostgreSQL", "HTML", "CSS", "JUnit5", "Docker", "Linux", "Jenkins", "Spring Boot", "Spring", "React"));
        profile.setKeywords(List.of("Backend", "Frontend", "Full Stack", "Fullstack", "Developer", "Yazılım", "Geliştirme", "Software", "HBYS"));
        profile.setExperienceSummary("Sisoft Sağlık Bilgi Sistemleri firmasın 3 yıl Full Stack Java Developer olarak görev yaptım.");
        profile.setExperienceYears(3);
        return profile;
    }
}
