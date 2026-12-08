package com.freschesolutions.w1_quiz.converter.db;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.Month;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BigDecimalToMonthConverterTest {
    private BigDecimalToMonthConverter converter;

    @BeforeEach
    void setUp() {
        converter = new BigDecimalToMonthConverter();
    }

    @Test
    void testConversionBothDirections() {
        // Test converting Month to BigDecimal and back
        Month originalMonth = Month.DECEMBER;

        // Convert to database format (12 for December)
        BigDecimal dbValue = converter.convertToDatabaseColumn(originalMonth);
        assertEquals(new BigDecimal("12"), dbValue);

        // Convert back to entity
        Month convertedMonth = converter.convertToEntityAttribute(dbValue);
        assertEquals(originalMonth, convertedMonth);
    }

    @Test
    void testAllMonths() {
        // Test all months
        for (Month month : Month.values()) {
            BigDecimal dbValue = converter.convertToDatabaseColumn(month);
            assertEquals(month.getValue(), dbValue.intValue());

            Month convertedMonth = converter.convertToEntityAttribute(dbValue);
            assertEquals(month, convertedMonth);
        }
    }

    @Test
    void testNullHandling() {
        // Test null input - now returns default values for RPG compatibility
        assertEquals(BigDecimal.ZERO, converter.convertToDatabaseColumn(null));
        assertEquals(Month.JANUARY, converter.convertToEntityAttribute(null));
        assertEquals(Month.JANUARY, converter.convertToEntityAttribute(BigDecimal.ZERO));
    }

    @Test
    void testInvalidValues() {
        // Test invalid month values
        assertThrows(IllegalArgumentException.class, () -> converter.convertToEntityAttribute(new BigDecimal("13")));
        assertThrows(IllegalArgumentException.class, () -> converter.convertToEntityAttribute(new BigDecimal("-1")));
    }
}
