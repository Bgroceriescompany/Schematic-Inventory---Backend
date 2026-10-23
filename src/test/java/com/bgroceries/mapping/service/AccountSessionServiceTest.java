package com.bgroceries.mapping.service;

import com.bgroceries.mapping.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class AccountSessionServiceTest {
    private final JdbcTemplate jdbc = mock(JdbcTemplate.class);
    private final Instant now = Instant.parse("2026-10-23T03:00:00Z");
    private final AccountSessionService service = new AccountSessionService(jdbc, Clock.fixed(now, ZoneOffset.UTC));
    private User user(int minutes) {
        User user = new User(); user.setId(7L); user.setSessionTimeoutMinutes(minutes); return user;
    }

    @Test void validatesAllowedAccountDurationsAndDefault() {
        assertEquals(5, new User().getSessionTimeoutMinutes());
        for (int minutes : new int[]{1, 5, 10}) assertEquals(minutes, user(minutes).getSessionTimeoutMinutes());
        for (int minutes : new int[]{0, -1, 2, 60}) assertThrows(IllegalArgumentException.class, () -> user(minutes));
    }

    @Test void idleValidationUsesCurrentAccountPolicyWithoutUpdatingActivity() {
        for (int minutes : new int[]{1, 5, 10}) {
            when(jdbc.queryForObject(anyString(), eq(Integer.class), eq("session"), eq(7L),
                    eq(Timestamp.from(now.minusSeconds(minutes * 60L))), eq(Timestamp.from(now)))).thenReturn(1);
            assertTrue(service.isActive("session", user(minutes)));
        }
        verify(jdbc, never()).update(anyString(), any(Object[].class));
    }

    @Test void missingLegacySessionAndExpiredSessionAreRejected() {
        assertFalse(service.isActive(null, user(5))); verifyNoInteractions(jdbc);
        when(jdbc.queryForObject(anyString(), eq(Integer.class), any(Object[].class))).thenReturn(0);
        assertFalse(service.isActive("expired", user(5)));
    }

    @Test void activityUpdateIsGuardedAgainstRevivingExpiredOrWrongUserSessions() {
        when(jdbc.update(anyString(), any(Object[].class))).thenReturn(0, 1);
        assertFalse(service.touch("session", user(1)));
        assertTrue(service.touch("session", user(1)));
        verify(jdbc, times(2)).update(contains("last_activity > ? AND expires_at > ?"),
                eq(Timestamp.from(now)), eq("session"), eq(7L), eq(Timestamp.from(now.minusSeconds(60))), eq(Timestamp.from(now)));
    }

    @Test void logoutRevokesOnlyTheAuthenticatedSession() {
        service.revoke("session", user(5));
        verify(jdbc).update("DELETE FROM auth_sessions WHERE id = ? AND user_id = ?", "session", 7L);
    }
}
