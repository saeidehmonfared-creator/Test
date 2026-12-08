package com.freschesolutions.w1_quiz.converter.db;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LocalDateTimeConverterTest {
    private LocalDateTimeConverter converter;

    @BeforeEach
    void setUp() {
        converter = new LocalDateTimeConverter();
    }

    @Test
    void testConvertToDatabaseColumn_WithValue() {
        LocalDateTime dateTime = LocalDateTime.of(2023, 12, 25, 14, 30, 45);
        java.sql.Timestamp result = converter.convertToDatabaseColumn(dateTime);
        assertEquals(java.sql.Timestamp.valueOf(dateTime), result);
    }

    @Test
    void testConvertToDatabaseColumn_WithNull() {
        java.sql.Timestamp result = converter.convertToDatabaseColumn(null);
        assertEquals(java.sql.Timestamp.valueOf(LocalDateTime.of(1, 1, 1, 0, 0, 0, 0)), result);
    }

    @Test
    void testConvertToEntityAttribute_WithValue() {
        LocalDateTime dateTime = LocalDateTime.of(2023, 6, 15, 9, 15, 30);
        java.sql.Timestamp timestamp = java.sql.Timestamp.valueOf(dateTime);
        LocalDateTime result = converter.convertToEntityAttribute(timestamp);
        assertEquals(dateTime, result);
    }

    @Test
    void testConvertToEntityAttribute_WithNull() {
        LocalDateTime result = converter.convertToEntityAttribute(null);
        assertNull(result);
    }

    @Test
    void testRoundTrip() {
        LocalDateTime original = LocalDateTime.of(2024, 3, 10, 15, 45, 30, 123456000);
        java.sql.Timestamp dbValue = converter.convertToDatabaseColumn(original);
        LocalDateTime converted = converter.convertToEntityAttribute(dbValue);
        assertEquals(original, converted);
    }

    @Test
    void testWithNanoseconds() {
        // Test with nanosecond precision
        LocalDateTime dateTimeWithNanos = LocalDateTime.of(2024, 1, 1, 12, 0, 0, 999999999);
        java.sql.Timestamp dbValue = converter.convertToDatabaseColumn(dateTimeWithNanos);
        LocalDateTime converted = converter.convertToEntityAttribute(dbValue);
        assertEquals(dateTimeWithNanos, converted);
    }

    @Test
    void testRPGLovalDateTime() {
        // Test with RPG LOVAL datetime (Jan 1, year 1, midnight)
        LocalDateTime lovalDateTime = LocalDateTime.of(1, 1, 1, 0, 0, 0, 0);
        java.sql.Timestamp dbLoval = converter.convertToDatabaseColumn(lovalDateTime);
        LocalDateTime convertedLoval = converter.convertToEntityAttribute(dbLoval);
        assertEquals(lovalDateTime, convertedLoval);
    }

    @Test
    void testCurrentDateTime() {
        LocalDateTime now = LocalDateTime.now();
        java.sql.Timestamp dbNow = converter.convertToDatabaseColumn(now);
        LocalDateTime convertedNow = converter.convertToEntityAttribute(dbNow);
        assertEquals(now, convertedNow);
    }

    @Test
    void testMinAndMaxDateTime() {
        // Test with minimum supported timestamp (depends on database)
        LocalDateTime minDateTime = LocalDateTime.of(1970, 1, 1, 0, 0, 0);
        java.sql.Timestamp dbMin = converter.convertToDatabaseColumn(minDateTime);
        LocalDateTime convertedMin = converter.convertToEntityAttribute(dbMin);
        assertEquals(minDateTime, convertedMin);

        // Test with a far future date
        LocalDateTime maxDateTime = LocalDateTime.of(2999, 12, 31, 23, 59, 59);
        java.sql.Timestamp dbMax = converter.convertToDatabaseColumn(maxDateTime);
        LocalDateTime convertedMax = converter.convertToEntityAttribute(dbMax);
        assertEquals(maxDateTime, convertedMax);
    }
}
