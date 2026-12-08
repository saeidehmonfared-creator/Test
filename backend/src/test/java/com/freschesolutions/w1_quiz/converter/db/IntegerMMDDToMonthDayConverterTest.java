package com.freschesolutions.w1_quiz.converter.db;

import static org.junit.jupiter.api.Assertions.*;

import java.time.MonthDay;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class IntegerMMDDToMonthDayConverterTest {
    private IntegerMMDDToMonthDayConverter converter;

    @BeforeEach
    void setUp() {
        converter = new IntegerMMDDToMonthDayConverter();
    }

    @Test
    void testConversionBothDirections() {
        // Test converting MonthDay to Integer (MMDD) and back
        MonthDay originalMonthDay = MonthDay.of(12, 25);

        // Convert to database format (MMDD)
        Integer dbValue = converter.convertToDatabaseColumn(originalMonthDay);
        assertEquals(1225, dbValue);

        // Convert back to entity
        MonthDay convertedMonthDay = converter.convertToEntityAttribute(dbValue);
        assertEquals(originalMonthDay, convertedMonthDay);
    }

    @Test
    void testNullHandling() {
        // Test null input - now returns default values for RPG compatibility
        assertEquals(0, converter.convertToDatabaseColumn(null));
        assertEquals(MonthDay.of(1, 1), converter.convertToEntityAttribute(null));
        assertEquals(MonthDay.of(1, 1), converter.convertToEntityAttribute(0));
    }
}
