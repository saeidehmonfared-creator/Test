package com.freschesolutions.w1_quiz.converter.db;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ShortConverterTest {
    private ShortConverter converter;

    @BeforeEach
    void setUp() {
        converter = new ShortConverter();
    }

    @Test
    void testConvertToDatabaseColumn_WithValue() {
        Short value = (short) 12345;
        Short result = converter.convertToDatabaseColumn(value);
        assertEquals(value, result);
    }

    @Test
    void testConvertToDatabaseColumn_WithNull() {
        Short result = converter.convertToDatabaseColumn(null);
        assertEquals((short) 0, result);
    }

    @Test
    void testConvertToEntityAttribute_WithValue() {
        Short value = (short) 6789;
        Short result = converter.convertToEntityAttribute(value);
        assertEquals(value, result);
    }

    @Test
    void testConvertToEntityAttribute_WithNull() {
        Short result = converter.convertToEntityAttribute(null);
        assertNull(result);
    }

    @Test
    void testConvertToEntityAttribute_WithZero() {
        Short zero = (short) 0;
        Short result = converter.convertToEntityAttribute(zero);
        assertEquals(zero, result);
    }

    @Test
    void testRoundTrip() {
        Short original = (short) 9999;
        Short dbValue = converter.convertToDatabaseColumn(original);
        Short converted = converter.convertToEntityAttribute(dbValue);
        assertEquals(original, converted);
    }

    @Test
    void testNegativeValue() {
        Short negative = (short) -12345;
        Short dbValue = converter.convertToDatabaseColumn(negative);
        Short converted = converter.convertToEntityAttribute(dbValue);
        assertEquals(negative, converted);
    }

    @Test
    void testMaxAndMinValues() {
        // Test max value
        Short maxValue = Short.MAX_VALUE;
        Short dbMax = converter.convertToDatabaseColumn(maxValue);
        Short convertedMax = converter.convertToEntityAttribute(dbMax);
        assertEquals(maxValue, convertedMax);

        // Test min value
        Short minValue = Short.MIN_VALUE;
        Short dbMin = converter.convertToDatabaseColumn(minValue);
        Short convertedMin = converter.convertToEntityAttribute(dbMin);
        assertEquals(minValue, convertedMin);
    }

    @Test
    void testSmallValues() {
        // Test very small positive value
        Short smallPositive = (short) 1;
        Short dbSmallPos = converter.convertToDatabaseColumn(smallPositive);
        Short convertedSmallPos = converter.convertToEntityAttribute(dbSmallPos);
        assertEquals(smallPositive, convertedSmallPos);

        // Test very small negative value
        Short smallNegative = (short) -1;
        Short dbSmallNeg = converter.convertToDatabaseColumn(smallNegative);
        Short convertedSmallNeg = converter.convertToEntityAttribute(dbSmallNeg);
        assertEquals(smallNegative, convertedSmallNeg);
    }

    @Test
    void testTypicalValues() {
        // Test typical positive value
        Short typical = (short) 100;
        Short dbTypical = converter.convertToDatabaseColumn(typical);
        Short convertedTypical = converter.convertToEntityAttribute(dbTypical);
        assertEquals(typical, convertedTypical);

        // Test typical negative value
        Short typicalNeg = (short) -100;
        Short dbTypicalNeg = converter.convertToDatabaseColumn(typicalNeg);
        Short convertedTypicalNeg = converter.convertToEntityAttribute(dbTypicalNeg);
        assertEquals(typicalNeg, convertedTypicalNeg);
    }
}
