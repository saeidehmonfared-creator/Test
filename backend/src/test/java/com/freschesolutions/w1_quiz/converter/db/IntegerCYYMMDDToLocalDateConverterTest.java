package com.freschesolutions.w1_quiz.converter.db;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class IntegerCYYMMDDToLocalDateConverterTest {
    private IntegerCYYMMDDToLocalDateConverter converter;

    @BeforeEach
    void setUp() {
        converter = new IntegerCYYMMDDToLocalDateConverter();
    }

    @Test
    void testConversionBothDirections() {
        // Test converting LocalDate to Integer (CYYMMDD) and back
        LocalDate originalDate = LocalDate.of(2023, 12, 25);

        // Convert to database format (CYYMMDD where C=1 for 2000s)
        Integer dbValue = converter.convertToDatabaseColumn(originalDate);
        assertEquals(1231225, dbValue);

        // Convert back to entity
        LocalDate convertedDate = converter.convertToEntityAttribute(dbValue);
        assertEquals(originalDate, convertedDate);
    }

    @Test
    void testNullHandling() {
        // Test null input - IBM i convention: 0 = empty date
        assertEquals(0, converter.convertToDatabaseColumn(null));
        assertNull(converter.convertToEntityAttribute(null));
        assertNull(converter.convertToEntityAttribute(0));
    }

    @Test
    void testDateRangeValidation() {
        // Dates within valid range should convert correctly
        LocalDate validDate1900 = LocalDate.of(1900, 1, 1);
        assertEquals(101, converter.convertToDatabaseColumn(validDate1900));

        LocalDate validDate2099 = LocalDate.of(2099, 12, 31);
        assertEquals(1991231, converter.convertToDatabaseColumn(validDate2099));
    }

    @Test
    void testNegativeDatesBelow1900() {
        // Test 1899-12-31 (last day before 1900)
        LocalDate date1899 = LocalDate.of(1899, 12, 31);
        Integer dbValue1899 = converter.convertToDatabaseColumn(date1899);
        // For 1899-12-31: day=31, month=12, year=1899
        // dteValue = (100-31) + (99-12)*100 + (1899-1899)*10000 = 69 + 8700 + 0 = 8769
        // dbValue = -8769
        assertEquals(-8769, dbValue1899);
        assertEquals(date1899, converter.convertToEntityAttribute(dbValue1899));

        // Test 1850-06-15 (mid-19th century)
        LocalDate date1850 = LocalDate.of(1850, 6, 15);
        Integer dbValue1850 = converter.convertToDatabaseColumn(date1850);
        // For 1850-06-15: day=15, month=6, year=1850
        // dteValue = (100-15) + (99-6)*100 + (1899-1850)*10000 = 85 + 9300 + 490000 = 499385
        // dbValue = -499385
        assertEquals(-499385, dbValue1850);
        assertEquals(date1850, converter.convertToEntityAttribute(dbValue1850));

        // Test 1801-01-01 (earliest supported date)
        LocalDate date1801 = LocalDate.of(1801, 1, 1);
        Integer dbValue1801 = converter.convertToDatabaseColumn(date1801);
        // For 1801-01-01: day=1, month=1, year=1801
        // dteValue = (100-1) + (99-1)*100 + (1899-1801)*10000 = 99 + 9800 + 980000 = 989899
        // dbValue = -989899
        assertEquals(-989899, dbValue1801);
        assertEquals(date1801, converter.convertToEntityAttribute(dbValue1801));

        // Test 1898-01-01
        LocalDate date1898 = LocalDate.of(1898, 1, 1);
        Integer dbValue1898 = converter.convertToDatabaseColumn(date1898);
        // For 1898-01-01: day=1, month=1, year=1898
        // dteValue = (100-1) + (99-1)*100 + (1899-1898)*10000 = 99 + 9800 + 10000 = 19899
        // dbValue = -19899
        assertEquals(-19899, dbValue1898);
        assertEquals(date1898, converter.convertToEntityAttribute(dbValue1898));
    }

    @Test
    void testBoundaryDates() {
        // Test boundary at 1900-01-01
        LocalDate date1900 = LocalDate.of(1900, 1, 1);
        Integer dbValue1900 = converter.convertToDatabaseColumn(date1900);
        assertEquals(101, dbValue1900);
        assertEquals(date1900, converter.convertToEntityAttribute(dbValue1900));

        // Test date before 1800 should return 0
        LocalDate date1799 = LocalDate.of(1799, 12, 31);
        assertEquals(0, converter.convertToDatabaseColumn(date1799));
    }

    @Test
    void testRoundTripConversionForNegativeDates() {
        // Test multiple dates before 1900 for round-trip conversion
        LocalDate[] testDates = {
            LocalDate.of(1899, 12, 31),
            LocalDate.of(1899, 1, 1),
            LocalDate.of(1850, 6, 15),
            LocalDate.of(1825, 3, 10),
            LocalDate.of(1801, 1, 1)
        };

        for (LocalDate originalDate : testDates) {
            Integer dbValue = converter.convertToDatabaseColumn(originalDate);
            LocalDate convertedDate = converter.convertToEntityAttribute(dbValue);
            assertEquals(originalDate, convertedDate, "Round-trip conversion failed for date: " + originalDate);
        }
    }
}
