package com.freschesolutions.w1_quiz.converter.db;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BigDecimalConverterTest {
    private BigDecimalConverter converter;

    @BeforeEach
    void setUp() {
        converter = new BigDecimalConverter();
    }

    @Test
    void testConvertToDatabaseColumn_WithValue() {
        BigDecimal value = new BigDecimal("123.45");
        BigDecimal result = converter.convertToDatabaseColumn(value);
        assertEquals(value, result);
    }

    @Test
    void testConvertToDatabaseColumn_WithNull() {
        BigDecimal result = converter.convertToDatabaseColumn(null);
        assertEquals(BigDecimal.ZERO, result);
    }

    @Test
    void testConvertToEntityAttribute_WithValue() {
        BigDecimal value = new BigDecimal("456.78");
        BigDecimal result = converter.convertToEntityAttribute(value);
        assertEquals(value, result);
    }

    @Test
    void testConvertToEntityAttribute_WithNull() {
        BigDecimal result = converter.convertToEntityAttribute(null);
        assertNull(result);
    }

    @Test
    void testConvertToEntityAttribute_WithZero() {
        BigDecimal zero = BigDecimal.ZERO;
        BigDecimal result = converter.convertToEntityAttribute(zero);
        assertEquals(zero, result);
    }

    @Test
    void testRoundTrip() {
        BigDecimal original = new BigDecimal("999.999");
        BigDecimal dbValue = converter.convertToDatabaseColumn(original);
        BigDecimal converted = converter.convertToEntityAttribute(dbValue);
        assertEquals(original, converted);
    }
}
