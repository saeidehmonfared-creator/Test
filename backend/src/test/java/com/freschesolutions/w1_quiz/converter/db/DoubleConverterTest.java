package com.freschesolutions.w1_quiz.converter.db;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DoubleConverterTest {
    private DoubleConverter converter;

    @BeforeEach
    void setUp() {
        converter = new DoubleConverter();
    }

    @Test
    void testConvertToDatabaseColumn_WithValue() {
        Double value = 123.45;
        Double result = converter.convertToDatabaseColumn(value);
        assertEquals(value, result);
    }

    @Test
    void testConvertToDatabaseColumn_WithNull() {
        Double result = converter.convertToDatabaseColumn(null);
        assertEquals(0.0D, result);
    }

    @Test
    void testConvertToEntityAttribute_WithValue() {
        Double value = 456.78;
        Double result = converter.convertToEntityAttribute(value);
        assertEquals(value, result);
    }

    @Test
    void testConvertToEntityAttribute_WithNull() {
        Double result = converter.convertToEntityAttribute(null);
        assertNull(result);
    }

    @Test
    void testConvertToEntityAttribute_WithZero() {
        Double zero = 0.0;
        Double result = converter.convertToEntityAttribute(zero);
        assertEquals(zero, result);
    }

    @Test
    void testRoundTrip() {
        Double original = 999.999;
        Double dbValue = converter.convertToDatabaseColumn(original);
        Double converted = converter.convertToEntityAttribute(dbValue);
        assertEquals(original, converted);
    }

    @Test
    void testNegativeValue() {
        Double negative = -123.456;
        Double dbValue = converter.convertToDatabaseColumn(negative);
        Double converted = converter.convertToEntityAttribute(dbValue);
        assertEquals(negative, converted);
    }

    @Test
    void testSpecialValues() {
        // Test positive infinity
        Double posInf = Double.POSITIVE_INFINITY;
        Double dbPosInf = converter.convertToDatabaseColumn(posInf);
        Double convertedPosInf = converter.convertToEntityAttribute(dbPosInf);
        assertEquals(posInf, convertedPosInf);

        // Test negative infinity
        Double negInf = Double.NEGATIVE_INFINITY;
        Double dbNegInf = converter.convertToDatabaseColumn(negInf);
        Double convertedNegInf = converter.convertToEntityAttribute(dbNegInf);
        assertEquals(negInf, convertedNegInf);

        // Test NaN
        Double nan = Double.NaN;
        Double dbNan = converter.convertToDatabaseColumn(nan);
        Double convertedNan = converter.convertToEntityAttribute(dbNan);
        assertTrue(Double.isNaN(convertedNan));
    }
}
