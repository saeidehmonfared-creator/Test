package com.freschesolutions.w1_quiz.converter;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.DateTimeException;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;

class TimeConverterTest {

    @Test
    void time_WillReturnFormattedString_WhenCastToString() {
        TimeConverter time = new TimeConverter("12.34.56");

        assertEquals("12.34.56", time.toString());
    }

    @Test
    void time_WillReturnUSADate_WhenCreated() {
        TimeConverter time = new TimeConverter("12:34 PM", TimeFormatKeywords.USA);

        assertEquals("12:34 PM", time.toString());
        assertEquals("12.34.00", time.formatToString(TimeFormatKeywords.EUR));
    }

    @Test
    void time_should_return_current_time_if_called_with_NOW() {
        LocalTime now = LocalTime.now();
        TimeConverter time = new TimeConverter("NOW");
        assertEquals(now.withNano(0), time.getLocalTime().withNano(0));
    }

    @Test
    void time_should_return_default_value_in_ISO() {
        TimeConverter time = new TimeConverter();
        assertEquals(LocalTime.MIDNIGHT, time.getLocalTime());
    }

    @Test
    void time_WillReturnFormattedString_WhenCastToString_WithCorrectNumberOfDigits() {
        TimeConverter time = new TimeConverter("12.34.01");
        assertEquals("12.34.01", time.toString());
    }

    @Test
    void time_WillReturnFormattedStringInEURFormat_WhenCastToString() {
        TimeConverter time = new TimeConverter("12.34.56", TimeFormatKeywords.EUR);
        assertEquals("12.34.56", time.toString());
    }

    @Test
    void time_WillReturnISOFormat() {
        TimeConverter time = new TimeConverter("12:34:56", TimeFormatKeywords.HMS);
        assertEquals("12.34.56", time.formatToString(TimeFormatKeywords.ISO));
    }

    @Test
    void time_WillReturnISO0Format() {
        TimeConverter time = new TimeConverter("12:34:56", TimeFormatKeywords.HMS);
        assertEquals("123456", time.formatToString(TimeFormatKeywords.ISO0));
    }

    @Test
    void time_WillReturnEURFormat() {
        TimeConverter time = new TimeConverter("12:34:56", TimeFormatKeywords.JIS);
        assertEquals("12.34.56", time.formatToString(TimeFormatKeywords.EUR));
    }

    @Test
    void time_WillReturnEUR0Format() {
        TimeConverter time = new TimeConverter("12:34:56", TimeFormatKeywords.JIS);
        assertEquals("123456", time.formatToString(TimeFormatKeywords.EUR0));
    }

    @Test
    void time_WillReturnUSAFormat() {
        TimeConverter time = new TimeConverter("08:34:56", TimeFormatKeywords.HMS);
        assertEquals("08:34 AM", time.formatToString(TimeFormatKeywords.USA));
        TimeConverter anotherTime = new TimeConverter("13:34:56", TimeFormatKeywords.HMS);
        assertEquals("01:34 PM", anotherTime.formatToString(TimeFormatKeywords.USA));
    }

    @Test
    void time_WillReturnJISFormat() {
        TimeConverter time = new TimeConverter("12.34.56");
        assertEquals("12:34:56", time.formatToString(TimeFormatKeywords.JIS));
    }

    @Test
    void time_WillReturnJIS0Format() {
        TimeConverter time = new TimeConverter("12.34.56");
        assertEquals("123456", time.formatToString(TimeFormatKeywords.JIS0));
    }

    @Test
    void time_WillReturnHMSFormat() {
        TimeConverter time = new TimeConverter("12.34.56");
        assertEquals("12:34:56", time.formatToString(TimeFormatKeywords.HMS));
    }

    @Test
    void time_WillReturnHMS0Format() {
        TimeConverter time = new TimeConverter("12.34.56");
        assertEquals("123456", time.formatToString(TimeFormatKeywords.HMS0));
    }

    @Test
    void formatHMS_WillReturnHMSFormat_withCustomSeparator() {
        TimeConverter time = new TimeConverter("12.34.56");
        assertEquals("12 34 56", time.formatToString(TimeFormatKeywords.HMS, "&"));
    }

    @Test
    void copyToFormat_WillReturnDefaultFormat() {
        TimeConverter time = new TimeConverter("12.34.56", TimeFormatKeywords.EUR);
        LocalTime result = time.copyToFormat(TimeFormatKeywords.ISO);
        assertEquals(LocalTime.of(12, 34, 56), result);
    }

