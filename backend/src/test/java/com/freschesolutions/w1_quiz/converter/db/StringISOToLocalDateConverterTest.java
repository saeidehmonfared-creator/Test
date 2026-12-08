package com.freschesolutions.w1_quiz.converter.db;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StringISOToLocalDateConverterTest {
    private StringISOToLocalDateConverter converter;

    @BeforeEach
    void setUp() {
        converter = new StringISOToLocalDateConverter();
    }

    @Test
    void testConversionBothDirections() {
        // Test converting LocalDate to String (ISO format: yyyy-MM-dd) and back
        LocalDate originalDate = LocalDate.of(2023, 12, 25);

        // Convert to database format (ISO format: yyyy-MM-dd)
        String dbValue = converter.convertToDatabaseColumn(originalDate);
        assertEquals("2023-12-25", dbValue);

        // Convert back to entity
        LocalDate convertedDate = converter.convertToEntityAttribute(dbValue);
        assertEquals(originalDate, convertedDate);
    }

    @Test
    void testNullHandling() {
        // Test null input - now returns default values for RPG compatibility
        assertEquals(
                "          ", converter.convertToDatabaseColumn(null)); // Should return blank spaces for null input
        assertEquals(
                LocalDate.of(1, 1, 1), converter.convertToEntityAttribute(null)); // Should return LOVAL for null input
        assertEquals(
                LocalDate.of(1, 1, 1), converter.convertToEntityAttribute("")); // Should return LOVAL for empty string
    }
}
