package com.organicmart.enums;

/**
 * Status of a Request For Quotation.
 *
 * <p>OPEN      — Active. Sellers can submit quotations.
 * <p>CLOSED    — Deadline passed or buyer accepted a quotation.
 * <p>CANCELLED — Buyer cancelled before any acceptance.
 */
public enum RfqStatus {
    OPEN,
    CLOSED,
    CANCELLED
}