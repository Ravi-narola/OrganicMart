package com.organicmart.enums;

/**
 * Platform roles.
 *
 * <p>ADMIN  — Full platform control. Seeded at startup.
 * <p>SELLER — Organic seller. Must complete certificate verification before listing products.
 * <p>BUYER  — End consumer. Can browse, cart, checkout, raise inquiries and RFQs.
 */
public enum Role {
    ADMIN,
    SELLER,
    BUYER
}