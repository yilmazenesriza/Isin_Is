package com.isininis.text;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class TextKitTest {
    @Test
    void dropsNullBytesBeforeSavingListingText() {
        String cleaned = TextKit.clip("Kamu\u0000 ilanı", 40);
        assertEquals("Kamu ilanı", cleaned);
        assertFalse(cleaned.contains("\u0000"));
    }
}
