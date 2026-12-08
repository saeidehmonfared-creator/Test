package com.freschesolutions.w1_quiz.exception.business;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception thrown when business rule validation fails.
 * Results in HTTP 422 Unprocessable Entity response.
 *
 * Use this for:
 * - Business logic violations (e.g., "Credit limit exceeded")
 * - Cross-field validation failures (e.g., "End date must be after start date")
 * - Domain-specific rules (e.g., "Cannot delete customer with active orders")
 * - Workflow state violations (e.g., "Cannot approve already processed order")
 */
@ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }

    public BusinessRuleException(String message, Throwable cause) {
        super(message, cause);
    }
}
