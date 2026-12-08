package com.freschesolutions.w1_quiz.converter.db;

import static org.junit.jupiter.api.Assertions.*;

import java.time.YearMonth;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StringYYYYMMToYearMonthConverterTest {
    private StringYYYYMMToYearMonthConverter converter;

    @BeforeEach
    void setUp() {
        converter = new StringYYYYMMToYearMonthConverter();
    }

    @Test
    void testConversionBothDirections() {
        // Test converting YearMonth to String (YYYYMM) and back
        YearMonth originalYearMonth = YearMonth.of(2023, 12);

        // Convert to database format (YYYYMM)
        String dbValue = converter.convertToDatabaseColumn(originalYearMonth);
        assertEquals("202312", dbValue);

        // Convert back to entity
        YearMonth convertedYearMonth = converter.convertToEntityAttribute(dbValue);
        assertEquals(originalYearMonth, convertedYearMonth);
    }

    @Test
    void testNullHandling() {
        // Test null input - now returns default values for RPG compatibility
        assertEquals("      ", converter.convertToDatabaseColumn(null));
        assertEquals(YearMonth.of(1, 1), converter.convertToEntityAttribute(null));
        assertEquals(YearMonth.of(1, 1), converter.convertToEntityAttribute(""));
    }
}
