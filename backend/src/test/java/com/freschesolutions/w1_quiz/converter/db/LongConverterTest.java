package com.freschesolutions.w1_quiz.converter.db;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LongConverterTest {
    private LongConverter converter;

    @BeforeEach
    void setUp() {
        converter = new LongConverter();
    }

    @Test
    void testConvertToDatabaseColumn_WithValue() {
        Long value = 1234567890L;
        Long result = converter.convertToDatabaseColumn(value);
        assertEquals(value, result);
    }

    @Test
    void testConvertToDatabaseColumn_WithNull() {
        Long result = converter.convertToDatabaseColumn(null);
        assertEquals(0L, result);
    }

    @Test
    void testConvertToEntityAttribute_WithValue() {
        Long value = 9876543210L;
        Long result = converter.convertToEntityAttribute(value);
        assertEquals(value, result);
    }

    @Test
    void testConvertToEntityAttribute_WithNull() {
        Long result = converter.convertToEntityAttribute(null);
        assertNull(result);
    }

    @Test
    void testConvertToEntityAttribute_WithZero() {
        Long zero = 0L;
        Long result = converter.convertToEntityAttribute(zero);
        assertEquals(zero, result);
    }

    @Test
    void testRoundTrip() {
        Long original = 999999999999L;
        Long dbValue = converter.convertToDatabaseColumn(original);
        Long converted = converter.convertToEntityAttribute(dbValue);
        assertEquals(original, converted);
    }

    @Test
    void testNegativeValue() {
        Long negative = -1234567890L;
        Long dbValue = converter.convertToDatabaseColumn(negative);
        Long converted = converter.convertToEntityAttribute(dbValue);
        assertEquals(negative, converted);
    }

    @Test
    void testMaxAndMinValues() {
        // Test max value
        Long maxValue = Long.MAX_VALUE;
        Long dbMax = converter.convertToDatabaseColumn(maxValue);
        Long convertedMax = converter.convertToEntityAttribute(dbMax);
        assertEquals(maxValue, convertedMax);

        // Test min value
        Long minValue = Long.MIN_VALUE;
        Long dbMin = converter.convertToDatabaseColumn(minValue);
        Long convertedMin = converter.convertToEntityAttribute(dbMin);
        assertEquals(minValue, convertedMin);
    }

    @Test
    void testSmallValues() {
        // Test very small positive value
        Long smallPositive = 1L;
        Long dbSmallPos = converter.convertToDatabaseColumn(smallPositive);
        Long convertedSmallPos = converter.convertToEntityAttribute(dbSmallPos);
        assertEquals(smallPositive, convertedSmallPos);

        // Test very small negative value
        Long smallNegative = -1L;
        Long dbSmallNeg = converter.convertToDatabaseColumn(smallNegative);
        Long convertedSmallNeg = converter.convertToEntityAttribute(dbSmallNeg);
        assertEquals(smallNegative, convertedSmallNeg);
    }
}
