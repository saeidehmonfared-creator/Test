package com.freschesolutions.w1_quiz.converter.db;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StringEUFormatToLocalDateConverterTest {
    private StringEUFormatToLocalDateConverter converter;

    @BeforeEach
    void setUp() {
        converter = new StringEUFormatToLocalDateConverter();
    }

    @Test
    void testConversionBothDirections() {
        // Test converting LocalDate to String (dd/MM/yy for years 1940-2039) and back
        LocalDate originalDate = LocalDate.of(2023, 12, 25);

        // Convert to database format (EU format: dd/MM/yy for year 2023)
        String dbValue = converter.convertToDatabaseColumn(originalDate);
        assertEquals("25/12/23", dbValue);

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
                LocalDate.of(1940, 1, 1),
                converter.convertToEntityAttribute(null)); // Should return LOVAL for null input
        assertEquals(
                LocalDate.of(1940, 1, 1),
                converter.convertToEntityAttribute("")); // Should return LOVAL for empty string
    }
}
