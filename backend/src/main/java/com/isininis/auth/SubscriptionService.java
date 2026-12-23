package com.isininis.auth;

import com.isininis.domain.PaymentOrder;
import com.isininis.domain.UserAccount;
import com.isininis.paytr.PaytrClient;
import com.isininis.paytr.PaytrCrypto;
import com.isininis.repo.PaymentOrderRepository;
import com.isininis.repo.UserAccountRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class SubscriptionService {
    public static final BigDecimal MONTHLY_PRICE_TRY = new BigDecimal("49.99");
    public static final int MONTHLY_PRICE_KURUS = 4999;
    private static final Duration PERIOD = Duration.ofDays(30);
    private static final SecureRandom RANDOM = new SecureRandom();

    private final CurrentUser currentUser;
    private final UserAccountRepository users;
    private final PaymentOrderRepository orders;
    private final PaytrClient paytr;
    private final AdminAccounts admins;
    private final String publicUrl;

    public SubscriptionService(CurrentUser currentUser, UserAccountRepository users, PaymentOrderRepository orders,
                               PaytrClient paytr, AdminAccounts admins, @Value("${isinis.public-url}") String publicUrl) {
        this.currentUser = currentUser;
        this.users = users;
        this.orders = orders;
        this.paytr = paytr;
        this.admins = admins;
        this.publicUrl = publicUrl == null ? "" : publicUrl.replaceAll("/$", "");
    }

    public boolean active(UserAccount user) {
        return user != null
                && user.getSubscriptionUntil() != null
                && user.getSubscriptionUntil().isAfter(Instant.now());
    }

    @Transactional
    public Map<String, Object> current() {
        return view(admins.sync(currentUser.require()));
    }

    @Transactional
    public Map<String, Object> rememberInterest() {
        UserAccount user = currentUser.require();
        if (!active(user) && user.getSubscriptionInterestAt() == null) {
            user.setSubscriptionInterestAt(Instant.now());
            users.save(user);
        }
        return view(user);
    }

    @Transactional
    public Map<String, Object> startCheckout(String name, String phone, String address, HttpServletRequest request) {
        if (!paytr.configured()) {
            throw new IllegalArgumentException("Kartla ödeme henüz açık değil.");
        }
        UserAccount user = currentUser.require();
        String buyerName = clean(name, "Ad soyad gerekli.", 60);
        String buyerPhone = phone(phone);
        String buyerAddress = clean(address, "Fatura adresi gerekli.", 400);
        String merchantOid = newOid(user.getId());
        PaymentOrder order = new PaymentOrder();
        order.setUserId(user.getId());
        order.setMerchantOid(merchantOid);
        order.setAmountKurus(MONTHLY_PRICE_KURUS);
        order.setBuyerName(buyerName);
        order.setBuyerPhone(buyerPhone);
        order.setBuyerAddress(buyerAddress);
        order.setTestMode(paytr.testMode());
        orders.save(order);

        String token = paytr.iframeToken(clientIp(request), merchantOid, user.getEmail(), MONTHLY_PRICE_KURUS,
                buyerName, buyerAddress, buyerPhone,
                publicUrl + "/odeme/tamam", publicUrl + "/odeme/hata");
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("iframeToken", token);
        body.put("merchantOid", merchantOid);
        return body;
    }

    @Transactional
    public Map<String, Object> cancelAtPeriodEnd() {
        UserAccount user = currentUser.require();
        if (!active(user)) {
            throw new IllegalArgumentException("Açık bir ücretli dönem yok.");
        }
        user.setSubscriptionCancelAtPeriodEnd(true);
        users.save(user);
        return view(user);
    }

    @Transactional
    public String handleCallback(String merchantOid, String status, String totalAmount, String hash) {
        if (!paytr.configured()) {
            return "PAYTR notification failed: not configured";
        }
        String expected = PaytrCrypto.callbackHash(merchantOid, paytr.merchantSalt(), status, totalAmount, paytr.merchantKey());
        if (!PaytrCrypto.same(expected, hash)) {
            return "PAYTR notification failed: bad hash";
        }
        PaymentOrder order = orders.findByMerchantOid(merchantOid).orElse(null);
        if (order == null) {
            return "PAYTR notification failed: unknown order";
        }
        if (order.getStatus() == PaymentOrder.Status.PAID) {
            return "OK";
        }
        if (!"success".equals(status)) {
            order.setStatus(PaymentOrder.Status.FAILED);
            orders.save(order);
            return "OK";
        }
        int paid;
        try {
            paid = Integer.parseInt(totalAmount);
        } catch (NumberFormatException ex) {
            return "PAYTR notification failed: bad amount";
        }
        if (paid < order.getAmountKurus()) {
            return "PAYTR notification failed: bad amount";
        }
        UserAccount user = users.findById(order.getUserId()).orElse(null);
        if (user == null) {
            return "PAYTR notification failed: unknown user";
        }
        Instant now = Instant.now();
        Instant base = user.getSubscriptionUntil() != null && user.getSubscriptionUntil().isAfter(now)
                ? user.getSubscriptionUntil()
                : now;
        user.setSubscriptionUntil(base.plus(PERIOD));
        user.setSubscriptionCancelAtPeriodEnd(false);
        users.save(user);
        order.setStatus(PaymentOrder.Status.PAID);
        order.setPaidAt(now);
        orders.save(order);
        return "OK";
    }

    private Map<String, Object> view(UserAccount user) {
        boolean paid = active(user);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("priceTry", MONTHLY_PRICE_TRY);
        body.put("paid", paid);
        body.put("until", paid ? user.getSubscriptionUntil().toString() : null);
        body.put("cancelAtPeriodEnd", paid && user.isSubscriptionCancelAtPeriodEnd());
        body.put("interested", user.getSubscriptionInterestAt() != null);
        body.put("checkoutOpen", paytr.configured());
        body.put("testMode", paytr.configured() && paytr.testMode());
        body.put("adminTrial", user.isAdmin());
        return body;
    }

    private static String newOid(Long userId) {
        byte[] bytes = new byte[8];
        RANDOM.nextBytes(bytes);
        StringBuilder hex = new StringBuilder();
        for (byte value : bytes) {
            hex.append(String.format("%02X", value));
        }
        return "IIS" + userId + "T" + Instant.now().getEpochSecond() + "R" + hex;
    }

    private static String clean(String value, String message, int max) {
        String clean = value == null ? "" : value.trim().replaceAll("\\s+", " ");
        if (clean.length() < 3 || clean.length() > max) {
            throw new IllegalArgumentException(message);
        }
        return clean;
    }

    private static String phone(String value) {
        String digits = value == null ? "" : value.replaceAll("\\D", "");
        if (digits.length() < 10 || digits.length() > 15) {
            throw new IllegalArgumentException("Telefon numarası gerekli.");
        }
        return digits;
    }

    static String clientIp(HttpServletRequest request) {
        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank() && realIp.length() <= 39 && !realIp.contains(",")) {
            return realIp.trim();
        }
        String remote = request.getRemoteAddr();
        return remote == null ? "127.0.0.1" : remote;
    }
}
