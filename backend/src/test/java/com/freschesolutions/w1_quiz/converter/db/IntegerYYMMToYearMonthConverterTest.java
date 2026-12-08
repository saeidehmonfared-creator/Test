package com.freschesolutions.w1_quiz.converter.db;

import static org.junit.jupiter.api.Assertions.*;

import java.time.YearMonth;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class IntegerYYMMToYearMonthConverterTest {
    private IntegerYYMMToYearMonthConverter converter;

    @BeforeEach
    void setUp() {
        converter = new IntegerYYMMToYearMonthConverter();
    }

    @Test
    void testConversionBothDirections() {
        // Test converting YearMonth to Integer (YYMM) and back
        YearMonth originalYearMonth = YearMonth.of(2023, 12);

        // Convert to database format (YYMM)
        Integer dbValue = converter.convertToDatabaseColumn(originalYearMonth);
        assertEquals(2312, dbValue);

        // Convert back to entity
        YearMonth convertedYearMonth = converter.convertToEntityAttribute(dbValue);
        assertEquals(originalYearMonth, convertedYearMonth);
    }

    @Test
    void testNullHandling() {
        // Test null input - now returns default values for RPG compatibility
        assertEquals(0, converter.convertToDatabaseColumn(null));
        assertEquals(YearMonth.of(1, 1), converter.convertToEntityAttribute(null));
        assertEquals(YearMonth.of(1, 1), converter.convertToEntityAttribute(0));
    }
}
