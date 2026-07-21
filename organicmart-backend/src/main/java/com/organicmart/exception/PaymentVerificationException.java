package com.organicmart.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when Razorpay payment signature verification fails.
 *
 * <p>This indicates either a tampered payment callback or an incorrect
 * secret key configuration. Maps to HTTP 400 Bad Request.
 *
 * <p>On this exception, the order status must NOT be changed to CONFIRMED.
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class PaymentVerificationException extends RuntimeException {

    public PaymentVerificationException(String message) {
        super(message);
    }

    public PaymentVerificationException() {
        super("Payment signature verification failed. The payment could not be confirmed. "
                + "Please contact support if money was deducted.");
    }
}