    @Test
    void time_WillBeCreated_From_ARandomFormat_EndingWith_zeroes() {
        TimeConverter time = new TimeConverter("00.01.00", TimeFormatKeywords.ISO);

        assertEquals("00.01.00", time.formatToString(TimeFormatKeywords.ISO));
    }

    @Test
    void addHours_should_return_new_time_with_added_hours() {
        // Given
        TimeConverter time = new TimeConverter("13.36.00");

        // When
        LocalTime result = time.addHours(4);
        LocalTime result2 = time.addHours(4L);
        LocalTime result3 = time.addHours(new BigDecimal(4));

        // Then
        assertEquals(LocalTime.of(17, 36, 0), result);
        assertEquals(LocalTime.of(17, 36, 0), result2);
        assertEquals(LocalTime.of(17, 36, 0), result3);
    }

    @Test
    void addMinutes_should_return_new_time_with_added_minutes() {
        // Given
        TimeConverter time = new TimeConverter("14.04.00");

        // When
        LocalTime result = time.addMinutes(6);
        LocalTime result2 = time.addMinutes(6L);
        LocalTime result3 = time.addMinutes(new BigDecimal(6));

        // Then
        assertEquals(LocalTime.of(14, 10, 0), result);
        assertEquals(LocalTime.of(14, 10, 0), result2);
        assertEquals(LocalTime.of(14, 10, 0), result3);
    }

    @Test
    void addSeconds_should_return_new_time_with_added_seconds() {
        // Given
        TimeConverter time = new TimeConverter("14.09.13");

        // When
        LocalTime result = time.addSeconds(36);
        LocalTime result2 = time.addSeconds(36L);
        LocalTime result3 = time.addSeconds(new BigDecimal(36));

        // Then
        assertEquals(LocalTime.of(14, 9, 49), result);
        assertEquals(LocalTime.of(14, 9, 49), result2);
        assertEquals(LocalTime.of(14, 9, 49), result3);
    }

    @Test
    void subHours_should_return_new_time_with_substracted_hours() {
        // Given
        TimeConverter time = new TimeConverter("13.36.00");

        // When
        LocalTime result = time.subHours(4);
        LocalTime result2 = time.subHours(4L);
        LocalTime result3 = time.subHours(new BigDecimal(4));

        // Then
        assertEquals(LocalTime.of(9, 36, 0), result);
        assertEquals(LocalTime.of(9, 36, 0), result2);
        assertEquals(LocalTime.of(9, 36, 0), result3);
    }

    @Test
    void subMinutes_should_return_new_time_with_substracted_minutes() {
        // Given
        TimeConverter time = new TimeConverter("14.23.00");

        // When
        LocalTime result = time.subMinutes(6);
        LocalTime result2 = time.subMinutes(6L);
        LocalTime result3 = time.subMinutes(new BigDecimal(6));

        // Then
        assertEquals(LocalTime.of(14, 17, 0), result);
        assertEquals(LocalTime.of(14, 17, 0), result2);
        assertEquals(LocalTime.of(14, 17, 0), result3);
    }

    @Test
    void subSeconds_should_return_new_time_with_substracted_seconds() {
        // Given
        TimeConverter time = new TimeConverter("14.09.43");

        // When
        LocalTime result = time.subSeconds(36);
        LocalTime result2 = time.subSeconds(36L);
        LocalTime result3 = time.subSeconds(new BigDecimal(36));

        // Then
        assertEquals(LocalTime.of(14, 9, 7), result);
        assertEquals(LocalTime.of(14, 9, 7), result2);
        assertEquals(LocalTime.of(14, 9, 7), result3);
    }

    @Test
    void addDate_should_return_timestamp_combining_date_and_time() {
        // Given
        DateConverter date = new DateConverter("2020-11-21");
        TimeConverter time = new TimeConverter("11.58.32");

        // When
        TimestampConverter result = time.addDate(date);

        // Then
        assertEquals("2020-11-21-11.58.32.000000", result.toString());
    }

    @Test
    void addDate_should_return_timestamp_combining_date_and_time_no_matter_their_format() {
        // Given
        DateConverter date = new DateConverter("21/11/20", DateFormatKeywords.DMY);
        TimeConverter time = new TimeConverter("11:58:32", TimeFormatKeywords.HMS);

        // When
        TimestampConverter result = time.addDate(date);

        // Then
        assertEquals("2020-11-21-11.58.32.000000", result.toString());
    }

