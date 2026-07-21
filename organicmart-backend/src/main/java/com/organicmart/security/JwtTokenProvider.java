package com.organicmart.security;

import com.organicmart.enums.Role;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT token provider using JJWT 0.12.x.
 *
 * <p>Responsible for:
 * <ul>
 *   <li>Generating signed access tokens (24h) and refresh tokens (7d)</li>
 *   <li>Validating token signatures and expiry</li>
 *   <li>Extracting claims: userId, mobile, role</li>
 * </ul>
 *
 * <p>Algorithm: HMAC-SHA512 (HS512) — strong enough for production,
 * no asymmetric key management overhead.
 *
 * <p>Token structure:
 * <pre>
 * Header: { alg: HS512, typ: JWT }
 * Payload: {
 *   sub: "42",             ← user ID (used by UserDetailsService for lookup)
 *   mobile: "+919876543210",
 *   role: "BUYER",
 *   type: "ACCESS|REFRESH",
 *   iat: ...,
 *   exp: ...
 * }
 * </pre>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtTokenProvider {

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.access-token-expiry-ms}")
    private long accessTokenExpiryMs;

    @Value("${app.jwt.refresh-token-expiry-ms}")
    private long refreshTokenExpiryMs;

    private static final String CLAIM_MOBILE  = "mobile";
    private static final String CLAIM_ROLE    = "role";
    private static final String CLAIM_TYPE    = "type";
    private static final String TYPE_ACCESS   = "ACCESS";
    private static final String TYPE_REFRESH  = "REFRESH";

    // ── Token Generation ──────────────────────────────────────────────────────

    /**
     * Generates a signed JWT access token for the given user.
     *
     * @param userId       database PK of the authenticated user
     * @param mobileNumber user's mobile number
     * @param role         user's role (ADMIN / SELLER / BUYER)
     * @return signed JWT string
     */
    public String generateAccessToken(Long userId, String mobileNumber, Role role) {
        return buildToken(userId, mobileNumber, role, TYPE_ACCESS, accessTokenExpiryMs);
    }

    /**
     * Generates a signed JWT refresh token.
     * The raw token is returned; the caller should hash and persist it via
     * RefreshTokenService for rotation and revocation support.
     *
     * @param userId       database PK
     * @param mobileNumber user's mobile number
     * @param role         user's role
     * @return signed JWT string
     */
    public String generateRefreshToken(Long userId, String mobileNumber, Role role) {
        return buildToken(userId, mobileNumber, role, TYPE_REFRESH, refreshTokenExpiryMs);
    }

    private String buildToken(Long userId, String mobileNumber, Role role,
                              String tokenType, long expiryMs) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expiryMs);

        Map<String, Object> extraClaims = new HashMap<>();
        extraClaims.put(CLAIM_MOBILE, mobileNumber);
        extraClaims.put(CLAIM_ROLE, role.name());
        extraClaims.put(CLAIM_TYPE, tokenType);

        return Jwts.builder()
                .subject(String.valueOf(userId))   // sub = user ID
                .claims(extraClaims)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(getSigningKey(), Jwts.SIG.HS512)
                .compact();
    }

    // ── Token Validation ──────────────────────────────────────────────────────

    /**
     * Validates a JWT token's signature and expiry.
     *
     * @param token raw JWT string
     * @return {@code true} if valid, {@code false} otherwise
     */
    public boolean validateToken(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (SignatureException ex) {
            log.warn("JWT signature validation failed: {}", ex.getMessage());
        } catch (MalformedJwtException ex) {
            log.warn("Malformed JWT token: {}", ex.getMessage());
        } catch (ExpiredJwtException ex) {
            log.debug("JWT token expired: {}", ex.getMessage());
        } catch (UnsupportedJwtException ex) {
            log.warn("Unsupported JWT token: {}", ex.getMessage());
        } catch (IllegalArgumentException ex) {
            log.warn("JWT claims string is empty: {}", ex.getMessage());
        }
        return false;
    }

    /**
     * Validates that the token is a refresh token (not an access token).
     * Prevents access tokens from being used on the /refresh endpoint.
     */
    public boolean isRefreshToken(String token) {
        try {
            String type = (String) parseClaims(token).get(CLAIM_TYPE);
            return TYPE_REFRESH.equals(type);
        } catch (JwtException ex) {
            return false;
        }
    }

    // ── Claims Extraction ─────────────────────────────────────────────────────

    /**
     * Extracts the user ID from the JWT subject claim.
     *
     * @param token validated JWT string
     * @return user database PK
     */
    public Long getUserIdFromToken(String token) {
        return Long.parseLong(parseClaims(token).getSubject());
    }

    /**
     * Extracts the mobile number from the JWT claims.
     *
     * @param token validated JWT string
     * @return mobile number string
     */
    public String getMobileFromToken(String token) {
        return (String) parseClaims(token).get(CLAIM_MOBILE);
    }

    /**
     * Extracts the {@link Role} from JWT claims.
     *
     * @param token validated JWT string
     * @return the user's {@link Role}
     */
    public Role getRoleFromToken(String token) {
        String roleStr = (String) parseClaims(token).get(CLAIM_ROLE);
        return Role.valueOf(roleStr);
    }

    /**
     * Returns the token expiry as a {@link Date}.
     * Used to set refresh token expiry when persisting to DB.
     *
     * @param token validated JWT string
     * @return expiry date
     */
    public Date getExpiryFromToken(String token) {
        return parseClaims(token).getExpiration();
    }

    // ── Internal helpers ──────────────────────────────────────────────────────

    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Derives the {@link SecretKey} from the Base64-encoded secret.
     * The secret MUST be at least 64 bytes (512 bits) for HS512.
     * Validated at startup — the app will fail-fast if too short.
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}