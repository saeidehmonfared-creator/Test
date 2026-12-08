import { ValidationErrorDto } from './ValidationErrorDto';

/**
 * Validation error response DTO matching the backend validation error response structure
 * This type represents the standardized validation error format returned by the backend
 * when request validation fails (typically HTTP 400)
 */
export interface ValidationErrorResponseDto {
    /**
     * HTTP status code (typically 400 for validation errors)
     */
    statusCode: number;

    /**
     * General error message
     */
    message: string;

    /**
     * Timestamp when the error occurred
     */
    timestamp: string;

    /**
     * The request path that caused the error
     */
    path?: string;

    /**
     * The HTTP method used in the request
     */
    method?: string;

    /**
     * List of field-level validation errors
     */
    validationErrors: ValidationErrorDto[];
}
