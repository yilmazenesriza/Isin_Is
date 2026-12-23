package com.isininis.paytr;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

public final class PaytrCrypto {
    private PaytrCrypto() {}

    public static String iframeToken(String merchantId, String userIp, String merchantOid, String email,
                                     String paymentAmount, String userBasket, String noInstallment,
                                     String maxInstallment, String currency, String testMode,
                                     String merchantKey, String merchantSalt) {
        String hashStr = merchantId + userIp + merchantOid + email + paymentAmount + userBasket
                + noInstallment + maxInstallment + currency + testMode;
        return hmac(hashStr + merchantSalt, merchantKey);
    }

    public static String callbackHash(String merchantOid, String merchantSalt, String status, String totalAmount,
                                      String merchantKey) {
        return hmac(merchantOid + merchantSalt + status + totalAmount, merchantKey);
    }

    public static boolean same(String left, String right) {
        if (left == null || right == null) {
            return false;
        }
        return MessageDigest.isEqual(left.getBytes(StandardCharsets.UTF_8), right.getBytes(StandardCharsets.UTF_8));
    }

    private static String hmac(String value, String key) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return Base64.getEncoder().encodeToString(mac.doFinal(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException("PayTR imzası üretilemedi.");
        }
    }
}
