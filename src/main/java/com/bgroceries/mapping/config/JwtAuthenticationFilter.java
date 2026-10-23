package com.bgroceries.mapping.config;

import com.bgroceries.mapping.entity.User;
import com.bgroceries.mapping.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.Optional;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final com.bgroceries.mapping.service.AccountSessionService sessions;

    public JwtAuthenticationFilter(JwtUtil jwtUtil, UserRepository userRepository, com.bgroceries.mapping.service.AccountSessionService sessions) {
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
        this.sessions = sessions;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        if ("OPTIONS".equals(request.getMethod()) || "/api/auth/login".equals(request.getServletPath()) || "/health".equals(request.getServletPath())) {
            filterChain.doFilter(request, response);
            return;
        }
        final String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        final String jwt = authHeader.substring(7);
        if (jwt.trim().isEmpty() || "offline-demo-token".equalsIgnoreCase(jwt.trim()) || "null".equalsIgnoreCase(jwt.trim()) || "undefined".equalsIgnoreCase(jwt.trim())) {
            filterChain.doFilter(request, response);
            return;
        }
        try {
            final String username = jwtUtil.extractUsername(jwt);

            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                Optional<User> userOpt = userRepository.findByUsername(username);

                if (userOpt.isPresent() && userOpt.get().isActive() && jwtUtil.validateToken(jwt, username)) {
                    User user = userOpt.get();
                    String sessionId = jwtUtil.extractClaim(jwt, io.jsonwebtoken.Claims::getId);
                    if (!sessions.isActive(sessionId, user)) {
                        expired(response);
                        return;
                    }
                    request.setAttribute("accountSessionId", sessionId);
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            user,
                            null,
                            Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole()))
                    );
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        } catch (Exception ignored) {
            // Invalid token - continue filter chain unauthenticated
        }

        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            expired(response);
            return;
        }
        filterChain.doFilter(request, response);
    }

    private void expired(HttpServletResponse response) throws IOException {
        response.setStatus(401);
        response.setContentType("application/json");
        response.getWriter().write("{\"success\":false,\"message\":\"Session expired. Please sign in again.\"}");
    }
}
