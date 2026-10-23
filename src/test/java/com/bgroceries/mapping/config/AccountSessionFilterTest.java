package com.bgroceries.mapping.config;

import com.bgroceries.mapping.entity.User;
import com.bgroceries.mapping.repository.UserRepository;
import com.bgroceries.mapping.service.AccountSessionService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class AccountSessionFilterTest {
    private final JwtUtil jwt = mock(JwtUtil.class);
    private final UserRepository users = mock(UserRepository.class);
    private final AccountSessionService sessions = mock(AccountSessionService.class);
    private final JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwt, users, sessions);
    private final FilterChain chain = mock(FilterChain.class);
    private final MockHttpServletResponse response = new MockHttpServletResponse();
    private final User user = new User("operator", "hash", "Operator", "SHELF_STAFF", true);

    @AfterEach void clear() { SecurityContextHolder.clearContext(); }
    private MockHttpServletRequest request(String path) {
        var req = new MockHttpServletRequest("GET", path);
        req.setServletPath(path); req.addHeader("Authorization", "Bearer token"); return req;
    }
    private void signedToken() {
        when(jwt.extractUsername("token")).thenReturn("operator");
        when(jwt.validateToken("token", "operator")).thenReturn(true);
        when(jwt.extractClaim(eq("token"), any())).thenAnswer(call -> {
            Claims claims = mock(Claims.class); when(claims.getId()).thenReturn("session-id");
            java.util.function.Function<Claims, Object> resolver = call.getArgument(1); return resolver.apply(claims);
        });
        when(users.findByUsername("operator")).thenReturn(Optional.of(user));
    }
    @Test void expiredSessionStopsTheRequestWith401() throws Exception {
        signedToken();
        filter.doFilter(request("/api/products"), response, chain);
        assertEquals(401, response.getStatus()); assertTrue(response.getContentAsString().contains("Session expired"));
        verifyNoInteractions(chain);
    }
    @Test void activeSessionAuthenticatesWithoutTouchingIdleDeadline() throws Exception {
        signedToken(); when(sessions.isActive("session-id", user)).thenReturn(true);
        var req = request("/api/products"); filter.doFilter(req, response, chain);
        verify(chain).doFilter(req, response);
        assertSame(user, SecurityContextHolder.getContext().getAuthentication().getPrincipal());
        assertEquals("session-id", req.getAttribute("accountSessionId"));
        verify(sessions, never()).touch(any(), any());
    }
    @Test void oldTokenDoesNotPreventSigningInAgain() throws Exception {
        var req = request("/api/auth/login"); filter.doFilter(req, response, chain);
        verify(chain).doFilter(req, response); verifyNoInteractions(jwt, sessions);
    }
}
