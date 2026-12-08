package com.freschesolutions.w1_quiz.exception.sharedstate;

/**
 * Exception thrown when a shared state is not found.
 * Not mapped to a dedicated status by GlobalExceptionHandler: it surfaces as HTTP 500 (technical failure).
 */
public class SharedStateNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public SharedStateNotFoundException(String message) {
        super(message);
    }

    public SharedStateNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
