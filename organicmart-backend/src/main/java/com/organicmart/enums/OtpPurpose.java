package com.organicmart.enums;

/**
 * Reason an OTP was issued. Prevents cross-purpose OTP replay attacks
 * (e.g., a REGISTRATION OTP cannot be used for LOGIN).
 */
public enum OtpPurpose {
    /** First-time mobile number verification during registration. */
    REGISTRATION,
    /** Returning user login. */
    LOGIN,
    /** Future: password or mobile number reset. */
    RESET
}