package com.isininis.source;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class KariyerKapisiSourceTest {
    @Test
    void announcementUrlOpensTheKariyerKapisiDetailPage() {
        assertEquals(
                "https://kariyerkapisi.gov.tr/IlanDetay?i=e4593a8e-7d37-47f6-b284-f40018c9b3b9",
                KariyerKapisiSource.announcementUrl("e4593a8e-7d37-47f6-b284-f40018c9b3b9"));
        assertEquals("", KariyerKapisiSource.announcementUrl(" "));
        assertEquals("", KariyerKapisiSource.announcementUrl(null));
    }
}
