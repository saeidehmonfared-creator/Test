package com.freschesolutions.w1_quiz.converter.db;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BigDecimalYYYYMMDDToLocalDateConverterTest {
    private BigDecimalYYYYMMDDToLocalDateConverter converter;

    @BeforeEach
    void setUp() {
        converter = new BigDecimalYYYYMMDDToLocalDateConverter();
    }

    @Test
    void testConversionBothDirections() {
        // Test converting LocalDate to BigDecimal and back
        LocalDate originalDate = LocalDate.of(2023, 12, 25);

        // Convert to database format (YYYYMMDD)
        BigDecimal dbValue = converter.convertToDatabaseColumn(originalDate);
        assertEquals(new BigDecimal("20231225"), dbValue);

        // Convert back to entity
        LocalDate convertedDate = converter.convertToEntityAttribute(dbValue);
        assertEquals(originalDate, convertedDate);
    }

    @Test
    void testNullHandling() {
        // Test null input - now returns default values for RPG compatibility
        assertEquals(BigDecimal.ZERO, converter.convertToDatabaseColumn(null));
        assertEquals(LocalDate.of(1, 1, 1), converter.convertToEntityAttribute(null));
        assertEquals(LocalDate.of(1, 1, 1), converter.convertToEntityAttribute(BigDecimal.ZERO));
    }
}
