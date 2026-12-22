package com.isininis.web;

import com.isininis.auth.SsoService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/sso")
public class SsoController {
    private final SsoService sso;

    public SsoController(SsoService sso) {
        this.sso = sso;
    }

    @PostMapping("/ticket")
    public Map<String, String> ticket() {
        return Map.of("ticket", sso.issueTicket());
    }
}
