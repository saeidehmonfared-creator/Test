package com.freschesolutions.w1_quiz.converter.db;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.YearMonth;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BigDecimalToYearMonthConverterTest {
    private BigDecimalToYearMonthConverter converter;

    @BeforeEach
    void setUp() {
        converter = new BigDecimalToYearMonthConverter();
    }

    @Test
    void testConversionBothDirections() {
        // Test converting YearMonth to BigDecimal and back
        YearMonth originalYearMonth = YearMonth.of(2023, 12);

        // Convert to database format (YYYYMM)
        BigDecimal dbValue = converter.convertToDatabaseColumn(originalYearMonth);
        assertEquals(new BigDecimal("202312"), dbValue);

        // Convert back to entity
        YearMonth convertedYearMonth = converter.convertToEntityAttribute(dbValue);
        assertEquals(originalYearMonth, convertedYearMonth);
    }

    @Test
    void testNullHandling() {
        // Test null input - now returns default values for RPG compatibility
        assertEquals(BigDecimal.ZERO, converter.convertToDatabaseColumn(null));
        assertEquals(YearMonth.of(1, 1), converter.convertToEntityAttribute(null));
        assertEquals(YearMonth.of(1, 1), converter.convertToEntityAttribute(BigDecimal.ZERO));
    }
}
