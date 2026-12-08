package com.freschesolutions.w1_quiz.converter.db;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BigDecimalHHMMSSToLocalTimeConverterTest {
    private BigDecimalHHMMSSToLocalTimeConverter converter;

    @BeforeEach
    void setUp() {
        converter = new BigDecimalHHMMSSToLocalTimeConverter();
    }

    @Test
    void testConversionBothDirections() {
        // Test converting LocalTime to BigDecimal and back
        LocalTime originalTime = LocalTime.of(14, 30, 45);

        // Convert to database format
        BigDecimal dbValue = converter.convertToDatabaseColumn(originalTime);
        assertEquals(new BigDecimal("143045"), dbValue);

        // Convert back to entity
        LocalTime convertedTime = converter.convertToEntityAttribute(dbValue);
        assertEquals(originalTime, convertedTime);
    }

    @Test
    void testNullHandling() {
        // Test null input - now returns default values for RPG compatibility
        assertEquals(BigDecimal.ZERO, converter.convertToDatabaseColumn(null));
        assertEquals(LocalTime.of(0, 0, 0), converter.convertToEntityAttribute(null));
        assertEquals(LocalTime.of(0, 0, 0), converter.convertToEntityAttribute(BigDecimal.ZERO));
    }
}
