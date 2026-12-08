package com.freschesolutions.w1_quiz.util;

/**
 * Generic wrapper for validation results that can return either success data or business error information.
 * Used to distinguish between business validation failures (which should be displayed in specialized dialogs)
 * and technical errors (which should be handled by the global exception handler).
 *
 * This pattern allows services to return structured error information without throwing exceptions
 * for expected business rule violations.
 *
 * @param <T> The type of data returned (either success DTO or error DTO)
 */
public class ValidationResult<T> {
    private final boolean valid;
    private final T data;
    private final String resultType; // "success" or "error"

    private ValidationResult(boolean valid, T data, String resultType) {
        this.valid = valid;
        this.data = data;
        this.resultType = resultType;
    }

    /**
     * Creates a successful validation result.
     * Used when business validation passes and the operation can proceed.
     *
     * @param data The success data (typically a confirmation DTO)
     * @param <T> The type of the success data
     * @return A ValidationResult indicating success
     */
    public static <T> ValidationResult<T> success(T data) {
        return new ValidationResult<>(true, data, "success");
    }

    /**
     * Creates a business error validation result.
     * Used when business validation fails due to business rules (not technical errors).
     * The error DTO will be used to display specialized error dialogs in the frontend.
     *
     * @param errorDto The error data containing business error information
     * @param <T> The type of the error data
     * @return A ValidationResult indicating a business validation error
     */
    public static <T> ValidationResult<T> error(T errorDto) {
        return new ValidationResult<>(false, errorDto, "error");
    }

    /**
     * Checks if the validation was successful.
     *
     * @return true if validation passed, false if business validation failed
     */
    public boolean isValid() {
        return valid;
    }

    /**
     * Gets the result data (either success DTO or error DTO).
     *
     * @return The data associated with this result
     */
    public T getData() {
        return data;
    }

    /**
     * Gets the result type identifier.
     *
     * @return "success" for successful validation, "error" for business validation failures
     */
    public String getResultType() {
        return resultType;
    }

    /**
     * Checks if this result represents a business error.
     *
     * @return true if this is an error result, false if it's a success result
     */
    public boolean isError() {
        return !valid;
    }
}
