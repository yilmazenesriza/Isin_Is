package com.isininis.merkezi;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.isininis.auth.CurrentUser;
import com.isininis.domain.MerkeziPreferenceList;
import com.isininis.domain.UserAccount;
import com.isininis.repo.MerkeziPreferenceListRepository;
import com.isininis.repo.UserAccountRepository;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MerkeziPreferenceServiceTest {
    private static final String EMAIL = "aday@example.com";
    private static MerkeziCatalog catalog;
    private static List<String> codes;

    private MerkeziPreferenceService service;
    private MerkeziPreferenceList stored;

    @BeforeAll
    static void load() {
        catalog = new MerkeziCatalog(new ObjectMapper());
        catalog.load();
        codes = catalog.current().cadres().stream().map(MerkeziCatalog.Cadre::code).limit(40).toList();
    }

    @BeforeEach
    void setUp() {
        UserAccount user = new UserAccount();
        ReflectionTestUtils.setField(user, "id", 7L);
        user.setEmail(EMAIL);
        user.setPrivacyAcceptedAt(Instant.now());
        user.setTermsAcceptedAt(Instant.now());
        CurrentUser current = mock(CurrentUser.class);
        when(current.require()).thenReturn(user);
        UserAccountRepository users = mock(UserAccountRepository.class);
        when(users.lockById(7L)).thenReturn(Optional.of(user));
        MerkeziPreferenceListRepository lists = mock(MerkeziPreferenceListRepository.class);
        when(lists.findByUserIdAndCatalogCode(7L, catalog.current().code()))
                .thenAnswer(call -> Optional.ofNullable(stored));
        when(lists.save(any())).thenAnswer(call -> stored = call.getArgument(0));
        service = new MerkeziPreferenceService(catalog, current, users, lists);
    }

    @Test
    void savesOrderAndReadsItBack() {
        assertEquals(List.of(), service.current().codes());
        List<String> order = List.of(codes.get(2), codes.get(0));
        var saved = service.save(EMAIL, order, 0L);
        assertEquals(1, saved.revision());
        assertEquals(order, service.current().codes());
        assertEquals(codes.get(2), saved.cadres().get(0).code());

        service.save(EMAIL, List.of(), 1L);
        assertEquals(List.of(), service.current().codes());
        assertEquals(2, service.current().revision());
    }

    @Test
    void staleRevisionDoesNotOverwrite() {
        service.save(EMAIL, List.of(codes.get(0)), 0L);
        var stale = service.save(EMAIL, List.of(codes.get(1)), 0L);
        assertTrue(stale.conflict());
        assertEquals(List.of(codes.get(0)), stale.codes());
        assertEquals(List.of(codes.get(0)), service.current().codes());

        var repeated = service.save(EMAIL, List.of(codes.get(0)), 0L);
        assertFalse(repeated.conflict());
        assertEquals(1, repeated.revision());
    }

    @Test
    void mergeKeepsAccountOrderAndReportsOverflow() {
        service.save(EMAIL, List.of(codes.get(5)), 0L);
        var merged = service.merge(EMAIL, List.of(codes.get(1), "yok", codes.get(5)));
        assertEquals(List.of(codes.get(5), codes.get(1)), merged.codes());
        assertEquals(1, merged.added());

        var again = service.merge(EMAIL, List.of(codes.get(1)));
        assertEquals(0, again.added());
        assertEquals(merged.revision(), again.revision());

        var full = service.merge(EMAIL, codes.subList(6, 36));
        assertEquals(30, full.codes().size());
        assertEquals(codes.subList(34, 36), full.skipped());
    }

    @Test
    void rejectsInvalidWrites() {
        assertThrows(IllegalArgumentException.class, () -> service.save(EMAIL, List.of("yok"), 0L));
        assertThrows(IllegalArgumentException.class, () -> service.save(EMAIL, codes.subList(0, 31), 0L));
        assertThrows(IllegalArgumentException.class, () -> service.save(EMAIL, null, 0L));
        assertThrows(IllegalArgumentException.class, () -> service.save("baska@example.com", List.of(), 0L));
        assertThrows(IllegalArgumentException.class, () -> service.merge("baska@example.com", List.of()));
    }
}
