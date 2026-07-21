package com.organicmart.enums;

/**
 * Lifecycle states for an organic certificate document.
 *
 * <ul>
 *   <li>PENDING  — Uploaded by seller, awaiting admin review.</li>
 *   <li>APPROVED — Admin verified. Seller may publish products.</li>
 *   <li>REJECTED — Admin rejected with reason. Seller must re-upload.</li>
 *   <li>EXPIRED  — Expiry date has passed. Set by scheduled job.</li>
 * </ul>
 */
public enum CertificateStatus {
    PENDING,
    APPROVED,
    REJECTED,
    EXPIRED
}