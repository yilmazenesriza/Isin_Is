package com.isininis.source;

import com.isininis.domain.Profile;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SearchTermsTest {
    @Test
    void linkedInPrefersKeywordsAndSkillsOverOccupationTitles() {
        Profile profile = filledProfile();

        List<String> terms = SearchTerms.linkedIn(profile, 8);

        assertEquals(List.of("Backend", "Frontend", "Full Stack", "Fullstack", "Java", "JavaScript", "Oracle", "PostgreSQL"), terms);
        assertTrue(SearchTerms.from(profile, 3).contains("Yazılım Geliştirme Uzmanı"));
    }

    @Test
    void kariyerSearchKeepsSkillsKeywordsAndExperienceSummary() {
        Profile profile = filledProfile();
        profile.setExperienceSummary("Sisoft Sağlık Bilgi Sistemleri firmasında 3 yıl Full Stack Java Developer olarak görev yaptım.");

        List<String> terms = SearchTerms.from(profile, 24);

        assertTrue(terms.contains("Yazılım Geliştirme Uzmanı"));
        assertTrue(terms.contains("PostgreSQL"));
        assertTrue(terms.contains("Docker"));
        assertTrue(terms.contains("Backend"));
        assertTrue(terms.contains("HBYS"));
        assertTrue(terms.contains("Sisoft"));
        assertTrue(terms.contains("Java"));
        assertTrue(SearchTerms.experience(profile).contains("Full Stack"));
        assertTrue(SearchTerms.experience(profile).contains("Java"));
        assertTrue(SearchTerms.experience(profile).contains("Sisoft"));
        assertTrue(SearchTerms.experience(profile).stream().noneMatch(term -> term.endsWith(".")));
        assertTrue(SearchTerms.experience(profile).stream().noneMatch(term -> term.equalsIgnoreCase("Sağlık")));
        assertTrue(SearchTerms.experience(profile).stream().noneMatch(term -> term.equalsIgnoreCase("Bilgi")));
    }

    private Profile filledProfile() {
        Profile profile = new Profile();
        profile.setOccupations(List.of("Yazılım Geliştirme Uzmanı", "Elektrik-Elektronik Mühendisi", "Bilgisayar Mühendisi"));
        profile.setSkills(List.of("Java", "JavaScript", "Oracle", "PostgreSQL", "HTML", "CSS", "JUnit5", "Docker", "Linux", "Jenkins", "Spring Boot", "Spring", "React"));
        profile.setKeywords(List.of("Backend", "Frontend", "Full Stack", "Fullstack", "Developer", "Yazılım", "Geliştirme", "Software", "HBYS"));
        profile.setDepartment("Bilgisayar Mühendisliği");
        return profile;
    }
}
