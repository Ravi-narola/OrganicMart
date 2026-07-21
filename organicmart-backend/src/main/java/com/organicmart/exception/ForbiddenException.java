package com.organicmart.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when an authenticated user attempts an action they are not authorised for.
 * Maps to HTTP 403 Forbidden.
 *
 * <p>Example: a BUYER trying to update a product they didn't create,
 * or a SELLER trying to access another seller's analytics.
 */
@ResponseStatus(HttpStatus.FORBIDDEN)
public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }
}