package com.organicmart.config;

import com.organicmart.security.UserPrincipalDetailsService;
import com.organicmart.security.filter.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.time.Instant;

/**
 * Spring Security 6 Configuration.
 *
 * <p>Key design decisions:
 * <ul>
 *   <li>Stateless JWT — no server-side sessions ({@code STATELESS})</li>
 *   <li>CSRF disabled — not needed for stateless REST + JWT APIs</li>
 *   <li>Method-level security ({@code @PreAuthorize}) enabled</li>
 *   <li>JwtAuthenticationFilter runs before UsernamePasswordAuthenticationFilter</li>
 *   <li>Custom 401 and 403 JSON responses (no Spring's default HTML error pages)</li>
 * </ul>
 *
 * <p>Endpoint Authorization Matrix:
 * <pre>
 *  PUBLIC (no auth)    — /api/v1/auth/**, GET products, categories, sellers, search
 *  BUYER               — cart, checkout, orders, wishlist, inquiry (submit), rfq (submit), reviews
 *  SELLER              — products (CRUD), certificate upload, seller dashboard, inquiry (reply)
 *  ADMIN               — /api/v1/admin/**, user management, category management
 *  BUYER + SELLER      — notifications, profile
 * </pre>
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)  // enables @PreAuthorize, @PostAuthorize
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter    jwtAuthenticationFilter;
    private final UserPrincipalDetailsService userDetailsService;

    // ── Endpoints that require no authentication ─────────────────────────────

    private static final String[] PUBLIC_GET_ENDPOINTS = {
            "/api/v1/products/**",
            "/api/v1/categories/**",
            "/api/v1/search/**",
            "/api/v1/sellers/*/profile",
            "/api/v1/sellers/*/products",
            "/api/v1/reviews/products/**",
            "/uploads/**",                    // static file serving
            "/actuator/health",
            "/actuator/info",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/api-docs/**",
            "/v3/api-docs/**",
    };

    private static final String[] PUBLIC_POST_ENDPOINTS = {
            "/api/v1/auth/send-otp",
            "/api/v1/auth/verify-otp",
            "/api/v1/auth/register",
            "/api/v1/auth/refresh-token",
            "/api/v1/payments/webhook",       // Razorpay webhook (verified by signature)
    };

    // ── Security Filter Chain ─────────────────────────────────────────────────

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // ── Disable CSRF (stateless JWT API — no cookie sessions) ────────
            .csrf(AbstractHttpConfigurer::disable)

            // ── CORS — delegated to CorsConfig bean ─────────────────────────
            .cors(cors -> cors.configurationSource(
                    new CorsConfig().corsConfigurationSource()
            ))

            // ── Stateless session management ─────────────────────────────────
            .sessionManagement(session ->
                    session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            // ── Custom error responses ───────────────────────────────────────
            .exceptionHandling(ex -> ex
                    .authenticationEntryPoint(jwtAuthenticationEntryPoint())
                    .accessDeniedHandler(jwtAccessDeniedHandler())
            )

            // ── Authorization rules ──────────────────────────────────────────
            .authorizeHttpRequests(auth -> auth

                // Public GET endpoints (product browsing, search, docs)
                .requestMatchers(HttpMethod.GET, PUBLIC_GET_ENDPOINTS).permitAll()

                // Public POST endpoints (auth, webhook)
                .requestMatchers(HttpMethod.POST, PUBLIC_POST_ENDPOINTS).permitAll()

                // Auth logout
                .requestMatchers(HttpMethod.POST, "/api/v1/auth/logout").authenticated()

                // ── Admin-only endpoints ─────────────────────────────────────
                .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")

                // ── Seller-only endpoints ────────────────────────────────────
                .requestMatchers(HttpMethod.POST,   "/api/v1/products").hasRole("SELLER")
                .requestMatchers(HttpMethod.PUT,    "/api/v1/products/**").hasRole("SELLER")
                .requestMatchers(HttpMethod.DELETE, "/api/v1/products/**").hasRole("SELLER")
                .requestMatchers("/api/v1/seller/**").hasRole("SELLER")

                // ── Buyer-only endpoints ─────────────────────────────────────
                .requestMatchers("/api/v1/cart/**").hasRole("BUYER")
                .requestMatchers(HttpMethod.POST, "/api/v1/orders/checkout").hasRole("BUYER")

                // ── Buyer + Seller (authenticated users) ─────────────────────
                .requestMatchers("/api/v1/inquiries/**").hasAnyRole("BUYER", "SELLER")
                .requestMatchers("/api/v1/rfq/**").hasAnyRole("BUYER", "SELLER")
                .requestMatchers("/api/v1/wishlist/**").hasRole("BUYER")
                .requestMatchers("/api/v1/orders/**").authenticated()
                .requestMatchers("/api/v1/payments/**").authenticated()
                .requestMatchers("/api/v1/addresses/**").authenticated()
                .requestMatchers("/api/v1/users/**").authenticated()
                .requestMatchers("/api/v1/notifications/**").authenticated()
                .requestMatchers(HttpMethod.POST, "/api/v1/reviews/**").hasRole("BUYER")

                // Catch-all — deny anything not explicitly permitted
                .anyRequest().authenticated()
            )

            // ── Add JWT filter before username/password filter ────────────────
            .addFilterBefore(jwtAuthenticationFilter,
                    UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // ── Beans ─────────────────────────────────────────────────────────────────

    /**
     * BCrypt password encoder — work factor 12 (good balance of security/perf).
     * Used for admin seed account passwords; OTP flow doesn't use passwords.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    /**
     * Authentication provider wired to our UserDetailsService + BCrypt encoder.
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    /**
     * AuthenticationManager — used by AuthService for programmatic authentication.
     */
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    // ── Custom 401 / 403 JSON responses ──────────────────────────────────────

    /**
     * Returns a JSON 401 response when an unauthenticated request hits a
     * protected endpoint. Replaces Spring's default HTML 401 page.
     */
    @Bean
    public AuthenticationEntryPoint jwtAuthenticationEntryPoint() {
        return (request, response, authException) -> {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("""
                    {
                      "type": "https://organicmart.in/errors/unauthorized",
                      "title": "Unauthorized",
                      "status": 401,
                      "detail": "Authentication required. Please provide a valid Bearer token.",
                      "instance": "%s",
                      "timestamp": "%s"
                    }
                    """.formatted(request.getRequestURI(), Instant.now()));
        };
    }

    /**
     * Returns a JSON 403 response when an authenticated user tries to access
     * a resource they don't have permission for (wrong role).
     */
    @Bean
    public AccessDeniedHandler jwtAccessDeniedHandler() {
        return (request, response, accessDeniedException) -> {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("""
                    {
                      "type": "https://organicmart.in/errors/forbidden",
                      "title": "Forbidden",
                      "status": 403,
                      "detail": "You do not have permission to access this resource.",
                      "instance": "%s",
                      "timestamp": "%s"
                    }
                    """.formatted(request.getRequestURI(), Instant.now()));
        };
    }
}