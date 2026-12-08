package com.freschesolutions.w1_quiz.tool.sharedstate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data transfer object representing a field definition for multi-field shared states.
 * This class encapsulates the specification of a single field in a shared state.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SharedStateFieldDefinition {

    private String fieldName;
    private String fieldType;
    private Integer fieldLength;
    private Integer fieldDecimals;
    private Object value;
}
