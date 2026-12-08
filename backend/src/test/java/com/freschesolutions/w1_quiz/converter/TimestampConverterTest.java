package com.freschesolutions.w1_quiz.converter;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.time.Month;

import org.junit.jupiter.api.Test;

class TimestampConverterTest {

    @Test
    void constructor_WithNull_ReturnsDefaultValue() {
        TimestampConverter converter = new TimestampConverter(null);
        assertEquals(LocalDateTime.of(1, 1, 1, 0, 0, 0, 0), converter.getTimestamp());
    }

    @Test
    void constructor_WithEmptyString_ThrowsException() {
        assertThrows(DateTimeException.class, () -> new TimestampConverter(""));
    }

    @Test
    void constructor_WithBlankString_ThrowsException() {
        assertThrows(DateTimeException.class, () -> new TimestampConverter("   "));
    }

    @Test
    void constructor_WithNOW_ReturnsCurrentTime() {
        LocalDateTime before = LocalDateTime.now();
        TimestampConverter converter = new TimestampConverter("NOW");
        LocalDateTime after = LocalDateTime.now();

        assertTrue(converter.getTimestamp().isAfter(before.minusSeconds(1)));
        assertTrue(converter.getTimestamp().isBefore(after.plusSeconds(1)));
    }

    @Test
    void constructor_WithValidISOFormat_ParsesCorrectly() {
        TimestampConverter converter = new TimestampConverter("2020-08-14-11.28.07.123456");
        LocalDateTime expected = LocalDateTime.of(2020, 8, 14, 11, 28, 7, 123456000);
        assertEquals(expected, converter.getTimestamp());
    }

    @Test
    void constructor_WithValidISO0Format_ParsesCorrectly() {
        TimestampConverter converter = new TimestampConverter("20200814112807123456", TimeStampFormatKeywords.ISO0);
        LocalDateTime expected = LocalDateTime.of(2020, 8, 14, 11, 28, 7, 123456000);
        assertEquals(expected, converter.getTimestamp());
    }

    @Test
    void constructor_WithShortISOFormat_PadsCorrectly() {
        TimestampConverter converter = new TimestampConverter("2020-08-14-11.28.07");
        LocalDateTime expected = LocalDateTime.of(2020, 8, 14, 11, 28, 7, 0);
        assertEquals(expected, converter.getTimestamp());
    }

    @Test
    void constructor_WithPartialMicroseconds_PadsCorrectly() {
        TimestampConverter converter = new TimestampConverter("2020-08-14-11.28.07.123");
        LocalDateTime expected = LocalDateTime.of(2020, 8, 14, 11, 28, 7, 123000000);
        assertEquals(expected, converter.getTimestamp());
    }

    @Test
    void constructor_WithHighestValueISO_ReturnsHighestValue() {
        TimestampConverter converter = new TimestampConverter("9999-12-31-24.00.00.000000");
        assertEquals(TimestampConverter.HIGHEST_VALUE, converter.getTimestamp());
    }

    @Test
    void constructor_WithHighestValueISO0_ReturnsHighestValue() {
        TimestampConverter converter = new TimestampConverter("99991231240000000000", TimeStampFormatKeywords.ISO0);
        assertEquals(TimestampConverter.HIGHEST_VALUE, converter.getTimestamp());
    }

    @Test
    void constructor_WithSpecifiedDecimals_CreatesCorrectly() {
        TimestampConverter converter = new TimestampConverter("2020-11-03-04.17.30.0", TimeStampFormatKeywords.ISO, 2);
        assertEquals("2020-11-03-04.17.30.00", converter.formatToString());
    }

    @Test
    void formatToString_ReturnsCorrectFormat() {
        TimestampConverter converter = new TimestampConverter("2020-08-14-11.28.07.123456");
        assertEquals("2020-08-14-11.28.07.123456", converter.formatToString());
    }

    @Test
    void formatToString_WithDifferentDecimals() {
        TimestampConverter converter0 =
                new TimestampConverter("2020-08-14-11.28.07.123456", TimeStampFormatKeywords.ISO, 0);
        assertEquals("2020-08-14-11.28.07", converter0.formatToString());

        TimestampConverter converter2 =
                new TimestampConverter("2020-08-14-11.28.07.123456", TimeStampFormatKeywords.ISO, 2);
        assertEquals("2020-08-14-11.28.07.12", converter2.formatToString());

        TimestampConverter converter3 =
                new TimestampConverter("2020-08-14-11.28.07.123456", TimeStampFormatKeywords.ISO, 3);
        assertEquals("2020-08-14-11.28.07.123", converter3.formatToString());
    }

