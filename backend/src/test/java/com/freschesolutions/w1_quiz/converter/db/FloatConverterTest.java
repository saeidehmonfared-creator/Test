package com.freschesolutions.w1_quiz.converter.db;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FloatConverterTest {
    private FloatConverter converter;

    @BeforeEach
    void setUp() {
        converter = new FloatConverter();
    }

    @Test
    void testConvertToDatabaseColumn_WithValue() {
        Float value = 123.45F;
        Float result = converter.convertToDatabaseColumn(value);
        assertEquals(value, result);
    }

    @Test
    void testConvertToDatabaseColumn_WithNull() {
        Float result = converter.convertToDatabaseColumn(null);
        assertEquals(0.0F, result);
    }

    @Test
    void testConvertToEntityAttribute_WithValue() {
        Float value = 456.78F;
        Float result = converter.convertToEntityAttribute(value);
        assertEquals(value, result);
    }

    @Test
    void testConvertToEntityAttribute_WithNull() {
        Float result = converter.convertToEntityAttribute(null);
        assertNull(result);
    }

    @Test
    void testConvertToEntityAttribute_WithZero() {
        Float zero = 0.0F;
        Float result = converter.convertToEntityAttribute(zero);
        assertEquals(zero, result);
    }

    @Test
    void testRoundTrip() {
        Float original = 999.999F;
        Float dbValue = converter.convertToDatabaseColumn(original);
        Float converted = converter.convertToEntityAttribute(dbValue);
        assertEquals(original, converted);
    }

    @Test
    void testNegativeValue() {
        Float negative = -123.456F;
        Float dbValue = converter.convertToDatabaseColumn(negative);
        Float converted = converter.convertToEntityAttribute(dbValue);
        assertEquals(negative, converted);
    }

    @Test
    void testSpecialValues() {
        // Test positive infinity
        Float posInf = Float.POSITIVE_INFINITY;
        Float dbPosInf = converter.convertToDatabaseColumn(posInf);
        Float convertedPosInf = converter.convertToEntityAttribute(dbPosInf);
        assertEquals(posInf, convertedPosInf);

        // Test negative infinity
        Float negInf = Float.NEGATIVE_INFINITY;
        Float dbNegInf = converter.convertToDatabaseColumn(negInf);
        Float convertedNegInf = converter.convertToEntityAttribute(dbNegInf);
        assertEquals(negInf, convertedNegInf);

        // Test NaN
        Float nan = Float.NaN;
        Float dbNan = converter.convertToDatabaseColumn(nan);
        Float convertedNan = converter.convertToEntityAttribute(dbNan);
        assertTrue(Float.isNaN(convertedNan));
    }

    @Test
    void testMaxAndMinValues() {
        // Test max value
        Float maxValue = Float.MAX_VALUE;
        Float dbMax = converter.convertToDatabaseColumn(maxValue);
        Float convertedMax = converter.convertToEntityAttribute(dbMax);
        assertEquals(maxValue, convertedMax);

        // Test min value
        Float minValue = Float.MIN_VALUE;
        Float dbMin = converter.convertToDatabaseColumn(minValue);
        Float convertedMin = converter.convertToEntityAttribute(dbMin);
        assertEquals(minValue, convertedMin);
    }
}
