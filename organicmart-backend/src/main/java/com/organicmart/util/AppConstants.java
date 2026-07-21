package com.organicmart.util;

/**
 * Application-wide constants.
 *
 * <p>Centralises all magic strings, default values, regex patterns, and
 * configuration keys that are referenced in multiple places.
 * Using constants here prevents typos and makes refactoring safe.
 */
public final class AppConstants {

    private AppConstants() {
        // Prevent instantiation
    }

    // ── Pagination ────────────────────────────────────────────────────────────

    public static final int DEFAULT_PAGE_NUMBER  = 0;
    public static final int DEFAULT_PAGE_SIZE    = 20;
    public static final int MAX_PAGE_SIZE        = 100;
    public static final String DEFAULT_SORT_BY   = "createdAt";
    public static final String DEFAULT_SORT_DIR  = "desc";

    // ── Regex Patterns ────────────────────────────────────────────────────────

    /** Indian mobile number: 10 digits starting with 6-9. */
    public static final String MOBILE_REGEX      = "^[6-9]\\d{9}$";

    /** GST Identification Number (India). */
    public static final String GSTIN_REGEX       = "^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z]{1}[1-9A-Z]{1}Z[0-9A-Z]{1}$";

    /** Pincode: exactly 6 digits. */
    public static final String PINCODE_REGEX     = "^[1-9][0-9]{5}$";

    /** Slug: lowercase alphanumeric with hyphens. */
    public static final String SLUG_REGEX        = "^[a-z0-9]+(?:-[a-z0-9]+)*$";

    // ── OTP ──────────────────────────────────────────────────────────────────

    public static final int OTP_LENGTH            = 6;
    public static final int OTP_EXPIRY_MINUTES    = 10;
    public static final int OTP_MAX_ATTEMPTS      = 3;

    // ── File Sizes ────────────────────────────────────────────────────────────

    public static final long MAX_FILE_SIZE_BYTES  = 5L * 1024 * 1024; // 5 MB

    // ── JWT ──────────────────────────────────────────────────────────────────

    public static final String JWT_CLAIM_ROLE     = "role";
    public static final String JWT_CLAIM_MOBILE   = "mobile";
    public static final String JWT_CLAIM_TYPE     = "type";
    public static final String JWT_TYPE_ACCESS    = "ACCESS";
    public static final String JWT_TYPE_REFRESH   = "REFRESH";

    // ── Certificate ──────────────────────────────────────────────────────────

    /** Days before expiry to send the seller a reminder notification. */
    public static final int CERT_EXPIRY_WARNING_DAYS = 30;

    // ── Order Number ─────────────────────────────────────────────────────────

    /** Prefix for human-readable order numbers. */
    public static final String ORDER_NUMBER_PREFIX = "OM";

    // ── Notification Types ────────────────────────────────────────────────────

    public static final String NOTIF_INQUIRY_REPLY     = "INQUIRY_REPLY";
    public static final String NOTIF_RFQ_UPDATE        = "RFQ_UPDATE";
    public static final String NOTIF_ORDER_UPDATE      = "ORDER_UPDATE";
    public static final String NOTIF_CERT_APPROVED     = "CERT_APPROVED";
    public static final String NOTIF_CERT_REJECTED     = "CERT_REJECTED";
    public static final String NOTIF_CERT_EXPIRY       = "CERT_EXPIRY";
    public static final String NOTIF_NEW_INQUIRY       = "NEW_INQUIRY";
    public static final String NOTIF_NEW_RFQ           = "NEW_RFQ";
    public static final String NOTIF_QUOTATION_ACCEPTED = "QUOTATION_ACCEPTED";
    public static final String NOTIF_NEW_REPORT        = "NEW_REPORT";
    public static final String NOTIF_SYSTEM_ALERT      = "SYSTEM_ALERT";

    // ── Reference Types (for Notification deep-linking) ───────────────────────

    public static final String REF_TYPE_ORDER     = "ORDER";
    public static final String REF_TYPE_INQUIRY   = "INQUIRY";
    public static final String REF_TYPE_RFQ       = "RFQ";
    public static final String REF_TYPE_QUOTATION = "QUOTATION";
    public static final String REF_TYPE_CERT      = "CERTIFICATE";
    public static final String REF_TYPE_PRODUCT   = "PRODUCT";
    public static final String REF_TYPE_REPORT    = "REPORT";

    // ── Audit Actions ─────────────────────────────────────────────────────────

    public static final String AUDIT_CERT_APPROVED   = "CERTIFICATE_APPROVED";
    public static final String AUDIT_CERT_REJECTED   = "CERTIFICATE_REJECTED";
    public static final String AUDIT_USER_SUSPENDED  = "USER_SUSPENDED";
    public static final String AUDIT_USER_ACTIVATED  = "USER_ACTIVATED";
    public static final String AUDIT_PRODUCT_REMOVED = "PRODUCT_REMOVED";
    public static final String AUDIT_REPORT_RESOLVED = "REPORT_RESOLVED";

    // ── Currency ─────────────────────────────────────────────────────────────

    public static final String CURRENCY_INR = "INR";

    // ── Language Codes ────────────────────────────────────────────────────────

    public static final String LANG_ENGLISH  = "en";
    public static final String LANG_HINDI    = "hi";
    public static final String LANG_GUJARATI = "gu";
}