package com.freschesolutions.w1_quiz.converter.db;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Year;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class Integer2DigitToYearConverterTest {
    private Integer2DigitToYearConverter converter;

    @BeforeEach
    void setUp() {
        converter = new Integer2DigitToYearConverter();
    }

    @Test
    void testConversionBothDirections() {
        // Test converting Year to Integer (2-digit) and back
        Year originalYear = Year.of(2023);

        // Convert to database format (2-digit year)
        Integer dbValue = converter.convertToDatabaseColumn(originalYear);
        assertEquals(23, dbValue);

        // Convert back to entity
        Year convertedYear = converter.convertToEntityAttribute(dbValue);
        assertEquals(originalYear, convertedYear);
    }

    @Test
    void testNullHandling() {
        // Test null input - now returns default values for RPG compatibility
        assertEquals(0, converter.convertToDatabaseColumn(null));
        assertEquals(Year.of(1), converter.convertToEntityAttribute(null));
        assertEquals(Year.of(1), converter.convertToEntityAttribute(0));
    }
}
