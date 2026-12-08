package com.freschesolutions.w1_quiz.converter.db;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class IntegerJulianToLocalDateConverterTest {
    private IntegerJulianToLocalDateConverter converter;

    @BeforeEach
    void setUp() {
        converter = new IntegerJulianToLocalDateConverter();
    }

    @Test
    void testConversionBothDirections() {
        // Test converting LocalDate to Julian date (Integer) and back
        LocalDate originalDate = LocalDate.of(2023, 12, 25);

        // Convert to Julian format
        Integer dbValue = converter.convertToDatabaseColumn(originalDate);
        assertEquals(23359, dbValue); // Julian date for 2023-12-25

        // Convert back to entity
        LocalDate convertedDate = converter.convertToEntityAttribute(dbValue);
        assertEquals(originalDate, convertedDate);
    }

    @Test
    void testNullHandling() {
        // Test null input - now returns default values for RPG compatibility
        assertEquals(0, converter.convertToDatabaseColumn(null));
        assertEquals(LocalDate.of(1, 1, 1), converter.convertToEntityAttribute(null));
        assertEquals(LocalDate.of(1, 1, 1), converter.convertToEntityAttribute(0));
    }
}
