package com.freschesolutions.w1_quiz.converter.db;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class IntegerYYYYMMDDToLocalDateConverterTest {
    private IntegerYYYYMMDDToLocalDateConverter converter;

    @BeforeEach
    void setUp() {
        converter = new IntegerYYYYMMDDToLocalDateConverter();
    }

    @Test
    void testConversionBothDirections() {
        // Test converting LocalDate to Integer (YYYYMMDD) and back
        LocalDate originalDate = LocalDate.of(2023, 12, 25);

        // Convert to database format (YYYYMMDD)
        Integer dbValue = converter.convertToDatabaseColumn(originalDate);
        assertEquals(20231225, dbValue);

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
