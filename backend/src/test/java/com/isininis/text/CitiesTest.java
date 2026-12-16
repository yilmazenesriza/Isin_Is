package com.isininis.text;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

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
}