    @Test
    void compareTo_same_time() {
        TimeConverter time1 = new TimeConverter("11.11.11");
        TimeConverter time2 = new TimeConverter("11.11.11");
        LocalTime localTime2 = LocalTime.of(11, 11, 11);

        assertEquals(0, time1.compareTo(localTime2));
        assertEquals(0, time1.compareTo(time2.getLocalTime()));
    }

    @Test
    void compareTo_0_and_24_hours_should_be_different() {
        TimeConverter timeZeroHours = new TimeConverter("00.00.00");
        TimeConverter time24Hours = new TimeConverter("24.00.00");

        assertFalse(timeZeroHours.compareTo(time24Hours.getLocalTime()) < 0);
    }

    @Test
    void compareTo_0_and_0_hours_should_be_same() {
        TimeConverter timeZeroHours = new TimeConverter("00.00.00");
        TimeConverter timeZeroHours2 = new TimeConverter("00.00.00");

        assertEquals(0, timeZeroHours.compareTo(timeZeroHours2.getLocalTime()));
    }

    @Test
    void compareTo_23_hours_plus_one_should_be_midnight() {
        TimeConverter timeZeroHours = new TimeConverter("00.00.00");
        TimeConverter time24Hours = new TimeConverter("24.00.00");
        TimeConverter time23Hours = new TimeConverter("23.00.00");
        LocalTime calculatedTime = time23Hours.addHours(1);

        assertEquals(0, timeZeroHours.compareTo(calculatedTime));
        assertTrue(time24Hours.compareTo(calculatedTime) > 0);
    }

    @Test
    void compareTo_0_and_24_after_substraction_should_be_equal() {
        TimeConverter timeZeroHours = new TimeConverter("00.00.00");
        TimeConverter time24Hours = new TimeConverter("24.00.00");
        TimeConverter time1Hours = new TimeConverter("01.00.00");
        LocalTime calculatedZeroHoursTime = time1Hours.subHours(1);

        assertEquals(0, timeZeroHours.compareTo(calculatedZeroHoursTime));
        assertTrue(time24Hours.compareTo(calculatedZeroHoursTime) > 0);
    }

    @Test
    void test_clear_time() {
        TimeConverter time = new TimeConverter("12.34.56");
        assertEquals(LocalTime.of(12, 34, 56), time.getLocalTime());

        time.clear();

        assertEquals(LocalTime.MIDNIGHT, time.getLocalTime());
    }

    @Test
    void test_reset_time() {
        TimeConverter time = new TimeConverter("12.34.56");
        assertEquals(LocalTime.of(12, 34, 56), time.getLocalTime());
        time.cacheResetValue();
        assertEquals(LocalTime.of(12, 34, 56), time.getLocalCachedTime());

        // Use clear to set another value to test the reset operation
        time.clear();
        assertEquals(LocalTime.MIDNIGHT, time.getLocalTime());
        time.reset();
        assertNotEquals(LocalTime.MIDNIGHT, time.getLocalTime());
        assertEquals(LocalTime.of(12, 34, 56), time.getLocalTime());
    }

    @Test
    void test_TimeFormatKeywords_parse_functionality() {
        TimeFormatKeywords format = TimeFormatKeywords.parse("HMS");
        assertEquals(TimeFormatKeywords.HMS, format);
        format = TimeFormatKeywords.parse("HMS.");
        assertEquals(TimeFormatKeywords.HMS, format);
        format = TimeFormatKeywords.parse("*HMS");
        assertEquals(TimeFormatKeywords.HMS, format);
        format = TimeFormatKeywords.parse("*HMS.");
        assertEquals(TimeFormatKeywords.HMS, format);
        format = TimeFormatKeywords.parse("HH:mm:ss");
        assertEquals(TimeFormatKeywords.HMS, format);
    }

    @Test
    void test_TimeFormatKeywords_parseAndReturnPattern_functionality() {
        String format = TimeFormatKeywords.parseAndReturnPattern("HMS");
        assertEquals("HH:mm:ss", format);
        format = TimeFormatKeywords.parseAndReturnPattern("HMS:");
        assertEquals("HH:mm:ss", format);
        format = TimeFormatKeywords.parseAndReturnPattern("*HMS");
        assertEquals("HH:mm:ss", format);
        format = TimeFormatKeywords.parseAndReturnPattern("HH.mm.ss");
        assertEquals("HH.mm.ss", format);
        format = TimeFormatKeywords.parseAndReturnPattern("*HMS&");
        assertEquals("HH mm ss", format);
        format = TimeFormatKeywords.parseAndReturnPattern("*HMS0");
        assertEquals("HHmmss", format);
    }

