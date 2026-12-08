package com.freschesolutions.w1_quiz.converter.db;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LocalDateConverterTest {
    private LocalDateConverter converter;

    @BeforeEach
    void setUp() {
        converter = new LocalDateConverter();
    }

    @Test
    void testConvertToDatabaseColumn_WithValue() {
        LocalDate date = LocalDate.of(2023, 12, 25);
        java.sql.Date result = converter.convertToDatabaseColumn(date);
        assertEquals(java.sql.Date.valueOf(date), result);
    }

    @Test
    void testConvertToDatabaseColumn_WithNull() {
        java.sql.Date result = converter.convertToDatabaseColumn(null);
        assertEquals(java.sql.Date.valueOf(LocalDate.of(1, 1, 1)), result);
    }

    @Test
    void testConvertToEntityAttribute_WithValue() {
        LocalDate date = LocalDate.of(2023, 6, 15);
        java.sql.Date sqlDate = java.sql.Date.valueOf(date);
        LocalDate result = converter.convertToEntityAttribute(sqlDate);
        assertEquals(date, result);
    }

    @Test
    void testConvertToEntityAttribute_WithNull() {
        LocalDate result = converter.convertToEntityAttribute(null);
        assertNull(result);
    }

    @Test
    void testRoundTrip() {
        LocalDate original = LocalDate.of(2024, 3, 10);
        java.sql.Date dbValue = converter.convertToDatabaseColumn(original);
        LocalDate converted = converter.convertToEntityAttribute(dbValue);
        assertEquals(original, converted);
    }

    @Test
    void testMinAndMaxDates() {
        // Test with a very old date (within java.sql.Date range)
        LocalDate oldDate = LocalDate.of(1000, 1, 1);
        java.sql.Date dbOld = converter.convertToDatabaseColumn(oldDate);
        LocalDate convertedOld = converter.convertToEntityAttribute(dbOld);
        assertEquals(oldDate, convertedOld);

        // Test with a far future date (within java.sql.Date range)
        LocalDate futureDate = LocalDate.of(9999, 12, 31);
        java.sql.Date dbFuture = converter.convertToDatabaseColumn(futureDate);
        LocalDate convertedFuture = converter.convertToEntityAttribute(dbFuture);
        assertEquals(futureDate, convertedFuture);
    }

    @Test
    void testRPGLovalDate() {
        // Test with RPG LOVAL date (Jan 1, year 1)
        LocalDate lovalDate = LocalDate.of(1, 1, 1);
        java.sql.Date dbLoval = converter.convertToDatabaseColumn(lovalDate);
        LocalDate convertedLoval = converter.convertToEntityAttribute(dbLoval);
        assertEquals(lovalDate, convertedLoval);
    }

    @Test
    void testCurrentDate() {
        LocalDate today = LocalDate.now();
        java.sql.Date dbToday = converter.convertToDatabaseColumn(today);
        LocalDate convertedToday = converter.convertToEntityAttribute(dbToday);
        assertEquals(today, convertedToday);
    }
}
