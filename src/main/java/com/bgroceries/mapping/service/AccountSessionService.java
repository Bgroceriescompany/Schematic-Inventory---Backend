package com.bgroceries.mapping.service;

import com.bgroceries.mapping.config.JwtUtil;
import com.bgroceries.mapping.entity.User;
import io.jsonwebtoken.Claims;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

/** Persisted idle deadlines are shared by all backend instances. Ordinary polling never extends them. */
@Service
public class AccountSessionService {
    private final JdbcTemplate jdbc;
    private final Clock clock;

    @org.springframework.beans.factory.annotation.Autowired
    public AccountSessionService(JdbcTemplate jdbc) { this(jdbc, Clock.systemUTC()); }
    AccountSessionService(JdbcTemplate jdbc, Clock clock) { this.jdbc = jdbc; this.clock = clock; }

    public void create(String token, User user, JwtUtil jwt) {
        Instant now = clock.instant();
        jdbc.update("DELETE FROM auth_sessions WHERE expires_at <= ?", Timestamp.from(now));
        jdbc.update("INSERT INTO auth_sessions (id, user_id, last_activity, expires_at) VALUES (?, ?, ?, ?)",
                jwt.extractClaim(token, Claims::getId), user.getId(), Timestamp.from(now),
                new Timestamp(jwt.extractClaim(token, Claims::getExpiration).getTime()));
    }

    public boolean isActive(String id, User user) {
        if (id == null) return false; // Pre-migration tokens must sign in again.
        Instant now = clock.instant();
        Integer count = jdbc.queryForObject("SELECT count(*) FROM auth_sessions WHERE id = ? AND user_id = ? AND last_activity > ? AND expires_at > ?",
                Integer.class, id, user.getId(), cutoff(now, user), Timestamp.from(now));
        return count != null && count == 1;
    }

    public boolean touch(String id, User user) {
        if (id == null) return false;
        Instant now = clock.instant();
        // The condition prevents a late heartbeat from reviving an expired session.
        return jdbc.update("UPDATE auth_sessions SET last_activity = ? WHERE id = ? AND user_id = ? AND last_activity > ? AND expires_at > ?",
                Timestamp.from(now), id, user.getId(), cutoff(now, user), Timestamp.from(now)) == 1;
    }

    public void revoke(String id, User user) {
        jdbc.update("DELETE FROM auth_sessions WHERE id = ? AND user_id = ?", id, user.getId());
    }

    private Timestamp cutoff(Instant now, User user) {
        return Timestamp.from(now.minus(user.getSessionTimeoutMinutes(), ChronoUnit.MINUTES));
    }
}
