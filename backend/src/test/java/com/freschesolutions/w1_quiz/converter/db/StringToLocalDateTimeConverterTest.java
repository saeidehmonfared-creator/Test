package com.freschesolutions.w1_quiz.converter.db;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StringToLocalDateTimeConverterTest {
    private StringToLocalDateTimeConverter converter;

    @BeforeEach
    void setUp() {
        converter = new StringToLocalDateTimeConverter();
    }

    @Test
    void testConversionBothDirections() {
        // Test converting LocalDateTime to String (YYYYMMDDHHMMSS) and back
        LocalDateTime originalDateTime = LocalDateTime.of(2023, 12, 25, 14, 30, 45);

        // Convert to database format (YYYYMMDDHHMMSS without separators)
        String dbValue = converter.convertToDatabaseColumn(originalDateTime);
        assertEquals("20231225143045000000", dbValue);

        // Convert back to entity
        LocalDateTime convertedDateTime = converter.convertToEntityAttribute(dbValue);
        assertEquals(originalDateTime, convertedDateTime);
    }

    @Test
    void testNullHandling() {
        // Test null input - now returns default values for RPG compatibility
        assertEquals("              ", converter.convertToDatabaseColumn(null));
        assertEquals(LocalDateTime.of(1, 1, 1, 0, 0, 0), converter.convertToEntityAttribute(null));
        assertEquals(LocalDateTime.of(1, 1, 1, 0, 0, 0), converter.convertToEntityAttribute(""));
    }
}
