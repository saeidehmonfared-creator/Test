package com.freschesolutions.w1_quiz.exception.sharedstate;

/**
 * Exception thrown when a shared state field is not found.
 * Not mapped to a dedicated status by GlobalExceptionHandler: it surfaces as HTTP 500 (technical failure).
 */
public class SharedStateFieldNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Constructs a new SharedStateFieldNotFoundException with the specified detail message.
     *
     * @param message The detail message
     */
    public SharedStateFieldNotFoundException(String message) {
        super(message);
    }

    /**
     * Constructs a new SharedStateFieldNotFoundException with the specified detail message and cause.
     *
     * @param message The detail message
     * @param cause The cause
     */
    public SharedStateFieldNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
