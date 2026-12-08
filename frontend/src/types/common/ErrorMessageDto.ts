/**
 * Error message DTO matching the backend error response structure
 * This type represents the standardized error format returned by the backend
 * for all non-2xx HTTP responses
 */
export interface ErrorMessageDto {
    statusCode: number;
    message: string;
    cause?: string;
    causeMessage?: string;
    timestamp: string;
    path?: string;
    method?: string;
}
