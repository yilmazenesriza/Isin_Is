package com.isininis.web;

import com.isininis.auth.AccountReauth;
import com.isininis.auth.AccountService;
import com.isininis.auth.DailyDigestService;
import com.isininis.auth.RequestLimiter;
import com.isininis.auth.SubscriptionAlertService;
import com.isininis.auth.SubscriptionService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/account")
public class AccountController {
    private final AccountService accounts;
    private final com.isininis.auth.CurrentUser currentUser;
    private final RequestLimiter limiter;
    private final SubscriptionService subscriptions;
    private final SubscriptionAlertService alerts;
    private final DailyDigestService digest;

    public AccountController(AccountService accounts, com.isininis.auth.CurrentUser currentUser, RequestLimiter limiter,
                             SubscriptionService subscriptions, SubscriptionAlertService alerts, DailyDigestService digest) {
        this.accounts = accounts;
        this.currentUser = currentUser;
        this.limiter = limiter;
        this.subscriptions = subscriptions;
        this.alerts = alerts;
        this.digest = digest;
    }

    @GetMapping("/digest")
    public Map<String, Object> digest() {
        return digest.current();
    }

    @PutMapping("/digest")
    public Map<String, Object> saveDigest(@RequestBody DigestBody body) {
        return digest.save(
                body == null ? null : body.enabled(),
                body == null ? null : body.hour(),
                body == null ? null : body.minute(),
                body == null ? null : body.publishedWindow(),
                body == null ? null : body.workplaceModes(),
                body == null ? null : body.sources());
    }

    @GetMapping("/notifications")
    public Map<String, Object> notifications() {
        return alerts.current();
    }

    @PutMapping("/notifications")
    public Map<String, Object> saveNotifications(@RequestBody NotificationBody body) {
        return alerts.save(body == null ? null : body.matchAlerts(), body == null ? null : body.deadlineAlerts());
    }

    @PostMapping("/notifications/send")
    public Map<String, Object> sendNotifications(HttpServletRequest request) {
        limiter.check("alert-ip", request, "", 6, Duration.ofMinutes(15));
        limiter.check("alert", request, currentUser.require().getEmail(), 3, Duration.ofMinutes(15));
        return alerts.sendNow();
    }

    @GetMapping("/subscription")
    public Map<String, Object> subscription() {
        return subscriptions.current();
    }

    @PostMapping("/subscription-interest")
    public Map<String, Object> subscriptionInterest(HttpServletRequest request) {
        limiter.check("subscription-ip", request, "", 8, Duration.ofMinutes(15));
        limiter.check("subscription", request, currentUser.require().getEmail(), 5, Duration.ofMinutes(15));
        return subscriptions.rememberInterest();
    }

    @PostMapping("/subscription-checkout")
    public Map<String, Object> subscriptionCheckout(@RequestBody CheckoutBody body, HttpServletRequest request) {
        limiter.check("checkout-ip", request, "", 8, Duration.ofMinutes(15));
        limiter.check("checkout", request, currentUser.require().getEmail(), 5, Duration.ofMinutes(15));
        return subscriptions.startCheckout(
                body == null ? null : body.name(),
                body == null ? null : body.phone(),
                body == null ? null : body.address(),
                request);
    }

    @PostMapping("/subscription-cancel")
    public Map<String, Object> subscriptionCancel(HttpServletRequest request) {
        limiter.check("subscription-ip", request, "", 8, Duration.ofMinutes(15));
        limiter.check("subscription", request, currentUser.require().getEmail(), 5, Duration.ofMinutes(15));
        return subscriptions.cancelAtPeriodEnd();
    }

    @PostMapping("/export")
    public Map<String, Object> export(@RequestBody ConfirmBody body, HttpServletRequest request) {
        return accounts.export(body == null ? null : body.email(), body == null ? null : body.password(), request);
    }

    @PostMapping("/reauth-intent")
    public Map<String, String> reauthIntent(HttpServletRequest request) {
        AccountReauth.begin(request, currentUser.require().getEmail());
        return Map.of("message", "Google ile doğrulamaya geç.");
    }

    @PostMapping("/password")
    public Map<String, String> changePassword(@RequestBody PasswordBody body, HttpServletRequest request) {
        limiter.check("password-ip", request, "", 8, Duration.ofMinutes(15));
        limiter.check("password", request, currentUser.require().getEmail(), 5, Duration.ofMinutes(15));
        accounts.changePassword(body == null ? null : body.currentPassword(), body == null ? null : body.newPassword(), request);
        return Map.of("message", "Şifre güncellendi.");
    }

    @DeleteMapping
    public Map<String, String> delete(@RequestBody ConfirmBody body, HttpServletRequest request) {
        accounts.delete(body == null ? null : body.email(), body == null ? null : body.password(), request);
        return Map.of("message", "Hesap ve bağlı kayıtlar silindi.");
    }

    public record ConfirmBody(String email, String password) {}

    public record PasswordBody(String currentPassword, String newPassword) {}

    public record CheckoutBody(String name, String phone, String address) {}

    public record NotificationBody(Boolean matchAlerts, Boolean deadlineAlerts) {}

    public record DigestBody(Boolean enabled, Integer hour, Integer minute, String publishedWindow,
                             List<String> workplaceModes, List<String> sources) {}
}
