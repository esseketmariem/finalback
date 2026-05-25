package com.iset.gestion_projet.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth

                        // ── 1. CORS preflight & error ────────────────────
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/error").permitAll()  // ← allows real errors to surface

                        // ── 2. Public endpoints ──────────────────────────
                        .requestMatchers(HttpMethod.POST, "/api/users/login").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/users/demande").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/register").permitAll()

                        // ── 2b. WebSocket handshake ──────────────────────
                        .requestMatchers("/ws-chat/**").permitAll()

                        // ── 3. Ticket sub-routes (specific first) ────────
                        .requestMatchers(HttpMethod.GET,  "/api/tickets/todo").hasAnyRole("ADMIN", "METIER", "BUSINESS_ANALYST")
                        .requestMatchers(HttpMethod.GET,  "/api/tickets/mes-tickets").hasAnyRole("ADMIN", "METIER", "BUSINESS_ANALYST")
                        .requestMatchers(HttpMethod.PUT,  "/api/tickets/*/start-analysis").hasAnyRole("ADMIN", "BUSINESS_ANALYST")
                        .requestMatchers(HttpMethod.PUT,  "/api/tickets/*/approve").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT,  "/api/tickets/*/reject").hasRole("ADMIN")

                        // ── 4. Ticket CRUD ───────────────────────────────
                        .requestMatchers(HttpMethod.GET,    "/api/tickets").hasAnyRole("ADMIN", "METIER", "BUSINESS_ANALYST")
                        .requestMatchers(HttpMethod.GET,    "/api/tickets/**").hasAnyRole("ADMIN", "METIER", "BUSINESS_ANALYST")
                        .requestMatchers(HttpMethod.POST,   "/api/tickets").hasAnyRole("ADMIN", "METIER")
                        .requestMatchers(HttpMethod.PUT,    "/api/tickets/**").hasAnyRole("ADMIN", "METIER")
                        .requestMatchers(HttpMethod.DELETE, "/api/tickets/**").hasAnyRole("ADMIN", "METIER")

                        // ── 5. User sub-routes (specific first) ──────────
                        .requestMatchers(HttpMethod.GET, "/api/users/demandes/en-attente").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/users/*/accepter").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/users/*/refuser").hasRole("ADMIN")

                        // ── 5b. Profile (own user) ────────────────────────
                        .requestMatchers(HttpMethod.GET,  "/api/users/me").authenticated()
                        .requestMatchers(HttpMethod.PUT,  "/api/users/me").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/users/me/change-password").authenticated()

                        // ── 6. User CRUD (admin only) ─────────────────────
                        .requestMatchers(HttpMethod.GET,    "/api/users").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET,    "/api/users/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST,   "/api/users").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT,    "/api/users/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/users/**").hasRole("ADMIN")

                        // ── 7. Business Analyst routes ───────────────────
                        .requestMatchers(HttpMethod.POST, "/api/ba/analyser").hasAnyRole("ADMIN", "BUSINESS_ANALYST")
                        .requestMatchers(HttpMethod.GET,  "/api/ba/analyser/**").hasAnyRole("ADMIN", "BUSINESS_ANALYST", "METIER")
                        .requestMatchers(HttpMethod.GET,  "/api/ba/sous-tickets/**").hasAnyRole("ADMIN", "BUSINESS_ANALYST", "METIER")

                        // ── 8. Sous-tickets & tâches ─────────────────────
                        .requestMatchers(HttpMethod.GET,    "/api/sous-tickets/**").hasAnyRole("ADMIN", "BUSINESS_ANALYST", "METIER")
                        .requestMatchers(HttpMethod.POST,   "/api/sous-tickets/**").hasAnyRole("ADMIN", "BUSINESS_ANALYST")
                        .requestMatchers(HttpMethod.PUT,    "/api/sous-tickets/**").hasAnyRole("ADMIN", "BUSINESS_ANALYST")
                        .requestMatchers(HttpMethod.DELETE, "/api/sous-tickets/**").hasAnyRole("ADMIN", "BUSINESS_ANALYST")

                        .requestMatchers(HttpMethod.GET,    "/api/taches/**").hasAnyRole("ADMIN", "BUSINESS_ANALYST", "METIER")
                        .requestMatchers(HttpMethod.POST,   "/api/taches/**").hasAnyRole("ADMIN", "BUSINESS_ANALYST")
                        .requestMatchers(HttpMethod.PUT,    "/api/taches/**").hasAnyRole("ADMIN", "BUSINESS_ANALYST")
                        .requestMatchers(HttpMethod.DELETE, "/api/taches/**").hasAnyRole("ADMIN", "BUSINESS_ANALYST")

                        // ── 9. Mantis integration ─────────────────────────
                        .requestMatchers(HttpMethod.POST, "/api/mantis/**").hasAnyRole("ADMIN", "BUSINESS_ANALYST")
                        .requestMatchers(HttpMethod.GET,  "/api/mantis/**").hasAnyRole("ADMIN", "BUSINESS_ANALYST", "METIER")

                        // ── 10. Commentaires ──────────────────────────────
                        .requestMatchers(HttpMethod.GET,    "/api/commentaires/**").hasAnyRole("ADMIN", "METIER", "BUSINESS_ANALYST")
                        .requestMatchers(HttpMethod.POST,   "/api/commentaires/**").hasAnyRole("ADMIN", "METIER", "BUSINESS_ANALYST")
                        .requestMatchers(HttpMethod.PUT,    "/api/commentaires/**").hasAnyRole("ADMIN", "METIER", "BUSINESS_ANALYST")
                        .requestMatchers(HttpMethod.DELETE, "/api/commentaires/**").hasAnyRole("ADMIN", "METIER", "BUSINESS_ANALYST")

                        // ── 11. Anything else needs authentication ─────────
                        .anyRequest().authenticated()
                )
                .sessionManagement(s -> s
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(List.of("http://localhost:*"));
        configuration.setAllowCredentials(true);
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setExposedHeaders(List.of("Authorization"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}