    @Test
    void formatToString_WithISO0Format() {
        TimestampConverter converter = new TimestampConverter("20200814112807123456", TimeStampFormatKeywords.ISO0);
        assertEquals("20200814112807123456", converter.formatToString());
    }

    @Test
    void formatToString_WithKeyword_ReturnsCorrectFormat() {
        TimestampConverter converter =
                new TimestampConverter("2020-11-03-04.17.30.000000", TimeStampFormatKeywords.ISO);
        assertEquals("20201103041730000000", converter.formatToString(TimeStampFormatKeywords.ISO0));

        converter = new TimestampConverter("20201103041730000000", TimeStampFormatKeywords.ISO0);
        assertEquals("2020-11-03-04.17.30.000000", converter.formatToString(TimeStampFormatKeywords.ISO));
    }

    @Test
    void formatToString_WithStringFormat_ReturnsCorrectFormat() {
        TimestampConverter converter =
                new TimestampConverter("2020-11-03-04.17.30.000000", TimeStampFormatKeywords.ISO);
        assertEquals("20201103041730000000", converter.formatToString(TimeStampFormatKeywords.ISO0.getLabel()));
    }

    @Test
    void copyToFormat_ReturnsCorrectLocalDateTime() {
        TimestampConverter converter = new TimestampConverter("20201103041730000000", TimeStampFormatKeywords.ISO0);
        LocalDateTime result = converter.copyToFormat(TimeStampFormatKeywords.ISO);

        assertEquals(LocalDateTime.of(2020, 11, 3, 4, 17, 30, 0), result);
    }

    @Test
    void formatToString_ForHighestValue_Returns24Hour() {
        TimestampConverter maxISO = new TimestampConverter("9999-12-31-24.00.00.000000", TimeStampFormatKeywords.ISO);
        assertEquals("9999-12-31-24.00.00.000000", maxISO.formatToString());

        TimestampConverter maxISO0 = new TimestampConverter("99991231240000000000", TimeStampFormatKeywords.ISO0);
        assertEquals("99991231240000000000", maxISO0.formatToString());

        TimestampConverter maxNoDecimals = new TimestampConverter(TimestampConverter.HIGHEST_VALUE, 0);
        assertEquals("9999-12-31-24.00.00", maxNoDecimals.formatToString());

        TimestampConverter max1Decimal = new TimestampConverter(TimestampConverter.HIGHEST_VALUE, 1);
        assertEquals("9999-12-31-24.00.00.0", max1Decimal.formatToString());
    }

    @Test
    void addYears_ReturnsNewTimestampWithAddedYears() {
        TimestampConverter converter = new TimestampConverter("2020-11-24-14.44.32.000000");

        LocalDateTime result = converter.addYears(2);
        assertEquals(LocalDateTime.of(2022, 11, 24, 14, 44, 32, 0), result);

        LocalDateTime result2 = converter.addYears(2L);
        assertEquals(LocalDateTime.of(2022, 11, 24, 14, 44, 32, 0), result2);

        LocalDateTime result3 = converter.addYears(new BigDecimal(2));
        assertEquals(LocalDateTime.of(2022, 11, 24, 14, 44, 32, 0), result3);
    }

    @Test
    void addYears_WithLeapYear_HandlesCorrectly() {
        TimestampConverter converter = new TimestampConverter("2000-02-29-14.44.32.000000");

        LocalDateTime result = converter.addYears(1);
        assertEquals(LocalDateTime.of(2001, 2, 28, 14, 44, 32, 0), result);
    }

    @Test
    void addMonths_ReturnsNewTimestampWithAddedMonths() {
        TimestampConverter converter = new TimestampConverter("2020-11-24-14.44.32.000000");

        LocalDateTime result = converter.addMonths(1);
        assertEquals(LocalDateTime.of(2020, 12, 24, 14, 44, 32, 0), result);

        LocalDateTime result2 = converter.addMonths(1L);
        assertEquals(LocalDateTime.of(2020, 12, 24, 14, 44, 32, 0), result2);

        LocalDateTime result3 = converter.addMonths(new BigDecimal(1));
        assertEquals(LocalDateTime.of(2020, 12, 24, 14, 44, 32, 0), result3);
    }

