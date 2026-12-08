/**
 * Validation error DTO matching the backend validation error structure
 * Represents a single field validation error.
 */
export interface ValidationErrorDto {
    /**
     * The name of the field that failed validation
     */
    field: string;

    /**
     * The validation error message
     */
    message: string;
}
