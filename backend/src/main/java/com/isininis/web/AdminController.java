package com.isininis.web;

import com.isininis.auth.AdminAccounts;
import com.isininis.auth.CurrentUser;
import com.isininis.query.QuerySettingsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final QuerySettingsService settings;
    private final AdminAccounts admins;
    private final CurrentUser currentUser;

    public AdminController(QuerySettingsService settings, AdminAccounts admins, CurrentUser currentUser) {
        this.settings = settings;
        this.admins = admins;
        this.currentUser = currentUser;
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

    public record SettingsRequest(Integer queryCooldownMinutes) {
    }
}
