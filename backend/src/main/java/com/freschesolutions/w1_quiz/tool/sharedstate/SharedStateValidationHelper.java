package com.freschesolutions.w1_quiz.tool.sharedstate;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

/**
 * Helper class for validating shared state parameters.
 * Provides common validation methods to avoid duplication across services.
 */
@Component
public class SharedStateValidationHelper {

    /**
     * Validate basic shared state parameters.
     *
     * @param name The name of the shared state
     * @param libraryName The library name of the shared state
     * @param userName The user name
     * @throws IllegalArgumentException if any parameter is invalid
     */
    public void validateBasicParameters(String name, String libraryName, String userName) {
        if (StringUtils.isBlank(name)) {
            throw new IllegalArgumentException("Shared state name cannot be empty");
        }

        if (StringUtils.isBlank(libraryName)) {
            throw new IllegalArgumentException("Library name cannot be empty");
        }

        if (StringUtils.isBlank(userName)) {
            throw new IllegalArgumentException("User name cannot be empty");
        }
    }

    /**
     * Validate shared state type.
     *
     * @param type The shared state type
     * @throws IllegalArgumentException if the type is invalid
     */
    public void validateType(String type) {
        if (StringUtils.isBlank(type)) {
            throw new IllegalArgumentException("Shared state type cannot be empty");
        }

        if (!SharedStateTypeHelper.TYPE_CHAR.equals(type)
                && !SharedStateTypeHelper.TYPE_DEC.equals(type)
                && !SharedStateTypeHelper.TYPE_LGL.equals(type)) {
            throw new IllegalArgumentException("Invalid shared state type: " + type);
        }
    }

    /**
     * Validate shared state length.
     *
     * @param length The length of the shared state
     * @throws IllegalArgumentException if the length is invalid
     */
    public void validateLength(Integer length) {
        if (length == null || length <= 0) {
            throw new IllegalArgumentException("Shared state length must be > 0");
        }
    }

    /**
     * Validate decimal positions for decimal shared states.
     *
     * @param decimals The number of decimal places
     * @throws IllegalArgumentException if the decimals parameter is invalid
     */
    public void validateDecimals(Integer decimals) {
        if (decimals == null || decimals < 0) {
            throw new IllegalArgumentException("Decimal positions must be >= 0 for *DEC type");
        }
    }

    /**
     * Validate logical shared state length.
     *
     * @param length The length of the shared state
     * @throws IllegalArgumentException if the length is not 1
     */
    public void validateLogicalLength(Integer length) {
        if (length != 1) {
            throw new IllegalArgumentException("Length must be 1 for *LGL type");
        }
    }

    /**
     * Validate field name.
     *
     * @param fieldName The name of the field
     * @throws IllegalArgumentException if the field name is invalid
     */
    public void validateFieldName(String fieldName) {
        if (StringUtils.isBlank(fieldName)) {
            throw new IllegalArgumentException("Field name cannot be empty");
        }
    }
}
