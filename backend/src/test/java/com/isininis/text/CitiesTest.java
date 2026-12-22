package com.isininis.text;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CitiesTest {
    @Test
    void keepsIstanbulSidesAndCollapsesGenericVariants() {
        assertEquals("İstanbul(Avr.)", Cities.normalize("İstanbul(Avr.)"));
        assertEquals("İstanbul(Asya)", Cities.normalize("İstanbul(Asya)"));
        assertEquals("İstanbul(Avr.)", Cities.normalize("İstanbul (Avrupa)"));
        assertEquals("İstanbul(Asya)", Cities.normalize("Istanbul Asian Side"));
        assertEquals("İstanbul", Cities.normalize("Greater Istanbul"));
        assertEquals("İstanbul", Cities.normalize("İstanbul, Türkiye"));
        assertEquals("İstanbul", Cities.normalize("Istanbul"));
        assertEquals("İstanbul", Cities.normalize("  İstanbul  "));
    }

    @Test
    void stripsCountryAndMapsKnownCities() {
        assertEquals("Ankara", Cities.normalize("Ankara, Türkiye"));
        assertEquals("Konya", Cities.normalize("Konya"));
        assertNull(Cities.normalize(" "));
    }

    @Test
    void keepsOnlyPreferredCitiesAndTreatsIstanbulSidesAsIstanbul() {
        List<String> preferred = List.of("İstanbul", "Bursa");
        assertTrue(Cities.allowed(preferred, "İstanbul(Avr.)", ""));
        assertTrue(Cities.allowed(preferred, "Bursa", ""));
        assertFalse(Cities.allowed(preferred, "Ankara", ""));
        assertTrue(Cities.allowed(preferred, null, "Kadıköy İstanbul ofisinde çalışılacak."));
        assertFalse(Cities.allowed(preferred, null, "Ankara ofisinde çalışılacak."));
        assertTrue(Cities.allowed(preferred, null, "Uzaktan çalışmaya uygun yazılım ilanı."));
        assertTrue(Cities.allowed(preferred, "Çeşitli İller", "İstanbul ve Bursa kadroları vardır."));
        assertFalse(Cities.allowed(preferred, "Çeşitli İller", "Ankara ve İzmir kadroları vardır."));
        assertTrue(Cities.allowed(preferred, "Türkiye", "Uzaktan yazılım ilanı."));
        assertTrue(Cities.allowed(List.of(), "Ankara", ""));
    }
}
