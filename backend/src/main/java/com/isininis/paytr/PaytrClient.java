package com.isininis.paytr;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.StringJoiner;

@Component
public class PaytrClient {
    private final String merchantId;
    private final String merchantKey;
    private final String merchantSalt;
    private final boolean testMode;
    private final ObjectMapper mapper;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    public PaytrClient(@Value("${isinis.paytr.merchant-id:}") String merchantId,
                       @Value("${isinis.paytr.merchant-key:}") String merchantKey,
                       @Value("${isinis.paytr.merchant-salt:}") String merchantSalt,
                       @Value("${isinis.paytr.test-mode:true}") boolean testMode,
                       ObjectMapper mapper) {
        this.merchantId = merchantId == null ? "" : merchantId.trim();
        this.merchantKey = merchantKey == null ? "" : merchantKey.trim();
        this.merchantSalt = merchantSalt == null ? "" : merchantSalt.trim();
        this.testMode = testMode;
        this.mapper = mapper;
    }

    public boolean configured() {
        return !merchantId.isBlank() && !merchantKey.isBlank() && !merchantSalt.isBlank();
    }

    public boolean testMode() {
        return testMode;
    }

    public String merchantKey() {
        return merchantKey;
    }

    public String merchantSalt() {
        return merchantSalt;
    }

    public String iframeToken(String userIp, String merchantOid, String email, int amountKurus,
                              String userName, String userAddress, String userPhone,
                              String okUrl, String failUrl) {
        if (!configured()) {
            throw new IllegalArgumentException("Kartla ödeme henüz açık değil.");
        }
        String paymentAmount = Integer.toString(amountKurus);
        String userBasket = basket();
        String noInstallment = "1";
        String maxInstallment = "0";
        String currency = "TL";
        String test = testMode ? "1" : "0";
        String token = PaytrCrypto.iframeToken(merchantId, userIp, merchantOid, email, paymentAmount, userBasket,
                noInstallment, maxInstallment, currency, test, merchantKey, merchantSalt);

        Map<String, String> form = new LinkedHashMap<>();
        form.put("merchant_id", merchantId);
        form.put("user_ip", userIp);
        form.put("merchant_oid", merchantOid);
        form.put("email", email);
        form.put("payment_amount", paymentAmount);
        form.put("paytr_token", token);
        form.put("user_basket", userBasket);
        form.put("debug_on", testMode ? "1" : "0");
        form.put("no_installment", noInstallment);
        form.put("max_installment", maxInstallment);
        form.put("user_name", userName);
        form.put("user_address", userAddress);
        form.put("user_phone", userPhone);
        form.put("merchant_ok_url", okUrl);
        form.put("merchant_fail_url", failUrl);
        form.put("timeout_limit", "30");
        form.put("currency", currency);
        form.put("test_mode", test);
        form.put("lang", "tr");

        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create("https://www.paytr.com/odeme/api/get-token"))
                    .timeout(Duration.ofSeconds(20))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(encode(form)))
                    .build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            JsonNode body = mapper.readTree(response.body() == null ? "{}" : response.body());
            if (!"success".equals(body.path("status").asText()) || body.path("token").asText("").isBlank()) {
                throw new IllegalArgumentException("PayTR ödeme formu açılamadı. Biraz sonra yeniden dene.");
            }
            return body.path("token").asText();
        } catch (IllegalArgumentException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalArgumentException("PayTR ödeme formu açılamadı. Biraz sonra yeniden dene.");
        }
    }

    private String basket() {
        try {
            String json = mapper.writeValueAsString(new Object[][] {
                    { "İşin İş ücretli plan, 1 ay", "49.99", 1 }
            });
            return java.util.Base64.getEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8));
        } catch (Exception ex) {
            throw new IllegalStateException("Sepet hazırlanamadı.");
        }
    }

    private static String encode(Map<String, String> form) {
        StringJoiner joiner = new StringJoiner("&");
        form.forEach((key, value) -> joiner.add(URLEncoder.encode(key, StandardCharsets.UTF_8)
                + "=" + URLEncoder.encode(value, StandardCharsets.UTF_8)));
        return joiner.toString();
    }
}
