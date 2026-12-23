package com.isininis.web;

import com.isininis.auth.AccountReauth;
import com.isininis.auth.AccountService;
import com.isininis.auth.RequestLimiter;
import com.isininis.auth.SubscriptionService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.Map;

@RestController
@RequestMapping("/api/account")
public class AccountController {
    private final AccountService accounts;
    private final com.isininis.auth.CurrentUser currentUser;
    private final RequestLimiter limiter;
    private final SubscriptionService subscriptions;

    public AccountController(AccountService accounts, com.isininis.auth.CurrentUser currentUser, RequestLimiter limiter,
                             SubscriptionService subscriptions) {
        this.accounts = accounts;
        this.currentUser = currentUser;
        this.limiter = limiter;
        this.subscriptions = subscriptions;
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
}
