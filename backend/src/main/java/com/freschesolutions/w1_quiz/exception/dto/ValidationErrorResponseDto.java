package com.freschesolutions.w1_quiz.exception.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object representing the response body returned when a request fails validation
 *
 * <p>All fields are serialised as JSON. Fields that are {@code null} are omitted from the response
 * thanks to {@code @JsonInclude(NON_NULL)}, keeping the payload lean when optional context (e.g.
 * {@code path} or {@code method}) is unavailable.
 *
 * <p><b>Typical HTTP response (400 Bad Request):</b>
 * <pre>{@code
 * {
 *   "statusCode": 400,
 *   "message": "Validation failed for 2 field(s)",
 *   "timestamp": "2026-03-11T14:00:00.000",
 *   "path": "/api/v1/orders",
 *   "method": "POST",
 *   "validationErrors": [
 *     { "field": "customerName", "message": "must not be blank" },
 *     { "field": "quantity",     "message": "must be greater than 0" }
 *   ]
 * }
 * }</pre>
 *
 * <p><b>Security note:</b> Stack traces are intentionally excluded from this response and are
 * logged server-side only, to avoid leaking internal implementation details to clients.
 *
 * @see ValidationErrorDto
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ValidationErrorResponseDto {

    /**
     * HTTP status code (typically 400 for validation errors)
     */
    @JsonProperty("statusCode")
    private Integer statusCode;

    /**
     * General error message
     */
    @JsonProperty("message")
    private String message;

    /**
     * Timestamp when the error occurred
     */
    @JsonProperty("timestamp")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
    private LocalDateTime timestamp;

    /**
     * The request path that caused the error
     */
    @JsonProperty("path")
    private String path;

    /**
     * The HTTP method used in the request
     */
    @JsonProperty("method")
    private String method;

    /**
     * List of field-level validation errors
     */
    @JsonProperty("validationErrors")
    private List<ValidationErrorDto> validationErrors;

    /**
     * Creates a ValidationErrorResponseDto with current timestamp
     *
     * @param statusCode HTTP status code
     * @param message General error message
     * @param path Request path
     * @param method HTTP method
     * @param validationErrors List of field validation errors
     * @return ValidationErrorResponseDto instance
     */
    public static ValidationErrorResponseDto createWithTimestamp(
            Integer statusCode, String message, String path, String method, List<ValidationErrorDto> validationErrors) {
        return ValidationErrorResponseDto.builder()
                .statusCode(statusCode)
                .message(message)
                .timestamp(LocalDateTime.now())
                .path(path)
                .method(method)
                .validationErrors(validationErrors)
                .build();
    }
}
