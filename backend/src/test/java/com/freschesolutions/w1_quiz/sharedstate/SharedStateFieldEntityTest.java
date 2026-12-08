package com.freschesolutions.w1_quiz.sharedstate;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.freschesolutions.w1_quiz.entity.sharedstate.SharedStateEntity;
import com.freschesolutions.w1_quiz.entity.sharedstate.SharedStateFieldEntity;

@DisplayName("SharedStateFieldEntity Tests")
class SharedStateFieldEntityTest {

    private SharedStateFieldEntity field;

    @BeforeEach
    void setUp() {
        field = new SharedStateFieldEntity();
    }

    @Test
    @DisplayName("Should create empty field")
    void shouldCreateEmptyField() {
        assertNotNull(field);
        assertNull(field.getFieldName());
        assertNull(field.getFieldValue());
    }

    // -----------------------
    // Update Logic
    // -----------------------

    @Test
    @DisplayName("Should update field value and track user/timestamp")
    void shouldUpdateFieldValue() {
        field.updateValue("NewValue", "TESTUSER");

        assertEquals("NewValue", field.getFieldValue());
        assertEquals("TESTUSER", field.getLastModifiedUser());
        assertNotNull(field.getLastModified());
    }

    @Test
    @DisplayName("Should update value multiple times and refresh metadata")
    void shouldUpdateValueMultipleTimes() throws InterruptedException {
        field.updateValue("Value1", "USER1");
        LocalDateTime first = field.getLastModified();

        Thread.sleep(5); // ensure different timestamp

        field.updateValue("Value2", "USER2");

        assertEquals("Value2", field.getFieldValue());
        assertEquals("USER2", field.getLastModifiedUser());
        assertTrue(field.getLastModified().isAfter(first));
    }

    // -----------------------
    // Handling null & empty values
    // -----------------------

    @Test
    @DisplayName("Should allow null value")
    void shouldHandleNullValue() {
        field.setFieldValue(null);
        assertNull(field.getFieldValue());
    }

    @Test
    @DisplayName("Should allow empty string value")
    void shouldHandleEmptyValue() {
        field.setFieldValue("");
        assertEquals("", field.getFieldValue());
    }

    // -----------------------
    // Relationship with SharedState
    // -----------------------

    @Test
    @DisplayName("Should set and get SharedState reference")
    void shouldSetAndGetSharedState() {
        SharedStateEntity sharedState = new SharedStateEntity();
        sharedState.setName("TESTDA");

        field.setSharedState(sharedState);

        assertNotNull(field.getSharedState());
        assertEquals("TESTDA", field.getSharedState().getName());
    }
}
