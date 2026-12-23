package com.isininis.web;

import com.isininis.auth.ContactService;
import com.isininis.auth.RequestLimiter;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.Map;

@RestController
@RequestMapping("/api/contact")
public class ContactController {
    private final ContactService contact;
    private final RequestLimiter limiter;

    public ContactController(ContactService contact, RequestLimiter limiter) {
        this.contact = contact;
        this.limiter = limiter;
    }

    @PostMapping
    public Map<String, String> send(@RequestBody ContactBody body, HttpServletRequest request) {
        limiter.check("contact", request, body.email(), 5, Duration.ofHours(1));
        contact.send(body.name(), body.email(), body.message());
        return Map.of("message", "İletin alındı. En kısa sürede dönüş yapılır.");
    }

    public record ContactBody(String name, String email, String message) {
    }
}
