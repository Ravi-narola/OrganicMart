package com.organicmart.enums;

/**
 * Status of a buyer-filed report against a seller.
 *
 * <p>PENDING  — Received, queued for admin review.
 * <p>REVIEWED — Admin has investigated.
 * <p>RESOLVED — Action taken (seller suspended, listing removed, or report dismissed).
 */
public enum ReportStatus {
    PENDING,
    REVIEWED,
    RESOLVED
}