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
}
