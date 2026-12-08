package com.freschesolutions.w1_quiz.converter.db;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class IntegerHHMMSSToLocalTimeConverterTest {
    private IntegerHHMMSSToLocalTimeConverter converter;

    @BeforeEach
    void setUp() {
        converter = new IntegerHHMMSSToLocalTimeConverter();
    }

    @Test
    void testConversionBothDirections() {
        // Test converting LocalTime to Integer (HHMMSS) and back
        LocalTime originalTime = LocalTime.of(14, 30, 45);

        // Convert to database format (HHMMSS)
        Integer dbValue = converter.convertToDatabaseColumn(originalTime);
        assertEquals(143045, dbValue);

        // Convert back to entity
        LocalTime convertedTime = converter.convertToEntityAttribute(dbValue);
        assertEquals(originalTime, convertedTime);
    }

    @Test
    void testNullHandling() {
        // Test null input - now returns default values for RPG compatibility
        assertEquals(0, converter.convertToDatabaseColumn(null));
        assertEquals(LocalTime.of(0, 0, 0), converter.convertToEntityAttribute(null));
        assertEquals(LocalTime.of(0, 0, 0), converter.convertToEntityAttribute(0));
    }
}
