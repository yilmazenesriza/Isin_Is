package com.isininis.web;

import com.isininis.auth.AccountService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/account")
public class AccountController {
    private final AccountService accounts;

    public AccountController(AccountService accounts) {
        this.accounts = accounts;
    }

    @GetMapping("/export")
    public Map<String, Object> export() {
        return accounts.export();
    }

    @DeleteMapping
    public Map<String, String> delete(@RequestBody DeleteBody body, HttpServletRequest request) {
        accounts.delete(body == null ? null : body.email(), request);
        return Map.of("message", "Hesap ve bağlı kayıtlar silindi.");
    }

    public record DeleteBody(String email) {}
}
