package com.organicmart.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * CORS Configuration.
 *
 * <p>Configured origins, methods, and headers are driven by
 * {@code app.cors.*} properties in {@code application.yml}.
 * In production, {@code CORS_ALLOWED_ORIGINS} env var restricts
 * to the deployed frontend domain only.
 *
 * <p>Important:
 * <ul>
 *   <li>{@code allowCredentials(true)} enables HTTP cookies (for
 *       refresh token cookie if implemented later).</li>
 *   <li>The {@code Authorization} header is explicitly exposed so
 *       the React frontend can read it for token renewal.</li>
 * </ul>
 */
@Configuration
public class CorsConfig {

    @Value("${app.cors.allowed-origins:http://localhost:3000}")
    private String allowedOrigins;

    @Value("${app.cors.allowed-methods:GET,POST,PUT,DELETE,OPTIONS,PATCH}")
    private String allowedMethods;

    @Value("${app.cors.max-age:3600}")
    private long maxAge;

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        // Parse comma-separated origins from config
        config.setAllowedOrigins(
                Arrays.stream(allowedOrigins.split(","))
                        .map(String::trim)
                        .toList()
        );

        // Parse comma-separated methods
        config.setAllowedMethods(
                Arrays.stream(allowedMethods.split(","))
                        .map(String::trim)
                        .toList()
        );

        // Allow common request headers
        config.setAllowedHeaders(List.of(
                "Authorization",
                "Content-Type",
                "Accept",
                "X-Requested-With",
                "Accept-Language",
                "Origin"
        ));

        // Expose headers the client may need to read
        config.setExposedHeaders(List.of(
                "Authorization",
                "X-Total-Count",    // used in paginated responses
                "Link"
        ));

        // Allow cookies (for future refresh token HTTP-only cookie)
        config.setAllowCredentials(true);

        // Cache preflight for 1 hour
        config.setMaxAge(maxAge);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        source.registerCorsConfiguration("/uploads/**", config);
        return source;
    }
}