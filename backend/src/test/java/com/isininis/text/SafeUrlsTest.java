package com.isininis.text;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SafeUrlsTest {
    @Test
    void keepsHttpsListing() {
        assertEquals("https://www.kariyer.net/is-ilani/ornek", SafeUrls.httpsOnly("https://www.kariyer.net/is-ilani/ornek"));
    }

    @Test
    void dropsUnsafeSchemes() {
        assertEquals("", SafeUrls.httpsOnly("javascript:alert(1)"));
        assertEquals("", SafeUrls.httpsOnly("http://example.com/ilan"));
        assertEquals("", SafeUrls.httpsOnly("https://user@evil.example/ilan"));
    }

    @Test
    void pinsListingHosts() {
        org.junit.jupiter.api.Assertions.assertTrue(SafeUrls.httpsHost("https://kamuilan.sbb.gov.tr/ilanDetay.aspx?id=1", "kamuilan.sbb.gov.tr"));
        org.junit.jupiter.api.Assertions.assertFalse(SafeUrls.httpsHost("https://evil.example/ilanDetay.aspx", "kamuilan.sbb.gov.tr"));
    }
}
