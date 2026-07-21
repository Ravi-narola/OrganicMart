package com.organicmart.exception;

import com.organicmart.util.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Global REST API Exception Handler.
 *
 * <p>Extends {@link ResponseEntityExceptionHandler} to override Spring MVC's
 * default exception handling, and adds handlers for all custom exceptions.
 *
 * <p>All error responses follow RFC 7807 "Problem Details for HTTP APIs":
 * <pre>
 * {
 *   "type":      "https://organicmart.in/errors/resource-not-found",
 *   "title":     "Resource Not Found",
 *   "status":    404,
 *   "detail":    "Product not found with id: 42",
 *   "instance":  "/api/v1/products/42",
 *   "timestamp": "2024-01-15T10:30:00Z"
 * }
 * </pre>
 *
 * <p>Validation errors additionally include a {@code "fieldErrors"} map:
 * <pre>
 * {
 *   "fieldErrors": {
 *     "mobileNumber": "must match '^[6-9]\\d{9}$'",
 *     "name": "must not be blank"
 *   }
 * }
 * </pre>
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final String ERROR_BASE_URL = "https://organicmart.in/errors/";

    // ── Custom Domain Exceptions ──────────────────────────────────────────────

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleResourceNotFound(
            ResourceNotFoundException ex, HttpServletRequest request) {
        log.debug("Resource not found: {}", ex.getMessage());
        return buildProblemDetail(HttpStatus.NOT_FOUND, "resource-not-found",
                "Resource Not Found", ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ProblemDetail> handleBadRequest(
            BadRequestException ex, HttpServletRequest request) {
        log.debug("Bad request: {}", ex.getMessage());
        return buildProblemDetail(HttpStatus.BAD_REQUEST, "bad-request",
                "Bad Request", ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ProblemDetail> handleUnauthorized(
            UnauthorizedException ex, HttpServletRequest request) {
        log.debug("Unauthorized: {}", ex.getMessage());
        return buildProblemDetail(HttpStatus.UNAUTHORIZED, "unauthorized",
                "Unauthorized", ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<ProblemDetail> handleForbidden(
            ForbiddenException ex, HttpServletRequest request) {
        log.debug("Forbidden: {}", ex.getMessage());
        return buildProblemDetail(HttpStatus.FORBIDDEN, "forbidden",
                "Forbidden", ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ProblemDetail> handleConflict(
            ConflictException ex, HttpServletRequest request) {
        log.debug("Conflict: {}", ex.getMessage());
        return buildProblemDetail(HttpStatus.CONFLICT, "conflict",
                "Conflict", ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(CertificateNotApprovedException.class)
    public ResponseEntity<ProblemDetail> handleCertificateNotApproved(
            CertificateNotApprovedException ex, HttpServletRequest request) {
        log.debug("Certificate not approved: {}", ex.getMessage());
        return buildProblemDetail(HttpStatus.FORBIDDEN, "certificate-not-approved",
                "Certificate Not Approved", ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(PaymentVerificationException.class)
    public ResponseEntity<ProblemDetail> handlePaymentVerification(
            PaymentVerificationException ex, HttpServletRequest request) {
        log.warn("Payment verification failed: {}", ex.getMessage());
        return buildProblemDetail(HttpStatus.BAD_REQUEST, "payment-verification-failed",
                "Payment Verification Failed", ex.getMessage(), request.getRequestURI());
    }

    // ── Spring Security Exceptions ────────────────────────────────────────────

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ProblemDetail> handleAccessDenied(
            AccessDeniedException ex, HttpServletRequest request) {
        return buildProblemDetail(HttpStatus.FORBIDDEN, "forbidden",
                "Access Denied",
                "You do not have permission to perform this action.",
                request.getRequestURI());
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ProblemDetail> handleBadCredentials(
            BadCredentialsException ex, HttpServletRequest request) {
        return buildProblemDetail(HttpStatus.UNAUTHORIZED, "unauthorized",
                "Invalid Credentials",
                "The provided credentials are incorrect.",
                request.getRequestURI());
    }

    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<ProblemDetail> handleDisabled(
            DisabledException ex, HttpServletRequest request) {
        return buildProblemDetail(HttpStatus.FORBIDDEN, "account-disabled",
                "Account Disabled",
                "Your account has been suspended. Please contact support.",
                request.getRequestURI());
    }

    // ── Validation Exceptions ─────────────────────────────────────────────────

    /**
     * Handles @Valid / @Validated failures on @RequestBody.
     * Returns field-level error details.
     */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        Map<String, String> fieldErrors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = error instanceof FieldError fe
                    ? fe.getField()
                    : error.getObjectName();
            String message = error.getDefaultMessage();
            fieldErrors.put(fieldName, message);
        });

        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problem.setType(URI.create(ERROR_BASE_URL + "validation-failed"));
        problem.setTitle("Validation Failed");
        problem.setDetail("One or more fields failed validation. See 'fieldErrors' for details.");
        problem.setProperty("fieldErrors", fieldErrors);
        problem.setProperty("timestamp", Instant.now());

        log.debug("Validation failed: {}", fieldErrors);
        return ResponseEntity.badRequest().body(problem);
    }

    /**
     * Handles @Validated constraint violations on method parameters (path vars, query params).
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ProblemDetail> handleConstraintViolation(
            ConstraintViolationException ex, HttpServletRequest request) {

        String detail = ex.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining("; "));

        return buildProblemDetail(HttpStatus.BAD_REQUEST, "validation-failed",
                "Constraint Violation", detail, request.getRequestURI());
    }

    /**
     * Handles type mismatch in path variables or query parameters
     * (e.g., string passed where Long expected).
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ProblemDetail> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        String detail = String.format(
                "Parameter '%s' should be of type '%s' but received: '%s'",
                ex.getName(),
                ex.getRequiredType() != null ? ex.getRequiredType().getSimpleName() : "unknown",
                ex.getValue());
        return buildProblemDetail(HttpStatus.BAD_REQUEST, "type-mismatch",
                "Type Mismatch", detail, request.getRequestURI());
    }

    /**
     * Handles missing required request parameters.
     */
    @Override
    protected ResponseEntity<Object> handleMissingServletRequestParameter(
            MissingServletRequestParameterException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {
        String detail = String.format("Required parameter '%s' of type '%s' is missing.",
                ex.getParameterName(), ex.getParameterType());
        ProblemDetail problem = buildProblemDetailObject(HttpStatus.BAD_REQUEST,
                "missing-parameter", "Missing Parameter", detail,
                ((jakarta.servlet.http.HttpServletRequest)
                        request.resolveReference("request")).getRequestURI());
        return ResponseEntity.badRequest().body(problem);
    }

    /**
     * Handles malformed or unreadable JSON request bodies.
     */
    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problem.setType(URI.create(ERROR_BASE_URL + "malformed-request"));
        problem.setTitle("Malformed Request");
        problem.setDetail("The request body could not be parsed. Please check the JSON format.");
        problem.setProperty("timestamp", Instant.now());
        return ResponseEntity.badRequest().body(problem);
    }

    // ── Infrastructure Exceptions ─────────────────────────────────────────────

    /**
     * Handles file upload size exceeded (> 5MB configured in application.yml).
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ProblemDetail> handleMaxUploadSize(
            MaxUploadSizeExceededException ex, HttpServletRequest request) {
        return buildProblemDetail(HttpStatus.PAYLOAD_TOO_LARGE, "file-too-large",
                "File Too Large",
                "The uploaded file exceeds the maximum allowed size of 5MB.",
                request.getRequestURI());
    }

    /**
     * Handles database unique constraint violations (e.g., duplicate mobile number).
     * Translates the cryptic SQL error into a user-friendly message.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemDetail> handleDataIntegrity(
            DataIntegrityViolationException ex, HttpServletRequest request) {
        log.warn("Data integrity violation at {}: {}", request.getRequestURI(), ex.getMessage());

        String detail = "A data conflict occurred. This may be a duplicate entry.";
        // Detect specific constraint names for friendlier messages
        if (ex.getMessage() != null) {
            if (ex.getMessage().contains("uq_users_mobile")) {
                detail = "A user with this mobile number already exists.";
            } else if (ex.getMessage().contains("uq_users_email")) {
                detail = "A user with this email address already exists.";
            } else if (ex.getMessage().contains("uq_wishlist_user_product")) {
                detail = "This product is already in your wishlist.";
            } else if (ex.getMessage().contains("uq_quotations_rfq_seller")) {
                detail = "You have already submitted a quotation for this RFQ.";
            }
        }

        return buildProblemDetail(HttpStatus.CONFLICT, "data-conflict",
                "Data Conflict", detail, request.getRequestURI());
    }

    /**
     * Catch-all handler for any unhandled exception.
     * Returns 500 Internal Server Error with a generic message.
     * Never leaks stack traces to the client.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleAllUncaughtExceptions(
            Exception ex, HttpServletRequest request) {
        log.error("Unhandled exception at {}: {}", request.getRequestURI(), ex.getMessage(), ex);
        return buildProblemDetail(HttpStatus.INTERNAL_SERVER_ERROR, "internal-server-error",
                "Internal Server Error",
                "An unexpected error occurred. Please try again later.",
                request.getRequestURI());
    }

    // ── Builder Helpers ───────────────────────────────────────────────────────

    private ResponseEntity<ProblemDetail> buildProblemDetail(
            HttpStatus status, String errorSlug,
            String title, String detail, String instance) {
        return ResponseEntity
                .status(status)
                .body(buildProblemDetailObject(status, errorSlug, title, detail, instance));
    }

    private ProblemDetail buildProblemDetailObject(
            HttpStatus status, String errorSlug,
            String title, String detail, String instance) {
        ProblemDetail problem = ProblemDetail.forStatus(status);
        problem.setType(URI.create(ERROR_BASE_URL + errorSlug));
        problem.setTitle(title);
        problem.setDetail(detail);
        problem.setInstance(URI.create(instance != null ? instance : "/"));
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }
}