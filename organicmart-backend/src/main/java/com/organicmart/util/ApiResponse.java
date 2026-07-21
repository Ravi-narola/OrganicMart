package com.organicmart.util;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

/**
 * Standard API success response envelope.
 *
 * <p>All controller endpoints return this wrapper (except error responses
 * which use RFC 7807 {@link org.springframework.http.ProblemDetail}).
 *
 * <p>Shape:
 * <pre>
 * {
 *   "success": true,
 *   "message": "Product created successfully",
 *   "data": { ... },
 *   "timestamp": "2024-01-15T10:30:00Z"
 * }
 * </pre>
 *
 * <p>When there is no data payload (e.g., delete operations), {@code data}
 * is omitted from the JSON output via {@code @JsonInclude(NON_NULL)}.
 *
 * @param <T> type of the response payload
 */
@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    private final boolean success;
    private final String message;
    private final T data;
    private final Instant timestamp;

    // ── Factory methods ───────────────────────────────────────────────────────

    public static <T> ApiResponse<T> success(T data, String message) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .timestamp(Instant.now())
                .build();
    }

    public static <T> ApiResponse<T> success(T data) {
        return success(data, "Success");
    }

    public static ApiResponse<Void> success(String message) {
        return ApiResponse.<Void>builder()
                .success(true)
                .message(message)
                .timestamp(Instant.now())
                .build();
    }
}