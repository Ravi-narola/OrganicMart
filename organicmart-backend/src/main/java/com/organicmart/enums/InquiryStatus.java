package com.organicmart.enums;

/** Status of a buyer-to-seller inquiry thread. */
public enum InquiryStatus {
    /** Active — both parties can send messages. */
    OPEN,
    /** Resolved or abandoned — no further replies expected. */
    CLOSED
}