package com.freschesolutions.w1_quiz.exception.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for validation error responses.
 * This DTO provides a standardized validation error response structure that is portable
 * and can be reused across different Spring Boot projects.
 *
 * Represents a single field validation error.
 * Contains the field name and validation error message.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidationErrorDto {

    /**
     * The name of the field that failed validation
     */
    @JsonProperty("field")
    private String field;

    /**
     * The validation error message
     */
    @JsonProperty("message")
    private String message;
}
