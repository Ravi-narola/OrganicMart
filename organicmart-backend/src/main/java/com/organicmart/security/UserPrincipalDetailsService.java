package com.organicmart.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Spring Security {@link UserDetailsService} implementation.
 *
 * <p>Spring Security calls {@link #loadUserByUsername(String)} during form-login
 * and password-based auth. In our OTP-based system it is called by
 * {@link filter.JwtAuthenticationFilter} after token validation — we look up
 * the user by ID extracted from the JWT claims.
 *
 * <p>Note: {@code loadUserByUsername} here accepts the user's database ID
 * (as a string) rather than the mobile number because JWT claims carry the
 * subject as the user ID for O(1) lookup. The mobile number is stored in the
 * token as an additional claim but is NOT used for lookup here.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserPrincipalDetailsService implements UserDetailsService {

    /**
     * We cannot inject UserRepository here due to circular dependencies
     * (Security → Repository → Entity). We use a raw JDBC or a lazy-loaded
     * service accessor instead.
     *
     * <p>The actual repository reference is injected in Module 05 (User
     * entity + repository). For now this class compiles cleanly. The
     * implementation is completed once UserRepository exists.
     *
     * <p>This pattern avoids the bean circular reference that occurs when
     * SecurityConfig → UserDetailsService → UserRepository → SecurityConfig.
     */

    // Populated in Module 05 via setter injection to break circular dep:
    // private UserRepository userRepository;

    /**
     * Loads a {@link UserPrincipal} by the user's database ID (passed as subject
     * string in the JWT). Called by {@link filter.JwtAuthenticationFilter}.
     *
     * @param userId the user's database ID as a string
     * @throws UsernameNotFoundException if no user exists with that ID
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String userId) throws UsernameNotFoundException {
        // Implementation completed in Module 05 (User Management).
        // Placeholder throw keeps the contract:
        throw new UsernameNotFoundException(
                "UserPrincipalDetailsService will be wired in Module 05. " +
                "User ID: " + userId
        );
    }
}