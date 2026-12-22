package com.isininis.profile;

import com.isininis.domain.Profile;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProfileReadyTest {
    @Test
    void cityAloneIsEnoughWithoutKpss() {
        Profile profile = new Profile();
        profile.setCity("Ankara");
        assertTrue(profile.readyToQuery());
    }

    @Test
    void occupationIsEnoughWithoutKpss() {
        Profile profile = new Profile();
        profile.setOccupations(List.of("Yazılım Geliştirme Uzmanı"));
        assertTrue(profile.readyToQuery());
    }

    @Test
    void emptyProfileIsNotReady() {
        assertFalse(new Profile().readyToQuery());
    }
}