    @Test
    void addMonths_WithDayOverflow_HandlesCorrectly() {
        TimestampConverter converter = new TimestampConverter("2051-01-31-14.44.32.000000");

        LocalDateTime result = converter.addMonths(1);
        assertEquals(LocalDateTime.of(2051, 2, 28, 14, 44, 32, 0), result);
    }

    @Test
    void addDays_ReturnsNewTimestampWithAddedDays() {
        TimestampConverter converter = new TimestampConverter("2020-11-24-14.44.32.000000");

        LocalDateTime result = converter.addDays(3);
        assertEquals(LocalDateTime.of(2020, 11, 27, 14, 44, 32, 0), result);

        LocalDateTime result2 = converter.addDays(3L);
        assertEquals(LocalDateTime.of(2020, 11, 27, 14, 44, 32, 0), result2);

        LocalDateTime result3 = converter.addDays(new BigDecimal(3));
        assertEquals(LocalDateTime.of(2020, 11, 27, 14, 44, 32, 0), result3);
    }

    @Test
    void addHours_ReturnsNewTimestampWithAddedHours() {
        TimestampConverter converter = new TimestampConverter("2020-11-24-13.36.00.000000");

        LocalDateTime result = converter.addHours(4);
        assertEquals(LocalDateTime.of(2020, 11, 24, 17, 36, 0, 0), result);

        LocalDateTime result2 = converter.addHours(4L);
        assertEquals(LocalDateTime.of(2020, 11, 24, 17, 36, 0, 0), result2);

        LocalDateTime result3 = converter.addHours(new BigDecimal(4));
        assertEquals(LocalDateTime.of(2020, 11, 24, 17, 36, 0, 0), result3);
    }

    @Test
    void addMinutes_ReturnsNewTimestampWithAddedMinutes() {
        TimestampConverter converter = new TimestampConverter("2020-11-24-13.36.00.000000");

        LocalDateTime result = converter.addMinutes(6);
        assertEquals(LocalDateTime.of(2020, 11, 24, 13, 42, 0, 0), result);

        LocalDateTime result2 = converter.addMinutes(6L);
        assertEquals(LocalDateTime.of(2020, 11, 24, 13, 42, 0, 0), result2);

        LocalDateTime result3 = converter.addMinutes(new BigDecimal(6));
        assertEquals(LocalDateTime.of(2020, 11, 24, 13, 42, 0, 0), result3);
    }

    @Test
    void addSeconds_ReturnsNewTimestampWithAddedSeconds() {
        TimestampConverter converter = new TimestampConverter("2020-11-24-13.36.15.000000");

        LocalDateTime result = converter.addSeconds(36);
        assertEquals(LocalDateTime.of(2020, 11, 24, 13, 36, 51, 0), result);

        LocalDateTime result2 = converter.addSeconds(36L);
        assertEquals(LocalDateTime.of(2020, 11, 24, 13, 36, 51, 0), result2);

        LocalDateTime result3 = converter.addSeconds(new BigDecimal(36));
        assertEquals(LocalDateTime.of(2020, 11, 24, 13, 36, 51, 0), result3);
    }

    @Test
    void addMSeconds_ReturnsNewTimestampWithAddedMicroseconds() {
        TimestampConverter converter = new TimestampConverter("2020-11-24-13.36.43.315352");

        LocalDateTime result = converter.addMSeconds(52363);
        assertEquals(LocalDateTime.of(2020, 11, 24, 13, 36, 43, 367715000), result);

        LocalDateTime result2 = converter.addMSeconds(52363L);
        assertEquals(LocalDateTime.of(2020, 11, 24, 13, 36, 43, 367715000), result2);

        LocalDateTime result3 = converter.addMSeconds(new BigDecimal(52363));
        assertEquals(LocalDateTime.of(2020, 11, 24, 13, 36, 43, 367715000), result3);
    }

    @Test
    void subYears_ReturnsNewTimestampWithSubtractedYears() {
        TimestampConverter converter = new TimestampConverter("2020-11-24-14.44.32.000000");

        LocalDateTime result = converter.subYears(2);
        assertEquals(LocalDateTime.of(2018, 11, 24, 14, 44, 32, 0), result);

        LocalDateTime result2 = converter.subYears(2L);
        assertEquals(LocalDateTime.of(2018, 11, 24, 14, 44, 32, 0), result2);

        LocalDateTime result3 = converter.subYears(new BigDecimal(2));
        assertEquals(LocalDateTime.of(2018, 11, 24, 14, 44, 32, 0), result3);
    }

