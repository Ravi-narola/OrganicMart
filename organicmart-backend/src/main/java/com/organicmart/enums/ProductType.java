package com.organicmart.enums;

/**
 * Allowed non-perishable organic product types.
 *
 * <p>This allowlist is enforced at the service layer. No fresh vegetables,
 * fresh fruits, dairy, or frozen foods are permitted on OrganicMart.
 */
public enum ProductType {
    WHEAT,
    RICE,
    PULSES,
    FLOUR,
    HONEY,
    OILS,
    SEEDS,
    DRY_FRUITS,
    SPICES,
    HERBAL_PRODUCTS
}