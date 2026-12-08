package com.freschesolutions.w1_quiz.converter.db;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LongJulianToLocalDateConverterTest {
    private LongJulianToLocalDateConverter converter;

    @BeforeEach
    void setUp() {
        converter = new LongJulianToLocalDateConverter();
    }

    @Test
    void testConversionBothDirections() {
        // Test converting LocalDate to Long (Julian YYYYDDD) and back
        LocalDate originalDate = LocalDate.of(2023, 12, 25);

        // Convert to Long Julian format (YYYYDDD)
        Long dbValue = converter.convertToDatabaseColumn(originalDate);
        assertEquals(2023359L, dbValue); // Long Julian date for 2023-12-25

        // Convert back to entity
        LocalDate convertedDate = converter.convertToEntityAttribute(dbValue);
        assertEquals(originalDate, convertedDate);
    }

    @Test
    void testNullHandling() {
        // Test null input - now returns default values for RPG compatibility
        assertEquals(
                0L,
                converter.convertToDatabaseColumn(null)); // Should return 0001-001 (1st day of year 1) for null input
        assertEquals(
                LocalDate.of(1, 1, 1), converter.convertToEntityAttribute(null)); // Should return LOVAL for null input
        assertEquals(
                LocalDate.of(1, 1, 1), converter.convertToEntityAttribute(0L)); // Should return LOVAL for zero input
    }
}