    @Test
    void subYears_WithLeapYear_HandlesCorrectly() {
        TimestampConverter converter = new TimestampConverter("2000-02-29-14.44.32.000000");

        LocalDateTime result = converter.subYears(1);
        assertEquals(LocalDateTime.of(1999, 2, 28, 14, 44, 32, 0), result);
    }

    @Test
    void subMonths_ReturnsNewTimestampWithSubtractedMonths() {
        TimestampConverter converter = new TimestampConverter("2020-11-24-14.44.32.000000");

        LocalDateTime result = converter.subMonths(1);
        assertEquals(LocalDateTime.of(2020, 10, 24, 14, 44, 32, 0), result);

        LocalDateTime result2 = converter.subMonths(1L);
        assertEquals(LocalDateTime.of(2020, 10, 24, 14, 44, 32, 0), result2);

        LocalDateTime result3 = converter.subMonths(new BigDecimal(1));
        assertEquals(LocalDateTime.of(2020, 10, 24, 14, 44, 32, 0), result3);
    }

    @Test
    void subMonths_WithDayOverflow_HandlesCorrectly() {
        TimestampConverter converter = new TimestampConverter("2050-12-31-14.44.32.000000");

        LocalDateTime result = converter.subMonths(1);
        assertEquals(LocalDateTime.of(2050, 11, 30, 14, 44, 32, 0), result);
    }

    @Test
    void subDays_ReturnsNewTimestampWithSubtractedDays() {
        TimestampConverter converter = new TimestampConverter("2020-11-24-14.44.32.000000");

        LocalDateTime result = converter.subDays(3);
        assertEquals(LocalDateTime.of(2020, 11, 21, 14, 44, 32, 0), result);

        LocalDateTime result2 = converter.subDays(3L);
        assertEquals(LocalDateTime.of(2020, 11, 21, 14, 44, 32, 0), result2);

        LocalDateTime result3 = converter.subDays(new BigDecimal(3));
        assertEquals(LocalDateTime.of(2020, 11, 21, 14, 44, 32, 0), result3);
    }

    @Test
    void subHours_ReturnsNewTimestampWithSubtractedHours() {
        TimestampConverter converter = new TimestampConverter("2020-11-24-13.36.00.000000");

        LocalDateTime result = converter.subHours(4);
        assertEquals(LocalDateTime.of(2020, 11, 24, 9, 36, 0, 0), result);

        LocalDateTime result2 = converter.subHours(4L);
        assertEquals(LocalDateTime.of(2020, 11, 24, 9, 36, 0, 0), result2);

        LocalDateTime result3 = converter.subHours(new BigDecimal(4));
        assertEquals(LocalDateTime.of(2020, 11, 24, 9, 36, 0, 0), result3);
    }

    @Test
    void subMinutes_ReturnsNewTimestampWithSubtractedMinutes() {
        TimestampConverter converter = new TimestampConverter("2020-11-24-13.36.00.000000");

        LocalDateTime result = converter.subMinutes(6);
        assertEquals(LocalDateTime.of(2020, 11, 24, 13, 30, 0, 0), result);

        LocalDateTime result2 = converter.subMinutes(6L);
        assertEquals(LocalDateTime.of(2020, 11, 24, 13, 30, 0, 0), result2);

        LocalDateTime result3 = converter.subMinutes(new BigDecimal(6));
        assertEquals(LocalDateTime.of(2020, 11, 24, 13, 30, 0, 0), result3);
    }

    @Test
    void subSeconds_ReturnsNewTimestampWithSubtractedSeconds() {
        TimestampConverter converter = new TimestampConverter("2020-11-24-13.36.43.000000");

        LocalDateTime result = converter.subSeconds(22);
        assertEquals(LocalDateTime.of(2020, 11, 24, 13, 36, 21, 0), result);

        LocalDateTime result2 = converter.subSeconds(22L);
        assertEquals(LocalDateTime.of(2020, 11, 24, 13, 36, 21, 0), result2);

        LocalDateTime result3 = converter.subSeconds(new BigDecimal(22));
        assertEquals(LocalDateTime.of(2020, 11, 24, 13, 36, 21, 0), result3);
    }

