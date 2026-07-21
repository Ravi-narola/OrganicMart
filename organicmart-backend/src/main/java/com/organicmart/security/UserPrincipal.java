package com.organicmart.security;

import com.organicmart.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Spring Security {@link UserDetails} implementation.
 *
 * <p>This is the principal object placed in the {@code SecurityContextHolder}
 * after successful JWT authentication. It is constructed by
 * {@link UserPrincipalDetailsService} during token validation and by the
 * auth service during OTP verification.
 *
 * <p>Contains the minimal identity data needed at the security layer —
 * full profile data (name, avatar, etc.) lives in the database and is
 * fetched per-request when needed via the respective services.
 */
@Getter
@Builder
@AllArgsConstructor
public class UserPrincipal implements UserDetails {

    /** Database PK of the user. Used in service layer to load full entity. */
    private final Long id;

    /** Mobile number — the username in our OTP-based auth system. */
    private final String mobileNumber;

    /** BCrypt hash — nullable for OTP-only accounts. */
    private final String passwordHash;

    /** Single role per user on OrganicMart. */
    private final Role role;

    /** Whether the user account is enabled (not suspended). */
    private final boolean active;

    // ── UserDetails contract ──────────────────────────────────────────────────

    /**
     * Returns Spring Security authorities. We prefix with {@code ROLE_} so
     * {@code @PreAuthorize("hasRole('ADMIN')")} works without extra config.
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    /**
     * Username in our system is the mobile number.
     * Spring Security uses this for the principal name.
     */
    @Override
    public String getUsername() {
        return mobileNumber;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return active;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return active;
    }
}