package com.freschesolutions.w1_quiz.converter.db;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.MonthDay;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BigDecimalMMDDToMonthDayConverterTest {
    private BigDecimalMMDDToMonthDayConverter converter;

    @BeforeEach
    void setUp() {
        converter = new BigDecimalMMDDToMonthDayConverter();
    }

    @Test
    void testConversionBothDirections() {
        // Test converting MonthDay to BigDecimal and back
        MonthDay originalMonthDay = MonthDay.of(12, 25); // December 25

        // Convert to database format
        BigDecimal dbValue = converter.convertToDatabaseColumn(originalMonthDay);
        assertEquals(new BigDecimal("1225"), dbValue);

        // Convert back to entity
        MonthDay convertedMonthDay = converter.convertToEntityAttribute(dbValue);
        assertEquals(originalMonthDay, convertedMonthDay);
    }

    @Test
    void testNullHandling() {
        // Test null input - now returns default values for RPG compatibility
        assertEquals(BigDecimal.ZERO, converter.convertToDatabaseColumn(null));
        assertEquals(MonthDay.of(1, 1), converter.convertToEntityAttribute(null));
        assertEquals(MonthDay.of(1, 1), converter.convertToEntityAttribute(BigDecimal.ZERO));
    }
}
