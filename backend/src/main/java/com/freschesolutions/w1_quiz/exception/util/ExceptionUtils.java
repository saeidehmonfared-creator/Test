package com.freschesolutions.w1_quiz.exception.util;

import java.io.PrintWriter;
import java.io.StringWriter;

/**
 * Utility class for exception handling operations.
 * Provides helper methods for extracting information from exceptions
 * in a safe and portable manner.
 *
 */
public final class ExceptionUtils {

    /**
     * Private constructor to prevent instantiation
     */
    private ExceptionUtils() {
        throw new UnsupportedOperationException("Utility class should not be instantiated");
    }

    /**
     * Extracts the complete stack trace from an exception as a string.
     * This is used for server-side logging only and should NOT be exposed
     * in API responses for security reasons.
     *
     * @param throwable The exception to extract stack trace from
     * @return The complete stack trace as a string
     */
    public static String getStackTraceAsString(Throwable throwable) {
        if (throwable == null) {
            return "No exception provided";
        }

        StringWriter stringWriter = new StringWriter();
        try (PrintWriter printWriter = new PrintWriter(stringWriter)) {
            throwable.printStackTrace(printWriter);
            return stringWriter.toString();
        }
    }

    /**
     * Finds the root cause of an exception by traversing the cause chain.
     *
     * @param throwable The exception to analyze
     * @return The root cause exception, or the original exception if no cause exists
     */
    public static Throwable getRootCause(Throwable throwable) {
        if (throwable == null) {
            return null;
        }

        Throwable rootCause = throwable;
        while (rootCause.getCause() != null && rootCause.getCause() != rootCause) {
            rootCause = rootCause.getCause();
        }
        return rootCause;
    }

    /**
     * Gets the simple class name of the root cause exception.
     * This provides insight into the error type without exposing package information.
     *
     * @param throwable The exception to analyze
     * @return The simple class name of the root cause
     */
    public static String getRootCauseClassName(Throwable throwable) {
        Throwable rootCause = getRootCause(throwable);
        return rootCause != null ? rootCause.getClass().getSimpleName() : "Unknown";
    }

    /**
     * Gets the message from the root cause exception.
     *
     * @param throwable The exception to analyze
     * @return The root cause message, or a default message if none exists
     */
    public static String getRootCauseMessage(Throwable throwable) {
        Throwable rootCause = getRootCause(throwable);
        if (rootCause == null) {
            return "No root cause found";
        }

        String message = rootCause.getMessage();
        return message != null ? message : "No message available";
    }

    /**
     * Safely extracts a message from an exception.
     * Falls back to the exception class name if no message is available.
     *
     * @param throwable The exception to get message from
     * @return A non-null message string
     */
    public static String getSafeMessage(Throwable throwable) {
        if (throwable == null) {
            return "Unknown error occurred";
        }

        String message = throwable.getMessage();
        if (message == null || message.trim().isEmpty()) {
            return throwable.getClass().getSimpleName() + " occurred";
        }

        return message;
    }
}