    @Test
    void test_TimeFormatKeywords_getSeparator_functionality() {
        String separator = TimeFormatKeywords.getSeparator("HMS");
        assertNull(separator);
        separator = TimeFormatKeywords.getSeparator("HMS.");
        assertEquals(".", separator);
        separator = TimeFormatKeywords.getSeparator("*HMS&");
        assertEquals("&", separator);
        separator = TimeFormatKeywords.getSeparator("*HMS:");
        assertEquals(":", separator);
        separator = TimeFormatKeywords.getSeparator("HH:mm:ss");
        assertNull(separator);
    }

    @Test
    void time_WillThrowException_WhenCreatedWithBlankString() {
        assertThrows(DateTimeException.class, () -> new TimeConverter(""));
        assertThrows(DateTimeException.class, () -> new TimeConverter("   "));
    }

    @Test
    void time_WillReturnMidnight_WhenCreatedWithNull() {
        TimeConverter time = new TimeConverter(null);
        assertEquals(LocalTime.MIDNIGHT, time.getLocalTime());
    }

    @Test
    void time_With24Hours_ShouldBeHighestValue() {
        TimeConverter time24 = new TimeConverter("24.00.00");
        assertTrue(time24.isHighestValue());
        assertEquals("24.00.00", time24.toString());
    }

    @Test
    void time_With24Hours_ShouldFormat_Correctly_InDifferentFormats() {
        TimeConverter time24 = new TimeConverter("24.00.00");

        assertEquals("24.00.00", time24.formatToString(TimeFormatKeywords.USA));
        assertEquals("24.00.00", time24.formatToString(TimeFormatKeywords.ISO));
        assertEquals("24.00.00", time24.formatToString(TimeFormatKeywords.ISO0));
        assertEquals("24.00.00", time24.formatToString(TimeFormatKeywords.JIS));
    }

    @Test
    void constructor_WithLocalTime_ShouldCreateCorrectTime() {
        LocalTime localTime = LocalTime.of(14, 30, 45);
        TimeConverter time = new TimeConverter(localTime, TimeFormatKeywords.ISO);

        assertEquals(localTime, time.getLocalTime());
        assertEquals("14.30.45", time.toString());
    }

    @Test
    void constructor_WithLocalTimeAndSeparator_ShouldCreateCorrectTime() {
        LocalTime localTime = LocalTime.of(14, 30, 45);
        TimeConverter time = new TimeConverter(localTime, TimeFormatKeywords.HMS, ":");

        assertEquals(localTime, time.getLocalTime());
        assertEquals("14:30:45", time.toString());
    }

    @Test
    void formatToString_WithStringFormat_ShouldWork() {
        TimeConverter time = new TimeConverter("12.34.56");
        assertEquals("12:34:56", time.formatToString("HMS"));
        assertEquals("12:34:56", time.formatToString("*HMS"));
    }

    @Test
    void copyToFormat_WithStringFormat_ShouldWork() {
        TimeConverter time = new TimeConverter("12.34.56");
        LocalTime result = time.copyToFormat("HMS");
        assertEquals(LocalTime.of(12, 34, 56), result);
    }

    @Test
    void compareTo_24Hours_ShouldBeGreaterThan_00Hours() {
        TimeConverter time24 = new TimeConverter("24.00.00");
        LocalTime midnight = LocalTime.MIDNIGHT;

        assertTrue(time24.compareTo(midnight) > 0);
    }

    @Test
    void equals_and_hashCode_ShouldWorkCorrectly() {
        TimeConverter time1 = new TimeConverter("12.34.56");
        TimeConverter time2 = new TimeConverter("12.34.56");
        TimeConverter time3 = new TimeConverter("12.34.57");

        assertEquals(time1, time2);
        assertNotEquals(time1, time3);
        assertEquals(time1.hashCode(), time2.hashCode());
    }

    @Test
    void formatToString_WithCustomSeparator_Zero_ShouldRemoveSeparators() {
        TimeConverter time = new TimeConverter("12.34.56");
        assertEquals("123456", time.formatToString(TimeFormatKeywords.HMS, "0"));
    }

    @Test
    void formatToString_WithCustomSeparator_NonZero_ShouldReplaceSeparators() {
        TimeConverter time = new TimeConverter("12.34.56");
        assertEquals("12-34-56", time.formatToString(TimeFormatKeywords.HMS, "-"));
    }
}
