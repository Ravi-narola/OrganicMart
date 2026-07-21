package com.organicmart.enums;

/**
 * Per-line-item fulfilment status within an order.
 * Mirrors OrderStatus but applies at the item level so multi-seller
 * orders can track each seller's fulfilment independently.
 */
public enum ItemStatus {
    PENDING,
    CONFIRMED,
    PROCESSING,
    SHIPPED,
    DELIVERED,
    CANCELLED
}