package com.isininis.paytr;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PaytrCryptoTest {
    @Test
    void acceptsMatchingCallbackHash() {
        String hash = PaytrCrypto.callbackHash("IIS1ABC", "salt-value", "success", "4999", "merchant-key");
        assertTrue(PaytrCrypto.same(hash, PaytrCrypto.callbackHash("IIS1ABC", "salt-value", "success", "4999", "merchant-key")));
    }

    @Test
    void rejectsChangedCallbackAmount() {
        String hash = PaytrCrypto.callbackHash("IIS1ABC", "salt-value", "success", "4999", "merchant-key");
        assertFalse(PaytrCrypto.same(hash, PaytrCrypto.callbackHash("IIS1ABC", "salt-value", "success", "1", "merchant-key")));
    }
}
