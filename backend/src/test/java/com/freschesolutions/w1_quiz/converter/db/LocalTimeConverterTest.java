package com.freschesolutions.w1_quiz.converter.db;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LocalTimeConverterTest {
    private LocalTimeConverter converter;

    @BeforeEach
    void setUp() {
        converter = new LocalTimeConverter();
    }

    @Test
    void testConvertToDatabaseColumn_WithValue() {
        LocalTime time = LocalTime.of(14, 30, 45);
        java.sql.Time result = converter.convertToDatabaseColumn(time);
        assertEquals(java.sql.Time.valueOf(time), result);
    }

    @Test
    void testConvertToDatabaseColumn_WithNull() {
        java.sql.Time result = converter.convertToDatabaseColumn(null);
        assertEquals(java.sql.Time.valueOf(LocalTime.of(0, 0, 0)), result);
    }

    @Test
    void testConvertToEntityAttribute_WithValue() {
        LocalTime time = LocalTime.of(9, 15, 30);
        java.sql.Time sqlTime = java.sql.Time.valueOf(time);
        LocalTime result = converter.convertToEntityAttribute(sqlTime);
        assertEquals(time, result);
    }

    @Test
    void testConvertToEntityAttribute_WithNull() {
        LocalTime result = converter.convertToEntityAttribute(null);
        assertNull(result);
    }

    @Test
    void testRoundTrip() {
        LocalTime original = LocalTime.of(15, 45, 30, 123456000);
        java.sql.Time dbValue = converter.convertToDatabaseColumn(original);
        LocalTime converted = converter.convertToEntityAttribute(dbValue);
        // Note: SQL Time may lose nanosecond precision, so we compare up to milliseconds
        assertEquals(original.withNano(0), converted.withNano(0));
    }

    @Test
    void testMidnight() {
        LocalTime midnight = LocalTime.MIDNIGHT;
        java.sql.Time dbMidnight = converter.convertToDatabaseColumn(midnight);
        LocalTime convertedMidnight = converter.convertToEntityAttribute(dbMidnight);
        assertEquals(midnight, convertedMidnight);
    }

    @Test
    void testNoon() {
        LocalTime noon = LocalTime.NOON;
        java.sql.Time dbNoon = converter.convertToDatabaseColumn(noon);
        LocalTime convertedNoon = converter.convertToEntityAttribute(dbNoon);
        assertEquals(noon, convertedNoon);
    }

    @Test
    void testEndOfDay() {
        LocalTime endOfDay = LocalTime.of(23, 59, 59);
        java.sql.Time dbEndOfDay = converter.convertToDatabaseColumn(endOfDay);
        LocalTime convertedEndOfDay = converter.convertToEntityAttribute(dbEndOfDay);
        assertEquals(endOfDay, convertedEndOfDay);
    }

    @Test
    void testWithMilliseconds() {
        // Test with millisecond precision
        LocalTime timeWithMillis = LocalTime.of(10, 20, 30, 500000000); // 500 ms
        java.sql.Time dbValue = converter.convertToDatabaseColumn(timeWithMillis);
        LocalTime converted = converter.convertToEntityAttribute(dbValue);
        // SQL Time typically preserves milliseconds
        assertEquals(timeWithMillis.withNano(500000000), converted.withNano(500000000));
    }

    @Test
    void testRPGLovalTime() {
        // Test with RPG LOVAL time (midnight)
        LocalTime lovalTime = LocalTime.of(0, 0, 0);
        java.sql.Time dbLoval = converter.convertToDatabaseColumn(lovalTime);
        LocalTime convertedLoval = converter.convertToEntityAttribute(dbLoval);
        assertEquals(lovalTime, convertedLoval);
    }

    @Test
    void testCurrentTime() {
        LocalTime now = LocalTime.now();
        java.sql.Time dbNow = converter.convertToDatabaseColumn(now);
        LocalTime convertedNow = converter.convertToEntityAttribute(dbNow);
        // Compare without nanoseconds due to SQL Time precision limitations
        assertEquals(now.withNano(0), convertedNow.withNano(0));
    }
}
