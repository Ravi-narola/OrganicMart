package com.organicmart.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Type-safe binding for {@code app.jwt.*} configuration properties.
 *
 * <p>Properties:
 * <pre>
 * app:
 *   jwt:
 *     secret: &lt;base64 HS512 key — min 64 bytes&gt;
 *     access-token-expiry-ms: 86400000    # 24 hours
 *     refresh-token-expiry-ms: 604800000  # 7 days
 * </pre>
 */
@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "app.jwt")
public class JwtConfig {

    /** HMAC-SHA512 secret key, Base64-encoded. Minimum 64 bytes (512 bits). */
    private String secret;

    /** Access token TTL in milliseconds. Default: 86400000 (24 hours). */
    private long accessTokenExpiryMs = 86_400_000L;

    /** Refresh token TTL in milliseconds. Default: 604800000 (7 days). */
    private long refreshTokenExpiryMs = 604_800_000L;
}