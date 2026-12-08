package com.freschesolutions.w1_quiz.converter.db;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class IntegerConverterTest {
    private IntegerConverter converter;

    @BeforeEach
    void setUp() {
        converter = new IntegerConverter();
    }

    @Test
    void testConvertToDatabaseColumn_WithValue() {
        Integer value = 12345;
        Integer result = converter.convertToDatabaseColumn(value);
        assertEquals(value, result);
    }

    @Test
    void testConvertToDatabaseColumn_WithNull() {
        Integer result = converter.convertToDatabaseColumn(null);
        assertEquals(0, result);
    }

    @Test
    void testConvertToEntityAttribute_WithValue() {
        Integer value = 67890;
        Integer result = converter.convertToEntityAttribute(value);
        assertEquals(value, result);
    }

    @Test
    void testConvertToEntityAttribute_WithNull() {
        Integer result = converter.convertToEntityAttribute(null);
        assertNull(result);
    }

    @Test
    void testConvertToEntityAttribute_WithZero() {
        Integer zero = 0;
        Integer result = converter.convertToEntityAttribute(zero);
        assertEquals(zero, result);
    }

    @Test
    void testRoundTrip() {
        Integer original = 999999;
        Integer dbValue = converter.convertToDatabaseColumn(original);
        Integer converted = converter.convertToEntityAttribute(dbValue);
        assertEquals(original, converted);
    }

    @Test
    void testNegativeValue() {
        Integer negative = -12345;
        Integer dbValue = converter.convertToDatabaseColumn(negative);
        Integer converted = converter.convertToEntityAttribute(dbValue);
        assertEquals(negative, converted);
    }

    @Test
    void testMaxAndMinValues() {
        // Test max value
        Integer maxValue = Integer.MAX_VALUE;
        Integer dbMax = converter.convertToDatabaseColumn(maxValue);
        Integer convertedMax = converter.convertToEntityAttribute(dbMax);
        assertEquals(maxValue, convertedMax);

        // Test min value
        Integer minValue = Integer.MIN_VALUE;
        Integer dbMin = converter.convertToDatabaseColumn(minValue);
        Integer convertedMin = converter.convertToEntityAttribute(dbMin);
        assertEquals(minValue, convertedMin);
    }
}
