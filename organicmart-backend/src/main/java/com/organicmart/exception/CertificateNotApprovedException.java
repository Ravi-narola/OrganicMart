package com.organicmart.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when a seller attempts to publish, edit, or activate a product
 * but their organic certificate is not in APPROVED status.
 *
 * <p>Maps to HTTP 403 Forbidden with a descriptive message explaining
 * the verification requirement.
 */
@ResponseStatus(HttpStatus.FORBIDDEN)
public class CertificateNotApprovedException extends RuntimeException {

    public CertificateNotApprovedException() {
        super("Your organic certificate must be approved by an admin before you can "
                + "publish or manage products. Please upload your certificate and "
                + "wait for verification.");
    }

    public CertificateNotApprovedException(String message) {
        super(message);
    }
}