    @Test
    void subMSeconds_ReturnsNewTimestampWithSubtractedMicroseconds() {
        TimestampConverter converter = new TimestampConverter("2020-11-24-13.36.43.315352");

        LocalDateTime result = converter.subMSeconds(52363);
        assertEquals(LocalDateTime.of(2020, 11, 24, 13, 36, 43, 262989000), result);

        LocalDateTime result2 = converter.subMSeconds(52363L);
        assertEquals(LocalDateTime.of(2020, 11, 24, 13, 36, 43, 262989000), result2);

        LocalDateTime result3 = converter.subMSeconds(new BigDecimal(52363));
        assertEquals(LocalDateTime.of(2020, 11, 24, 13, 36, 43, 262989000), result3);
    }

    @Test
    void clear_SetsToDefaultValue() {
        TimestampConverter converter = new TimestampConverter("2020-08-14-11.28.07.123456");
        assertEquals(LocalDateTime.of(2020, 8, 14, 11, 28, 7, 123456000), converter.getTimestamp());

        converter.clear();
        assertEquals(LocalDateTime.of(1, 1, 1, 0, 0, 0, 0), converter.getTimestamp());
    }

    @Test
    void reset_RestoresCachedValue() {
        TimestampConverter converter = new TimestampConverter("2020-08-14-11.28.07.123456");
        assertEquals(LocalDateTime.of(2020, 8, 14, 11, 28, 7, 123456000), converter.getTimestamp());

        converter.cacheResetValue();
        assertEquals(LocalDateTime.of(2020, 8, 14, 11, 28, 7, 123456000), converter.getCachedTimestamp());

        converter.clear();
        assertEquals(LocalDateTime.of(1, 1, 1, 0, 0, 0, 0), converter.getTimestamp());

        converter.reset();
        assertEquals(LocalDateTime.of(2020, 8, 14, 11, 28, 7, 123456000), converter.getTimestamp());
    }

    @Test
    void toString_ReturnsFormattedString() {
        TimestampConverter converter = new TimestampConverter("2020-08-14-11.28.07.123456");
        assertEquals("2020-08-14-11.28.07.123456", converter.toString());

        TimestampConverter converter2 = new TimestampConverter("20200814112807123456", TimeStampFormatKeywords.ISO0);
        assertEquals("20200814112807123456", converter2.toString());
    }

    @Test
    void compareTo_ComparesCorrectly() {
        TimestampConverter converter1 = new TimestampConverter("2023-02-14-12.30.45.000000");
        TimestampConverter converter2 = new TimestampConverter("2024-02-14-12.30.45.000000");

        assertTrue(converter1.compareTo(converter2.getTimestamp()) < 0);
        assertTrue(converter2.compareTo(converter1.getTimestamp()) > 0);
        assertEquals(0, converter1.compareTo(converter1.getTimestamp()));
    }

    @Test
    void createFromDateAndTime_CreatesCorrectTimestamp() {
        TimestampConverter converter = new TimestampConverter();
        DateConverter date = new DateConverter("2000-03-04");
        TimeConverter time = new TimeConverter("04.05.06");

        converter.createFromDateAndTime(date, time);

        assertEquals(2000, converter.getTimestamp().getYear());
        assertEquals(Month.MARCH, converter.getTimestamp().getMonth());
        assertEquals(4, converter.getTimestamp().getDayOfMonth());
        assertEquals(4, converter.getTimestamp().getHour());
        assertEquals(5, converter.getTimestamp().getMinute());
        assertEquals(6, converter.getTimestamp().getSecond());
    }

    @Test
    void highestValue_Is24Hours() {
        LocalDateTime maxValue = TimestampConverter.HIGHEST_VALUE;
        assertEquals(10000, maxValue.getYear());
        assertEquals(1, maxValue.getMonthValue());
        assertEquals(1, maxValue.getDayOfMonth());
        assertEquals(0, maxValue.getHour());
        assertEquals(0, maxValue.getMinute());
        assertEquals(0, maxValue.getSecond());
    }

    @Test
    void lowestStringValue_IsCorrect() {
        assertEquals("0001-01-01-00.00.00.000000", TimestampConverter.LOWEST_STRING_VALUE_ISO);
    }

    @Test
    void defaultFraction_IsCorrect() {
        assertEquals(6, TimestampConverter.DEFAULT_FRACTION);
    }
}
