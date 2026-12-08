package com.freschesolutions.w1_quiz.converter.db;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigInteger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BigIntegerConverterTest {
    private BigIntegerConverter converter;

    @BeforeEach
    void setUp() {
        converter = new BigIntegerConverter();
    }

    @Test
    void testConvertToDatabaseColumn_WithValue() {
        BigInteger value = new BigInteger("123456789");
        BigInteger result = converter.convertToDatabaseColumn(value);
        assertEquals(value, result);
    }

    @Test
    void testConvertToDatabaseColumn_WithNull() {
        BigInteger result = converter.convertToDatabaseColumn(null);
        assertEquals(BigInteger.ZERO, result);
    }

    @Test
    void testConvertToEntityAttribute_WithValue() {
        BigInteger value = new BigInteger("987654321");
        BigInteger result = converter.convertToEntityAttribute(value);
        assertEquals(value, result);
    }

    @Test
    void testConvertToEntityAttribute_WithNull() {
        BigInteger result = converter.convertToEntityAttribute(null);
        assertNull(result);
    }

    @Test
    void testConvertToEntityAttribute_WithZero() {
        BigInteger zero = BigInteger.ZERO;
        BigInteger result = converter.convertToEntityAttribute(zero);
        assertEquals(zero, result);
    }

    @Test
    void testRoundTrip() {
        BigInteger original = new BigInteger("999999999999999999");
        BigInteger dbValue = converter.convertToDatabaseColumn(original);
        BigInteger converted = converter.convertToEntityAttribute(dbValue);
        assertEquals(original, converted);
    }

    @Test
    void testNegativeValue() {
        BigInteger negative = new BigInteger("-123456");
        BigInteger dbValue = converter.convertToDatabaseColumn(negative);
        BigInteger converted = converter.convertToEntityAttribute(dbValue);
        assertEquals(negative, converted);
    }
}
