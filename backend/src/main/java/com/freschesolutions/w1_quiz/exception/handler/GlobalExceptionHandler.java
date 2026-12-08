package com.freschesolutions.w1_quiz.exception.handler;

import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.method.ParameterValidationResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.freschesolutions.w1_quiz.exception.business.BusinessRuleException;
import com.freschesolutions.w1_quiz.exception.dto.ErrorMessageDto;
import com.freschesolutions.w1_quiz.exception.dto.ValidationErrorDto;
import com.freschesolutions.w1_quiz.exception.dto.ValidationErrorResponseDto;
import com.freschesolutions.w1_quiz.exception.util.ExceptionUtils;

/**
 * Global exception handler for the entire application.
 * Extends ResponseEntityExceptionHandler so that standard Spring MVC exceptions
 * (HttpRequestMethodNotSupportedException, HttpMediaTypeNotSupportedException, etc.)
 * are handled by the parent class with their proper HTTP status codes (405, 415, etc.).
 *
 * EXCEPTION HANDLING STRATEGY (matches the API contract in docs/api/common-components.yaml):
 * - Every input validation failure → HTTP 400 Bad Request with ValidationErrorResponseDto:
 *   MethodArgumentNotValidException (@Valid on a request body),
 *   ConstraintViolationException / HandlerMethodValidationException (constraints on path and query
 *   parameters of the generated @Validated API interfaces),
 *   TypeMismatchException (a parameter that cannot be converted, e.g. page=abc),
 *   MissingServletRequestParameterException (a required parameter is absent),
 *   HttpMessageNotReadableException (malformed or missing request body)
 * - BusinessRuleException → HTTP 422 Unprocessable Entity with ErrorMessageDto (business logic violations)
 * - All other exceptions → HTTP 500 Internal Server Error with ErrorMessageDto (genuine server failures)
 *
 * This allows the frontend to distinguish between user-fixable validation issues
 * and actual server crashes, providing appropriate user experience for each case.
 *
 * SECURITY: Stack traces are logged server-side but NEVER exposed in API responses
 * to prevent information leakage.
 *
 * This class is designed to be portable and can be reused in any Spring Boot project
 * by simply copying the entire exception package and provide the com.freschesolutions.w1_quiz value.
 *
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private static final String VALIDATION_FAILED_MESSAGE = "Backend DTO validation failed. Please check your request.";
    private static final String REQUEST_BODY_FIELD = "requestBody";
    private static final String CROSS_PARAMETER_FIELD = "parameters";
    private static final String UNKNOWN = "unknown";

    /**
     * Handles validation exceptions thrown when @Valid annotation fails on a request body.
     * Transforms field-level validation errors into a structured response.
     *
     * This method overrides the parent class's handleMethodArgumentNotValid to provide
     * custom validation error response format.
     *
     * @param exception The validation exception containing field errors
     * @param headers The HTTP headers
     * @param status The HTTP status
     * @param request The web request that caused the exception
     * @return ResponseEntity containing ValidationErrorResponseDto with HTTP 400 status
     */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        if (logger.isDebugEnabled()) {
            logger.debug("Validation errors: {}", exception.getBindingResult().getFieldErrors());
        }

        List<ValidationErrorDto> validationErrors = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> new ValidationErrorDto(error.getField(), error.getDefaultMessage()))
                .toList();

        return validationFailure(validationErrors, request);
    }

    /**
     * Handles Bean Validation failures on path and query parameters of the generated API
     * interfaces, which are annotated with @Validated: a constraint such as @Min or @Pattern
     * on a parameter throws ConstraintViolationException from the method validation proxy.
     * Without this handler the violation would fall through to the 500 catch-all although the
     * API contract declares it as a 400.
     *
     * @param exception The exception carrying one violation per failing parameter
     * @param request The web request that caused the exception
     * @return ResponseEntity containing ValidationErrorResponseDto with HTTP 400 status
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Object> handleConstraintViolation(
            ConstraintViolationException exception, WebRequest request) {
        List<ValidationErrorDto> validationErrors = exception.getConstraintViolations().stream()
                .map(violation -> new ValidationErrorDto(leafNodeName(violation), violation.getMessage()))
                .toList();

        return validationFailure(validationErrors, request);
    }

    /**
     * Handles the same parameter constraint failures when Spring MVC applies method validation
     * itself (controllers without the @Validated proxy) instead of raising ConstraintViolationException.
     *
     * @param exception The exception grouping the violations per method parameter
     * @param headers The HTTP headers
     * @param status The HTTP status
     * @param request The web request that caused the exception
     * @return ResponseEntity containing ValidationErrorResponseDto with HTTP 400 status
     */
    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(
            HandlerMethodValidationException exception,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {
        List<ValidationErrorDto> validationErrors = new ArrayList<>();
        for (ParameterValidationResult result : exception.getParameterValidationResults()) {
            String parameterName = result.getMethodParameter().getParameterName();
            String field = parameterName != null
                    ? parameterName
                    : "arg" + result.getMethodParameter().getParameterIndex();
            for (MessageSourceResolvable error : result.getResolvableErrors()) {
                validationErrors.add(new ValidationErrorDto(field, error.getDefaultMessage()));
            }
        }
        for (MessageSourceResolvable error : exception.getCrossParameterValidationResults()) {
            validationErrors.add(new ValidationErrorDto(CROSS_PARAMETER_FIELD, error.getDefaultMessage()));
        }

        return validationFailure(validationErrors, request);
    }

    /**
     * Handles a path or query parameter that cannot be converted to the declared type
     * (for example page=abc for an Integer parameter).
     *
     * @param exception The conversion failure
     * @param headers The HTTP headers
     * @param status The HTTP status
     * @param request The web request that caused the exception
     * @return ResponseEntity containing ValidationErrorResponseDto with HTTP 400 status
     */
    @Override
    protected ResponseEntity<Object> handleTypeMismatch(
            TypeMismatchException exception, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String field = exception instanceof MethodArgumentTypeMismatchException argumentMismatch
                ? argumentMismatch.getName()
                : exception.getPropertyName();
        String message = "The value '" + exception.getValue() + "' is not valid.";

        return validationFailure(List.of(new ValidationErrorDto(field != null ? field : UNKNOWN, message)), request);
    }

    /**
     * Handles a required query parameter that is absent from the request.
     *
     * @param exception The exception naming the missing parameter
     * @param headers The HTTP headers
     * @param status The HTTP status
     * @param request The web request that caused the exception
     * @return ResponseEntity containing ValidationErrorResponseDto with HTTP 400 status
     */
    @Override
    protected ResponseEntity<Object> handleMissingServletRequestParameter(
            MissingServletRequestParameterException exception,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {
        String message = "The " + exception.getParameterName() + " parameter is required.";

        return validationFailure(List.of(new ValidationErrorDto(exception.getParameterName(), message)), request);
    }

    /**
     * Handles a request body that is missing, malformed or that cannot be deserialized into the DTO.
     *
     * @param exception The deserialization failure
     * @param headers The HTTP headers
     * @param status The HTTP status
     * @param request The web request that caused the exception
     * @return ResponseEntity containing ValidationErrorResponseDto with HTTP 400 status
     */
    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException exception, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String message = "The request body is missing or malformed: " + ExceptionUtils.getRootCauseMessage(exception);

        return validationFailure(List.of(new ValidationErrorDto(REQUEST_BODY_FIELD, message)), request);
    }

    /**
     * Handles business rule violations (domain logic, workflow constraints, etc.).
     * Transforms business validation errors into a structured response.
     *
     * @param exception The business rule exception that was thrown
     * @param request The web request that caused the exception
     * @return ResponseEntity containing the ErrorMessageDto with HTTP 422 status
     */
    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<ErrorMessageDto> handleBusinessRuleException(
            BusinessRuleException exception, WebRequest request) {
        // Log business rule violation
        String path = extractPath(request);
        String method = extractMethod(request);
        logger.warn("Business rule violation for request: {} {} - {}", method, path, exception.getMessage());

        // Build the error response DTO
        ErrorMessageDto errorResponse = ErrorMessageDto.createWithTimestamp(
                HttpStatus.UNPROCESSABLE_ENTITY.value(),
                exception.getMessage(),
                exception.getClass().getSimpleName(),
                ExceptionUtils.getRootCauseMessage(exception),
                path,
                method);

        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(errorResponse);
    }

    /**
     * Handles ALL other exceptions thrown in the application.
     * This is the catch-all handler for genuine server errors and unexpected failures.
     * NOTE: This handler now only fires for actual server errors since business exceptions
     * are handled by the specific handlers above.
     *
     * @param exception The exception that was thrown
     * @param request The web request that caused the exception
     * @return ResponseEntity containing the ErrorMessageDto with HTTP 500 status
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorMessageDto> handleUnhandledExceptions(Exception exception, WebRequest request) {

        // Log the full stack trace for debugging (server-side only)
        logException(exception, request);

        // Extract request information
        String path = extractPath(request);
        String method = extractMethod(request);

        // Build the error response DTO (without stack trace for security)
        ErrorMessageDto errorResponse = ErrorMessageDto.createWithTimestamp(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                ExceptionUtils.getSafeMessage(exception),
                ExceptionUtils.getRootCauseClassName(exception),
                ExceptionUtils.getRootCauseMessage(exception),
                path,
                method);

        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Builds the HTTP 400 response shared by every input validation failure: the contract's
     * ValidationErrorResponse schema, implemented by ValidationErrorResponseDto.
     *
     * @param validationErrors One entry per failing field or parameter
     * @param request The web request that caused the failure
     * @return ResponseEntity containing ValidationErrorResponseDto with HTTP 400 status
     */
    private ResponseEntity<Object> validationFailure(List<ValidationErrorDto> validationErrors, WebRequest request) {
        String path = extractPath(request);
        String method = extractMethod(request);
        logger.warn("Validation failed for request: {} {} - {}", method, path, validationErrors);

        ValidationErrorResponseDto response = ValidationErrorResponseDto.createWithTimestamp(
                HttpStatus.BAD_REQUEST.value(), VALIDATION_FAILED_MESSAGE, path, method, validationErrors);

        return ResponseEntity.badRequest().body(response);
    }

    /**
     * Returns the parameter (or property) name a constraint violation refers to. The property path
     * of a method validation violation is "methodName.parameterName"; only the last node is meaningful
     * to the caller.
     *
     * @param violation The constraint violation
     * @return The last node of the violation's property path
     */
    private static String leafNodeName(ConstraintViolation<?> violation) {
        String leaf = UNKNOWN;
        for (Path.Node node : violation.getPropertyPath()) {
            if (node.getName() != null) {
                leaf = node.getName();
            }
        }
        return leaf;
    }

    /**
     * Logs the exception with full stack trace for server-side debugging.
     * This method ensures that all exception details are captured in the logs
     * while keeping them hidden from the API response.
     *
     * @param exception The exception to log
     * @param request The web request that caused the exception
     */
    private void logException(Exception exception, WebRequest request) {
        String path = extractPath(request);
        String method = extractMethod(request);
        String stackTrace = ExceptionUtils.getStackTraceAsString(exception);

        logger.error("=== GLOBAL EXCEPTION HANDLER ===");
        logger.error("Request: {} {}", method, path);
        logger.error("Exception Type: {}", exception.getClass().getName());
        logger.error("Exception Message: {}", exception.getMessage());
        logger.error("Root Cause: {}", ExceptionUtils.getRootCauseClassName(exception));
        logger.error("Root Cause Message: {}", ExceptionUtils.getRootCauseMessage(exception));
        logger.error("Full Stack Trace:\n{}", stackTrace);
        logger.error("=================================");
    }

    /**
     * Extracts the request path from the WebRequest.
     *
     * @param request The web request
     * @return The request path or "unknown" if it cannot be determined
     */
    private String extractPath(WebRequest request) {
        try {
            if (request instanceof ServletWebRequest) {
                HttpServletRequest servletRequest = ((ServletWebRequest) request).getRequest();
                return servletRequest.getRequestURI();
            }
            return UNKNOWN;
        } catch (Exception e) {
            logger.warn("Could not extract path from request: {}", e.getMessage());
            return UNKNOWN;
        }
    }

    /**
     * Extracts the HTTP method from the WebRequest.
     *
     * @param request The web request
     * @return The HTTP method or "unknown" if it cannot be determined
     */
    private String extractMethod(WebRequest request) {
        try {
            if (request instanceof ServletWebRequest) {
                HttpServletRequest servletRequest = ((ServletWebRequest) request).getRequest();
                return servletRequest.getMethod();
            }
            return UNKNOWN;
        } catch (Exception e) {
            logger.warn("Could not extract method from request: {}", e.getMessage());
            return UNKNOWN;
        }
    }
}
