package com.freschesolutions.w1_quiz.converter.db;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Month;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class IntegerToMonthConverterTest {
    private IntegerToMonthConverter converter;

    @BeforeEach
    void setUp() {
        converter = new IntegerToMonthConverter();
    }

    @Test
    void testConversionBothDirections() {
        // Test converting Month to Integer and back
        Month originalMonth = Month.DECEMBER;

        // Convert to database format (12 for December)
        Integer dbValue = converter.convertToDatabaseColumn(originalMonth);
        assertEquals(12, dbValue);

        // Convert back to entity
        Month convertedMonth = converter.convertToEntityAttribute(dbValue);
        assertEquals(originalMonth, convertedMonth);
    }

    @Test
    void testAllMonths() {
        // Test all months
        for (Month month : Month.values()) {
            Integer dbValue = converter.convertToDatabaseColumn(month);
            assertEquals(month.getValue(), dbValue);

            Month convertedMonth = converter.convertToEntityAttribute(dbValue);
            assertEquals(month, convertedMonth);
        }
    }

    @Test
    void testNullHandling() {
        // Test null input - now returns default values for RPG compatibility
        assertEquals(0, converter.convertToDatabaseColumn(null));
        assertEquals(Month.JANUARY, converter.convertToEntityAttribute(null));
        assertEquals(Month.JANUARY, converter.convertToEntityAttribute(0));
    }

    @Test
    void testInvalidValues() {
        // Test invalid month values
        assertThrows(IllegalArgumentException.class, () -> converter.convertToEntityAttribute(13));
        assertThrows(IllegalArgumentException.class, () -> converter.convertToEntityAttribute(-1));
    }
}
