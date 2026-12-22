package com.isininis.web;

import com.isininis.auth.ContactService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/contact")
public class ContactController {
    private final ContactService contact;

    public ContactController(ContactService contact) {
        this.contact = contact;
    }

    @PostMapping
    public Map<String, String> send(@RequestBody ContactBody body) {
        contact.send(body.name(), body.email(), body.message());
        return Map.of("message", "İletin alındı. En kısa sürede dönüş yapılır.");
    }

    public record ContactBody(String name, String email, String message) {
    }
}
