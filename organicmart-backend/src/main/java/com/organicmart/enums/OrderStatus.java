package com.organicmart.enums;

/**
 * Order lifecycle states.
 *
 * <pre>
 *   PENDING → CONFIRMED → PROCESSING → SHIPPED → DELIVERED
 *                ↓
 *           CANCELLED
 *                ↓
 *        REFUND_PENDING → REFUNDED
 * </pre>
 */
public enum OrderStatus {
    /** Order placed, awaiting Razorpay payment confirmation. */
    PENDING,
    /** Payment verified by Razorpay signature check. */
    CONFIRMED,
    /** Seller has accepted and is preparing the order. */
    PROCESSING,
    /** Order dispatched — tracking info provided. */
    SHIPPED,
    /** Delivery confirmed. Review window opens. */
    DELIVERED,
    /** Cancelled before dispatch. */
    CANCELLED,
    /** Cancellation post-payment; refund initiated with Razorpay. */
    REFUND_PENDING,
    /** Razorpay refund completed. */
    REFUNDED
}