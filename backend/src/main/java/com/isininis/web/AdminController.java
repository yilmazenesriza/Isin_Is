package com.isininis.web;

import com.isininis.auth.AdminAccounts;
import com.isininis.auth.CurrentUser;
import com.isininis.auth.MemberAdminService;
import com.isininis.auth.SubscriptionAlertService;
import com.isininis.query.QuerySettingsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final QuerySettingsService settings;
    private final AdminAccounts admins;
    private final CurrentUser currentUser;
    private final SubscriptionAlertService alerts;
    private final MemberAdminService memberAdmin;

    public AdminController(QuerySettingsService settings, AdminAccounts admins, CurrentUser currentUser,
                           SubscriptionAlertService alerts, MemberAdminService memberAdmin) {
        this.settings = settings;
        this.admins = admins;
        this.currentUser = currentUser;
        this.alerts = alerts;
        this.memberAdmin = memberAdmin;
    }

    @GetMapping("/settings")
    public Map<String, Object> settings() {
        admins.requireAdmin(currentUser.require());
        return Map.of("queryCooldownMinutes", settings.cooldownMinutes());
    }

    @PutMapping("/settings")
    public Map<String, Object> save(@RequestBody SettingsRequest body) {
        admins.requireAdmin(currentUser.require());
        int minutes = body == null || body.queryCooldownMinutes() == null ? -1 : body.queryCooldownMinutes();
        return Map.of("queryCooldownMinutes", settings.saveCooldownMinutes(minutes));
    }

    @PostMapping("/subscription-alert")
    public Map<String, Object> sendAlert() {
        return alerts.sendNow(admins.requireAdmin(currentUser.require()));
    }

    @GetMapping("/members")
    public List<MemberAdminService.MemberSummary> members(@RequestParam(name = "q", required = false) String query) {
        admins.requireAdmin(currentUser.require());
        return memberAdmin.list(query);
    }

    @GetMapping("/members/{id}")
    public MemberAdminService.MemberDetail member(@PathVariable long id) {
        admins.requireAdmin(currentUser.require());
        return memberAdmin.get(id);
    }

    @PutMapping("/members/{id}")
    public MemberAdminService.MemberDetail saveMember(@PathVariable long id, @RequestBody MemberUpdate body) {
        admins.requireAdmin(currentUser.require());
        if (body == null || body.email() == null || body.email().isBlank()) {
            throw new IllegalArgumentException("E-posta gerekli.");
        }
        return memberAdmin.update(id, body.email(), body.fullName(), body.admin(), body.active());
    }

    public record SettingsRequest(Integer queryCooldownMinutes) {
    }

    public record MemberUpdate(String email, String fullName, Boolean admin, Boolean active) {
    }
}
