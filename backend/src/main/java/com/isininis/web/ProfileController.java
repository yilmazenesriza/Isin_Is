package com.isininis.web;

import com.isininis.profile.ProfileService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {
    private final ProfileService profiles;

    public ProfileController(ProfileService profiles) {
        this.profiles = profiles;
    }

    @GetMapping
    public ApiResponses.ProfileResponse get() {
        return ApiResponses.ProfileResponse.from(profiles.current());
    }

    @PutMapping
    public ApiResponses.ProfileResponse save(@RequestBody ProfileRequest request) {
        return ApiResponses.ProfileResponse.from(profiles.save(request));
    }
}
