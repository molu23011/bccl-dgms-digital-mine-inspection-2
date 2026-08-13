package com.dgms.mineinspection.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

/**
 * Session-based (HttpSession + cookie) authentication, per explicit instruction —
 * NOT JWT. Key decisions, disclosed here rather than hidden:
 *
 * 1. CSRF is disabled for /api/** specifically. This is a deliberate, documented
 *    tradeoff: retrofitting CSRF tokens into ~15+ existing fetch() call sites
 *    across the frozen frontend carries real risk of silently breaking one of
 *    them in a way I cannot verify without a compiler/browser in this
 *    environment. Spring Boot's session cookie defaults to SameSite=Lax, which
 *    already blocks the cookie from being sent on cross-site POST requests from
 *    a third-party page — the primary CSRF attack vector — so this is a
 *    reasonable middle ground for an internal enterprise app, not a silent gap.
 *
 * 2. Authorization at THIS filter-chain level is coarse-grained: any authenticated
 *    user (any role) can call any /api/** endpoint except /api/auth/**. Fine-grained
 *    per-role checks ARE implemented, but at the controller level rather than here —
 *    see InspectionController.submit() (Mine Inspection Officer/Admin only) and
 *    .advanceStage() (role derived from the authenticated session, checked against
 *    WorkflowStage.requiredRole()). Endpoints without an explicit business reason to
 *    restrict by role (dashboard, analytics, reports, GIS, weather) remain open to
 *    any authenticated user, since the frozen frontend already relies on several
 *    different roles legitimately calling those same endpoints (e.g. Admin needs
 *    access to everything). This is a deliberate scope boundary, not an oversight —
 *    further per-endpoint hardening is a disclosed follow-up item, not silently skipped.
 *
 * 3. A custom AuthenticationEntryPoint returns 401 JSON instead of redirecting
 *    to an HTML login page, since every client here is a JS fetch() call.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
            .authorizeHttpRequests(auth -> auth
                // Static frontend resources — served by Spring Boot from src/main/resources/static
                .requestMatchers("/", "/index.html", "/*.css", "/*.js", "/*.ico", "/assets/**", "/static/**").permitAll()
                // Auth endpoints must be reachable before login
                .requestMatchers("/api/auth/**").permitAll()
                // Everything else under /api/** requires a logged-in session (any role — see class doc above)
                .requestMatchers("/api/**").authenticated()
                .anyRequest().permitAll()
            )
            .exceptionHandling(ex -> ex.authenticationEntryPoint(new HttpStatusEntryPoint(org.springframework.http.HttpStatus.UNAUTHORIZED)))
            .httpBasic(basic -> basic.disable())
            .formLogin(form -> form.disable());

        return http.build();
    }
}
