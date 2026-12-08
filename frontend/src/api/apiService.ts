import axios, { AxiosRequestConfig, AxiosResponse, InternalAxiosRequestConfig, AxiosError } from 'axios';
import { config } from '../constants/config';
// The two framework error shapes every program contract declares (docs/api/common-components.yaml:
// ValidationErrorResponse for 400, ErrorMessageDto for 422/500). The contract-generated clients
// import the very same types through their program's types barrel, so the interceptor and the
// generated API surface agree by construction.
import { ErrorMessageDto } from '../types/common/ErrorMessageDto';
import { ValidationErrorResponseDto } from '../types/common/ValidationErrorResponseDto';

// Create axios instance with default config
const apiClient = axios.create({
  // Contract-generated service urls already include the API base path (/api/v1/<program>).
  baseURL: config.BACKEND_URL,
  // The backend uses HTTP-session-scoped state (e.g., @SessionScope Synon array beans), so the
  // session cookie must be sent and stored across requests. Without this, the browser silently
  // drops the Set-Cookie response header and never sends it back — since BACKEND_URL is a
  // different origin than the frontend dev server, every request would otherwise land in a brand
  // new, empty backend session.
  withCredentials: true,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Add request interceptor to include auth header
apiClient.interceptors.request.use((config: InternalAxiosRequestConfig) => {
  const token = localStorage.getItem('authToken');
  if (token) {
    config.headers.Authorization = `Basic ${token}`;
  }
  return config;
});

/**
 * Global error handler functions that will be set by the ErrorProvider
 * This allows the apiService to show errors without directly importing the context
 */
let globalErrorHandler: ((error: ErrorMessageDto) => void) | null = null;
let globalValidationErrorHandler: ((error: ValidationErrorResponseDto) => void) | null = null;

/**
 * Set the global error handler function
 * This should be called once when the app initializes with the ErrorProvider
 * @param handler - The error handler function from ErrorContext
 */
export const setGlobalErrorHandler = (handler: (error: ErrorMessageDto) => void) => {
  globalErrorHandler = handler;
};

/**
 * Set the global validation error handler function
 * This should be called once when the app initializes with the ErrorProvider
 * @param handler - The validation error handler function from ErrorContext
 */
export const setGlobalValidationErrorHandler = (handler: (error: ValidationErrorResponseDto) => void) => {
  globalValidationErrorHandler = handler;
};

/**
 * Add response interceptor to handle errors globally
 * Intercepts all non-2xx responses and transforms them into ErrorMessageDto
 */
apiClient.interceptors.response.use(
  // Success handler - pass through 2xx responses unchanged
  (response: AxiosResponse) => {
    return response;
  },

  // Error handler - transform non-2xx responses
  (error: AxiosError<ErrorMessageDto | ValidationErrorResponseDto>) => {
    // Log the raw error for debugging
    console.error('API Error intercepted:', error);

    if (error.response) {
      // The server responded with an error status (4xx, 5xx)

      if (error.response.data && typeof error.response.data === 'object' && 'statusCode' in error.response.data) {
        // Check if this is a validation error response (has validationErrors array)
        const responseData = error.response.data as any;
        
        if ('validationErrors' in responseData && Array.isArray(responseData.validationErrors)) {
          // This is a validation error response
          const validationErrorDto: ValidationErrorResponseDto = responseData as ValidationErrorResponseDto;
          
          // Show the validation error dialog using the global handler if available
          if (globalValidationErrorHandler) {
            globalValidationErrorHandler(validationErrorDto);
          } else {
            // Fallback: log error if no global handler is set
            console.error('No global validation error handler set. Error:', validationErrorDto);
          }
          
          // Reject the promise so individual catch blocks can still handle if needed
          return Promise.reject(validationErrorDto);
        } else {
          // This is a regular error response
          const errorDto: ErrorMessageDto = error.response.data as ErrorMessageDto;
          
          // Show the error dialog using the global handler if available
          if (globalErrorHandler) {
            globalErrorHandler(errorDto);
          } else {
            // Fallback: log error if no global handler is set
            console.error('No global error handler set. Error:', errorDto);
          }
          
          // Reject the promise so individual catch blocks can still handle if needed
          return Promise.reject(errorDto);
        }
      } else {
        // Backend returned an error but not in the expected format
        // Create a standardized error object
        const errorDto: ErrorMessageDto = {
          statusCode: error.response.status,
          message: error.response.statusText || 'An error occurred',
          cause: error.name,
          causeMessage: error.message,
          timestamp: new Date().toISOString(),
          path: error.config?.url,
          method: error.config?.method?.toUpperCase()
        };
        
        // Show the error dialog using the global handler if available
        if (globalErrorHandler) {
          globalErrorHandler(errorDto);
        } else {
          // Fallback: log error if no global handler is set
          console.error('No global error handler set. Error:', errorDto);
        }
        
        // Reject the promise so individual catch blocks can still handle if needed
        return Promise.reject(errorDto);
      }
    } else if (error.request) {
      // The request was made but no response was received
      // This usually means network error or server is down
      const errorDto: ErrorMessageDto = {
        statusCode: 0,
        message: 'Unable to connect to the server. Please check your network connection.',
        cause: 'NetworkError',
        causeMessage: 'No response received from server',
        timestamp: new Date().toISOString(),
        path: error.config?.url,
        method: error.config?.method?.toUpperCase()
      };
      
      // Show the error dialog using the global handler if available
      if (globalErrorHandler) {
        globalErrorHandler(errorDto);
      } else {
        // Fallback: log error if no global handler is set
        console.error('No global error handler set. Error:', errorDto);
      }
      
      // Reject the promise so individual catch blocks can still handle if needed
      return Promise.reject(errorDto);
    } else {
      // Something happened in setting up the request
      const errorDto: ErrorMessageDto = {
        statusCode: 0,
        message: error.message || 'An unexpected error occurred',
        cause: error.name || 'UnknownError',
        causeMessage: error.message,
        timestamp: new Date().toISOString(),
        path: error.config?.url,
        method: error.config?.method?.toUpperCase()
      };
      
      // Show the error dialog using the global handler if available
      if (globalErrorHandler) {
        globalErrorHandler(errorDto);
      } else {
        // Fallback: log error if no global handler is set
        console.error('No global error handler set. Error:', errorDto);
      }
      
      // Reject the promise so individual catch blocks can still handle if needed
      return Promise.reject(errorDto);
    }
  }
);

// Generic API service methods
export const apiService = {
  get: <T>(url: string, config?: AxiosRequestConfig): Promise<AxiosResponse<T>> =>
    apiClient.get<T>(url, config),
  
  post: <T>(url: string, data?: unknown, config?: AxiosRequestConfig): Promise<AxiosResponse<T>> =>
    apiClient.post<T>(url, data, config),
  
  put: <T>(url: string, data?: unknown, config?: AxiosRequestConfig): Promise<AxiosResponse<T>> =>
    apiClient.put<T>(url, data, config),
  
  delete: <T>(url: string, config?: AxiosRequestConfig): Promise<AxiosResponse<T>> =>
    apiClient.delete<T>(url, config),
};
