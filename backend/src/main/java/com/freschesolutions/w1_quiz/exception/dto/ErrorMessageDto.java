package com.freschesolutions.w1_quiz.exception.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for error responses.
 * This DTO provides a standardized error response structure that is portable
 * and can be reused across different Spring Boot projects.
 *
 * For security reasons, stack traces are NOT included in the response
 * but are logged server-side for debugging purposes.
 *
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorMessageDto {

    /**
     * HTTP status code of the error response
     */
    @JsonProperty("statusCode")
    private Integer statusCode;

    /**
     * Main error message from the exception
     */
    @JsonProperty("message")
    private String message;

    /**
     * The root cause exception class name (e.g., "NullPointerException")
     * Provides insight into the actual error without exposing sensitive details
     */
    @JsonProperty("cause")
    private String cause;

    /**
     * The message from the root cause exception
     */
    @JsonProperty("causeMessage")
    private String causeMessage;

    /**
     * Timestamp when the error occurred
     */
    @JsonProperty("timestamp")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
    private LocalDateTime timestamp;

    /**
     * The request path that caused the error (optional but helpful for debugging)
     */
    @JsonProperty("path")
    private String path;

    /**
     * The HTTP method used in the request (optional but helpful for debugging)
     */
    @JsonProperty("method")
    private String method;

    /**
     * Creates an ErrorMessageDto with current timestamp
     *
     * @param statusCode HTTP status code
     * @param message Error message
     * @param cause Root cause class name
     * @param causeMessage Root cause message
     * @param path Request path
     * @param method HTTP method
     * @return ErrorMessageDto instance
     */
    public static ErrorMessageDto createWithTimestamp(
            Integer statusCode, String message, String cause, String causeMessage, String path, String method) {
        return ErrorMessageDto.builder()
                .statusCode(statusCode)
                .message(message)
                .cause(cause)
                .causeMessage(causeMessage)
                .timestamp(LocalDateTime.now())
                .path(path)
                .method(method)
                .build();
    }
}
