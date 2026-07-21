package com.organicmart.enums;

/**
 * Status of a seller's quotation in response to an RFQ.
 *
 * <p>SUBMITTED — Seller submitted; awaiting buyer decision.
 * <p>ACCEPTED  — Buyer accepted this quotation. Triggers order creation.
 * <p>DECLINED  — Buyer chose a different seller's quotation.
 * <p>WITHDRAWN — Seller withdrew before buyer decision.
 */
public enum QuotationStatus {
    SUBMITTED,
    ACCEPTED,
    DECLINED,
    WITHDRAWN
}