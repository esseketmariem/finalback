package com.iset.gestion_projet.config;

import com.iset.gestion_projet.service.JwtService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthFilter.class);

    private final JwtService jwtService;

    // ✅ Skip JWT filter entirely for WebSocket handshake
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return request.getRequestURI().startsWith("/ws-chat");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        final String method = request.getMethod();
        final String uri    = request.getRequestURI();
        final String authHeader = request.getHeader("Authorization");

        log.debug("→ Incoming request: {} {}", method, uri);
        log.debug("→ Authorization header: {}", authHeader);

        // No token → pass through (Spring Security will block protected routes)
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.debug("→ No Bearer token found, skipping JWT filter");
            filterChain.doFilter(request, response);
            return;
        }

        final String token = authHeader.substring(7);

        try {
            if (jwtService.isTokenValid(token)) {
                String email = jwtService.extractEmail(token);
                String role  = jwtService.extractRole(token);

                if (role == null) {
                    log.warn("❌ JWT token has no role claim | email={}", email);
                    response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token missing role claim");
                    return;
                }

                String authority = role.startsWith("ROLE_") ? role : "ROLE_" + role;

                log.debug("✅ JWT valid | email={} | authority={}", email, authority);

                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                email,
                                null,
                                List.of(new SimpleGrantedAuthority(authority))
                        );

                SecurityContextHolder.getContext().setAuthentication(authToken);

            } else {
                log.warn("❌ JWT token is invalid | uri={}", uri);
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid or expired token");
                return;
            }

        } catch (Exception e) {
            log.error("❌ JWT processing error | uri={} | error={}", uri, e.getMessage());
            SecurityContextHolder.clearContext();
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token error: " + e.getMessage());
            return;
        }

        filterChain.doFilter(request, response);
    }
}