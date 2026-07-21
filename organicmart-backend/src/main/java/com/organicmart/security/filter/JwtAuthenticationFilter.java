package com.organicmart.security.filter;

import com.organicmart.security.JwtTokenProvider;
import com.organicmart.security.UserPrincipalDetailsService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT Authentication Filter — runs once per HTTP request.
 *
 * <p>Processing logic:
 * <ol>
 *   <li>Extract Bearer token from the {@code Authorization} header.</li>
 *   <li>Validate the token signature and expiry via {@link JwtTokenProvider}.</li>
 *   <li>Load {@code UserDetails} from the database using the user ID claim.</li>
 *   <li>Populate {@link SecurityContextHolder} so downstream code can call
 *       {@code SecurityContextHolder.getContext().getAuthentication()}.</li>
 *   <li>Delegate to the next filter in the chain regardless of outcome
 *       (unauthenticated requests are rejected by {@code SecurityConfig} rules,
 *       not by this filter).</li>
 * </ol>
 *
 * <p>This filter extends {@link OncePerRequestFilter} which guarantees
 * single execution per request even in forward/include dispatch scenarios.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX        = "Bearer ";

    private final JwtTokenProvider          jwtTokenProvider;
    private final UserPrincipalDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        try {
            String jwt = extractJwtFromRequest(request);

            if (StringUtils.hasText(jwt) && jwtTokenProvider.validateToken(jwt)) {
                // Extract user ID from token subject claim
                Long userId = jwtTokenProvider.getUserIdFromToken(jwt);

                // Load UserDetails from DB (validates account is still active)
                UserDetails userDetails = userDetailsService.loadUserByUsername(
                        String.valueOf(userId)
                );

                // Build Spring Security authentication token
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,                       // credentials not needed post-auth
                                userDetails.getAuthorities()
                        );

                // Attach request details (IP, session) — useful for audit logs
                authentication.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                // Set authentication in the security context for this request
                SecurityContextHolder.getContext().setAuthentication(authentication);

                log.debug("Authenticated user ID: {} for URI: {}", userId, request.getRequestURI());
            }

        } catch (Exception ex) {
            // Log and continue — SecurityConfig will handle rejection of
            // unauthenticated requests to protected endpoints.
            log.error("Cannot set user authentication for request [{}]: {}",
                    request.getRequestURI(), ex.getMessage());
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Extracts the raw JWT token string from the Authorization header.
     * Returns {@code null} if the header is absent or not a Bearer token.
     */
    private String extractJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader(AUTHORIZATION_HEADER);
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith(BEARER_PREFIX)) {
            return bearerToken.substring(BEARER_PREFIX.length());
        }
        return null;
    }

    /**
     * Skip JWT processing for requests to static resources and public endpoints.
     * These are also permitted in SecurityConfig but this avoids unnecessary
     * processing overhead.
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        return path.startsWith("/api/v1/auth/")
                || path.startsWith("/uploads/")
                || path.equals("/actuator/health")
                || path.equals("/actuator/info")
                || path.startsWith("/swagger-ui")
                || path.startsWith("/api-docs");
    }
}