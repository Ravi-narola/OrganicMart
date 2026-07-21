package com.organicmart.enums;

/**
 * Razorpay payment record states.
 *
 * <p>INITIATED — Backend created a Razorpay order; awaiting client payment.
 * <p>SUCCESS   — HMAC signature verified; payment confirmed.
 * <p>FAILED    — Payment attempt failed (card declined, timeout, etc.).
 * <p>REFUNDED  — Razorpay refund completed.
 */
public enum PaymentStatus {
    INITIATED,
    SUCCESS,
    FAILED,
    REFUNDED
}