package com.isininis.source;

import com.isininis.domain.Profile;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SearchTermsTest {
    @Test
    void linkedInPrefersSkillsAndKeywordsOverOccupationTitles() {
        Profile profile = new Profile();
        profile.setOccupations(List.of("Yazılım Geliştirme Uzmanı", "Elektrik-Elektronik Mühendisi", "Bilgisayar Mühendisi"));
        profile.setSkills(List.of("Java", "Spring Boot", "HTML"));
        profile.setKeywords(List.of("Full Stack", "Backend"));
        profile.setDepartment("Bilgisayar Mühendisliği");

        List<String> terms = SearchTerms.linkedIn(profile, 3);

        assertEquals(List.of("Java", "Spring Boot", "Full Stack"), terms);
        assertTrue(SearchTerms.from(profile, 3).contains("Yazılım Geliştirme Uzmanı"));
    }
}
