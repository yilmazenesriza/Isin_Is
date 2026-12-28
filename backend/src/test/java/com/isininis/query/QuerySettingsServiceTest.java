package com.isininis.query;

import com.isininis.domain.Enums;
import com.isininis.domain.QueryRun;
import com.isininis.domain.UserAccount;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class QuerySettingsServiceTest {
    private final QuerySettingsService settings = new QuerySettingsService(null, null, null, null, null, null, null);

    @Test
    void waitsThreeHoursAfterTheLastQueryForMembers() {
        UserAccount member = new UserAccount();
        QueryRun latest = new QueryRun();
        Instant started = Instant.parse("2026-12-22T10:00:00Z");
        latest.setStartedAt(started);
        latest.setStatus(Enums.QueryStatus.DONE);

        assertEquals(started.plusSeconds(3 * 3600), settings.nextAllowedAt(member, latest, 180));
    }

    @Test
    void failedQueryDoesNotStartTheWait() {
        UserAccount member = new UserAccount();
        assertNull(settings.nextAllowedAt(member, null, 180));
    }

    @Test
    void letsAdminQueryWithoutWaiting() {
        UserAccount admin = new UserAccount();
        admin.setAdmin(true);
        QueryRun latest = new QueryRun();
        latest.setStartedAt(Instant.parse("2026-12-22T10:00:00Z"));

        assertNull(settings.nextAllowedAt(admin, latest, 180));
    }
}
