package com.freschesolutions.w1_quiz.exception.sharedstate;

import com.freschesolutions.w1_quiz.exception.business.BusinessRuleException;

/**
 * Exception thrown when a shared state is locked by another user or job.
 * A business condition the user can act on: GlobalExceptionHandler returns it as HTTP 422 (ErrorMessageDto).
 */
public class SharedStateLockedException extends BusinessRuleException {

    private static final long serialVersionUID = 1L;

    public SharedStateLockedException(String message) {
        super(message);
    }

    public SharedStateLockedException(String message, Throwable cause) {
        super(message, cause);
    }
}
