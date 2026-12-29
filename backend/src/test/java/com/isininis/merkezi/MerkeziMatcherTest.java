package com.isininis.merkezi;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.isininis.domain.Enums;
import com.isininis.domain.Profile;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MerkeziMatcherTest {
    private static MerkeziCatalog loaded;
    private static MerkeziCatalog.Catalog catalog;
    private final MerkeziMatcher matcher = new MerkeziMatcher();

    @BeforeAll
    static void load() {
        loaded = new MerkeziCatalog(new ObjectMapper());
        loaded.load();
        catalog = loaded.current();
    }

    @Test
    void loadsTheOfficialCadreCounts() {
        assertEquals(7761, catalog.cadres().size());
        assertEquals(29061, catalog.quotaTotal());
        assertEquals(7, cadre("303020692").quota());
        assertEquals("MÜHENDİS", cadre("303020692").title());
        assertEquals("İstanbul", cadre("303020692").city());
    }

    @Test
    void loadsTheUniqueOsymNitelikCatalog() {
        var items = loaded.masterNitelikler();
        var codes = items.stream().map(MerkeziCatalog.MasterNitelik::code).toList();
        assertEquals(codes.size(), codes.stream().distinct().count());
        assertTrue(items.size() > 900);
        assertTrue(codes.contains("2001"));
        assertTrue(codes.contains("3001"));
        assertTrue(codes.contains("4001"));
        assertTrue(codes.contains("4611"));
        assertTrue(codes.contains("7335"));
        assertTrue(codes.contains("3050"));
        assertTrue(catalog.nitelik().size() < items.size());
        assertEquals(77, catalog.nitelik().size());
    }

    @Test
    void matchesElectricalEngineerToIstanbulHealthCadre() {
        Profile profile = profile("Elektrik Mühendisliği", "Mühendis", Enums.EducationLevel.LISANS);
        profile.setKpssP3(78.0);
        MerkeziMatcher.Decision decision = matcher.evaluate(profile, cadre("303020692"), catalog);
        assertTrue(decision.listed());
        assertEquals("UYGUN", decision.verdict());
        assertTrue(decision.reasons().stream().anyMatch(reason -> "BOLUM".equals(reason.code())));
    }

    @Test
    void doesNotMatchElectricalEngineerToHealthPhysicistCadres() {
        Profile profile = profile("Elektrik-Elektronik Mühendisliği", "Elektrik-Elektronik Mühendisi", Enums.EducationLevel.LISANS);
        profile.setKpssP3(78.0);
        assertFalse(matcher.evaluate(profile, cadre("303012166"), catalog).listed());
        assertFalse(matcher.evaluate(profile, cadre("303020923"), catalog).listed());
        assertTrue(matcher.evaluate(profile, cadre("303020692"), catalog).listed());
    }

    @Test
    void matchesSelectedNitelikEvenOutsideDepartmentGuess() {
        Profile profile = profile("Elektrik-Elektronik Mühendisliği", "Elektrik-Elektronik Mühendisi", Enums.EducationLevel.LISANS);
        profile.setOsymNitelikCodes(List.of("4611"));
        profile.setKpssP3(78.0);
        assertTrue(matcher.evaluate(profile, cadre("303020692"), catalog).listed());
        assertFalse(matcher.evaluate(profile, cadre("303012166"), catalog).listed());
    }

    @Test
    void doesNotMatchNursingToAnEngineeringCadre() {
        Profile profile = profile("Hemşirelik", "Hemşire", Enums.EducationLevel.LISANS);
        assertFalse(matcher.evaluate(profile, cadre("303020692"), catalog).listed());
    }

    private static Profile profile(String department, String occupation, Enums.EducationLevel education) {
        Profile profile = new Profile();
        profile.setDepartment(department);
        profile.setOccupations(List.of(occupation));
        profile.setEducationLevel(education);
        return profile;
    }

    private static MerkeziCatalog.Cadre cadre(String code) {
        return catalog.cadres().stream()
                .filter(item -> code.equals(item.code()))
                .findFirst()
                .orElseThrow();
    }
}
