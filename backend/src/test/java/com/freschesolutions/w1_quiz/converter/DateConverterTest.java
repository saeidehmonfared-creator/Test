package com.freschesolutions.w1_quiz.converter;

import static com.freschesolutions.w1_quiz.converter.DateFormatKeywords.*;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import org.junit.jupiter.api.Test;

class DateConverterTest {

    @Test
    void date_WillReturnFormattedString_WhenCastToString() {
        // same format
        DateConverter date = new DateConverter("2020-02-27");
        assertEquals("2020-02-27", date.toString());
    }

    @Test
    void date_WillReturnFormattedStringInDefaultFormat_WhenCastToString() {
        // different format
        DateConverter date = new DateConverter("31.12.2050", EUR);
        assertEquals("31.12.2050", date.toString());
    }

    @Test
    void date_should_return_current_date_if_called_with_NOW() {
        LocalDate now = LocalDate.now();
        DateConverter date = new DateConverter("NOW");
        assertEquals(now, date.getLocalDate());
    }

    @Test
    void date_should_return_default_value_in_ISO() {
        DateConverter date = new DateConverter();
        assertEquals(ISO.getDefaultValue(), date.getLocalDate());
    }

    @Test
    void date_should_return_default_value_for_format() {
        DateConverter date = new DateConverter((String) null, USA);
        assertEquals(USA.getDefaultValue(), date.getLocalDate());
    }

    @Test
    void date_WillReturnISOFormat() {
        DateConverter date = new DateConverter("2020-02-27");
        assertEquals("2020-02-27", date.formatToString(ISO));
    }

    @Test
    void date_WillReturnISO0Format() {
        DateConverter date = new DateConverter("2020-02-27");
        assertEquals("20200227", date.formatToString(ISO0));
    }

    @Test
    void date_WillReturnUSAFormat() {
        DateConverter date = new DateConverter("2020-02-27");
        assertEquals("02/27/2020", date.formatToString(USA));
    }

    @Test
    void date_WillReturnUSA0Format() {
        DateConverter date = new DateConverter("2020-02-27");
        assertEquals("02272020", date.formatToString(USA0));
    }

    @Test
    void date_WillReturnEURFormat() {
        DateConverter date = new DateConverter("2020-02-27");
        assertEquals("27.02.2020", date.formatToString(EUR));
    }

    @Test
    void date_WillReturnEUR0Format() {
        DateConverter date = new DateConverter("2020-02-27");
        assertEquals("27022020", date.formatToString(EUR0));
    }

    @Test
    void date_WillReturnJISFormat() {
        DateConverter date = new DateConverter("2020-02-27");
        assertEquals("2020-02-27", date.formatToString(JIS));
    }

    @Test
    void date_WillReturnJIS0Format() {
        DateConverter date = new DateConverter("2020-02-27");
        assertEquals("20200227", date.formatToString(JIS0));
    }

    @Test
    void date_WillReturnFormattedLONGJUL() {
        DateConverter date = new DateConverter("2020-02-27");
        assertEquals("2020/058", date.formatToString(LONGJUL));
        date = new DateConverter("2020-01-01");
        assertEquals("2020/001", date.formatToString(LONGJUL));
    }

    @Test
    void date_WillReturnFormattedLONGJUL0() {
        DateConverter date = new DateConverter("2020-02-27");
        assertEquals("2020058", date.formatToString(LONGJUL0));
        date = new DateConverter("2020-01-01");
        assertEquals("2020001", date.formatToString(LONGJUL0));
    }

    @Test
    void date_WillReturnFormattedJUL() {
        DateConverter date = new DateConverter("2020-02-27");
        assertEquals("20/058", date.formatToString(JUL));
        date = new DateConverter("2020-01-01");
        assertEquals("20/001", date.formatToString(JUL));
    }

    @Test
    void date_WillReturnFormattedJUL0() {
        DateConverter date = new DateConverter("2020-02-27");
        assertEquals("20058", date.formatToString(JUL0));
        date = new DateConverter("2020-01-01");
        assertEquals("20001", date.formatToString(JUL0));
    }

    @Test
    void date_WillReturnFormattedMDY() {
        DateConverter date = new DateConverter("2020-02-27");
        assertEquals("02/27/20", date.formatToString(MDY));
    }

    @Test
    void date_WillReturnFormattedMDY0() {
        DateConverter date = new DateConverter("2020-02-27");
        assertEquals("022720", date.formatToString(MDY0));
    }

    @Test
    void date_WillReturnFormattedDMY() {
        DateConverter date = new DateConverter("2020-02-27");
        assertEquals("27/02/20", date.formatToString(DMY));
    }

    @Test
    void date_WillReturnFormattedDMY0() {
        DateConverter date = new DateConverter("2020-02-27");
        assertEquals("270220", date.formatToString(DMY0));
    }

    @Test
    void date_WillReturnFormattedYMD() {
        DateConverter date = new DateConverter("2020-02-27");
        assertEquals("20/02/27", date.formatToString(YMD));
    }

    @Test
    void date_WillReturnFormattedCYMD() {
        DateConverter date = new DateConverter("2020-02-27");
        assertEquals("120 02 27", date.formatToString(CYMD, "&"));
    }

    @Test
    void construct_ShouldWorkWith_YMD_withSpace_with_dot() {
        DateConverter actual = new DateConverter("12.10.20", DateFormatKeywords.YMD, ".");

        assertEquals("12.10.20", actual.toString());
    }

    @Test
    void date_WillReturnFormattedCYMD0() {
        DateConverter date = new DateConverter("2020-02-27");
        assertEquals("1200227", date.formatToString(CYMD0));
    }

    @Test
    void date_WillReturnFormattedCMDY() {
        DateConverter date = new DateConverter("2020-02-27");
        assertEquals("102-27-20", date.formatToString(CMDY, "-"));
    }

    @Test
    void date_WillReturnFormattedCMDY0() {
        DateConverter date = new DateConverter("2020-02-27");
        assertEquals("1022720", date.formatToString(CMDY0));
    }

    @Test
    void date_WillReturnFormattedCDMY() {
        DateConverter date = new DateConverter("2020-02-27");
        assertEquals("127-02-20", date.formatToString(CDMY, "-"));
    }

    @Test
    void date_WillReturnFormattedCDMY0() {
        DateConverter date = new DateConverter("2020-02-27");
        assertEquals("1270220", date.formatToString(CDMY0));
    }

    @Test
    void date_WillReturnFormattedYMD0() {
        DateConverter date = new DateConverter("2020-02-27");
        assertEquals("200227", date.formatToString(YMD0));
    }

    @Test
    void date_will_throw_an_exception_if_date_does_not_match_format() {
        assertThrows(DateTimeParseException.class, () -> new DateConverter("1888-02-27", CYMD));
    }

    @Test
    void copyToFormat_WillReturnDefaultFormat() {
        DateConverter date = new DateConverter("27.02.2020", EUR);
        assertEquals(LocalDate.of(2020, 2, 27), date.copyToFormat(ISO));
    }

    @Test
    void date_WillBeCreated_From_AFormatStartingWithoutAnAsterix() {
        DateConverter date = new DateConverter("20/207", JUL);

        assertEquals("20/207", date.toString());
    }

    @Test
    void date_will_throw_exception_if_invalid_format() {
        assertThrows(DateTimeParseException.class, () -> new DateConverter("20200101", USA));
    }

    @Test
    void addYears_should_return_new_date_with_added_year() {
        // Given
        DateConverter date = new DateConverter("2020-11-24");

        // When
        LocalDate result = date.addYears(2);
        LocalDate result2 = date.addYears(2L);
        LocalDate result3 = date.addYears(new BigDecimal(2));

        // Then
        assertEquals(LocalDate.of(2022, 11, 24), result);
        assertEquals(LocalDate.of(2022, 11, 24), result2);
        assertEquals(LocalDate.of(2022, 11, 24), result3);
    }

    @Test
    void addYears_should_return_new_date_with_added_year_with_no_month_overflow_for_leap_years() {
        // Given
        DateConverter date = new DateConverter("2000-02-29");

        // When
        LocalDate result = date.addYears(1);
        LocalDate result2 = date.addYears(1L);
        LocalDate result3 = date.addYears(new BigDecimal(1));

        // Then
        assertEquals(LocalDate.of(2001, 2, 28), result);
        assertEquals(LocalDate.of(2001, 2, 28), result2);
        assertEquals(LocalDate.of(2001, 2, 28), result3);
    }

    @Test
    void addMonths_should_return_new_date_with_added_month() {
        // Given
        DateConverter date = new DateConverter("2020-11-24");

        // When
        LocalDate result = date.addMonths(1);
        LocalDate result2 = date.addMonths(1L);
        LocalDate result3 = date.addMonths(new BigDecimal(1));

        // Then
        assertEquals(LocalDate.of(2020, 12, 24), result);
        assertEquals(LocalDate.of(2020, 12, 24), result2);
        assertEquals(LocalDate.of(2020, 12, 24), result3);
    }

    @Test
    void addMonths_should_return_new_date_with_added_month_with_no_month_overflow() {
        // Given
        DateConverter date = new DateConverter("2051-01-31");

        // When
        LocalDate result = date.addMonths(1);
        LocalDate result2 = date.addMonths(1L);
        LocalDate result3 = date.addMonths(new BigDecimal(1));

        // Then
        assertEquals(LocalDate.of(2051, 2, 28), result);
        assertEquals(LocalDate.of(2051, 2, 28), result2);
        assertEquals(LocalDate.of(2051, 2, 28), result3);
    }

    @Test
    void addDays_should_return_new_date_with_added_day() {
        // Given
        DateConverter date = new DateConverter("2020-11-24");

        // When
        LocalDate result = date.addDays(3);
        LocalDate result2 = date.addDays(3L);
        LocalDate result3 = date.addDays(new BigDecimal(3));

        // Then
        assertEquals(LocalDate.of(2020, 11, 27), result);
        assertEquals(LocalDate.of(2020, 11, 27), result2);
        assertEquals(LocalDate.of(2020, 11, 27), result3);
    }

    @Test
    void addDays_should_return_new_date_with_added_day_with_original_format() {
        // Given
        DateConverter date = new DateConverter("29/12/20", DMY);

        // When
        LocalDate result = date.addDays(3);
        LocalDate result2 = date.addDays(3L);
        LocalDate result3 = date.addDays(new BigDecimal(3));

        // Then
        assertEquals(LocalDate.of(2021, 1, 1), result);
        assertEquals(LocalDate.of(2021, 1, 1), result2);
        assertEquals(LocalDate.of(2021, 1, 1), result3);
    }

    @Test
    void subYears_should_return_new_date_with_substracted_year() {
        // Given
        DateConverter date = new DateConverter("2020-11-24");

        // When
        LocalDate result = date.subYears(2);

        // Then
        assertEquals(LocalDate.of(2018, 11, 24), result);
    }

    @Test
    void subYears_should_return_new_date_with_substracted_year_with_no_month_overflow_for_leap_years() {
        // Given
        DateConverter date = new DateConverter("2000-02-29");

        // When
        LocalDate result = date.subYears(1);

        // Then
        assertEquals(LocalDate.of(1999, 2, 28), result);
    }

    @Test
    void subMonths_should_return_new_date_with_substracted_month() {
        // Given
        DateConverter date = new DateConverter("2020-11-24");

        // When
        LocalDate result = date.subMonths(1);

        // Then
        assertEquals(LocalDate.of(2020, 10, 24), result);
    }

    @Test
    void subMonths_should_return_new_date_with_substracted_month_with_no_month_overflow() {
        // Given
        DateConverter date = new DateConverter("2050-12-31");

        // When
        LocalDate result = date.subMonths(1);

        // Then
        assertEquals(LocalDate.of(2050, 11, 30), result);
    }

    @Test
    void subDays_should_return_new_date_with_substracted_day() {
        // Given
        DateConverter date = new DateConverter("2020-11-24");

        // When
        LocalDate result = date.subDays(3);

        // Then
        assertEquals(LocalDate.of(2020, 11, 21), result);
    }

    @Test
    void subDays_should_return_new_date_with_substracted_day_with_original_format() {
        // Given
        DateConverter date = new DateConverter("01/01/21", DMY);

        // When
        LocalDate result = date.subDays(3);

        // Then
        assertEquals(LocalDate.of(2020, 12, 29), result);
    }

    @Test
    void addTime_should_return_timestamp_combining_date_and_time() {
        // Given
        DateConverter date = new DateConverter("2020-11-21");
        TimeConverter time = new TimeConverter("11.58.32");

        // When
        TimestampConverter result = date.addTime(time);

        // Then
        assertEquals("2020-11-21-11.58.32.000000", result.toString());
    }

    @Test
    void addTime_should_return_timestamp_combining_date_and_time_no_matter_their_format() {
        // Given
        DateConverter date = new DateConverter("21/11/20", DMY);
        TimeConverter time = new TimeConverter("11:58:32", TimeFormatKeywords.HMS);

        // When
        TimestampConverter result = date.addTime(time);

        // Then
        assertEquals("2020-11-21-11.58.32.000000", result.toString());
    }

    @Test
    void empty_date_should_throw_exception() {
        assertThrows(DateTimeException.class, () -> new DateConverter("          "));
    }

    @Test
    void test_clear_date() {
        DateConverter date = new DateConverter("2020-02-27");
        assertEquals(LocalDate.of(2020, 2, 27), date.getLocalDate());

        date.clear();

        assertEquals(new DateConverter().getLocalDate(), date.getLocalDate());
    }

    @Test
    void test_reset_date() {
        DateConverter date = new DateConverter("2020-02-27");
        assertEquals("2020-02-27", date.toString());

        date.cacheResetValue();
        assertEquals(LocalDate.of(2020, 2, 27), date.getLocalCachedDate());

        // Using clear to set another value since there is no setter in DateConverter
        date.clear();
        assertEquals(new DateConverter().getLocalDate(), date.getLocalDate());

        date.reset();
        assertEquals(LocalDate.of(2020, 2, 27), date.getLocalDate());
    }

    @Test
    void test_compareTo_LocalDate() {
        DateConverter date = new DateConverter("31.12.2050", EUR);
        LocalDate otherDate = LocalDate.of(2024, 2, 14);

        int result = date.compareTo(otherDate);
        assertTrue(result > 0);
    }

    @Test
    void construct_ShouldWorkWith_ISO_withSlash() {
        DateConverter actual = new DateConverter("2020/12/10", DateFormatKeywords.ISO, "/");
        DateConverter expected = new DateConverter("2020-12-10");

        assertEquals(expected.getLocalDate(), actual.getLocalDate());
        assertEquals("2020/12/10", actual.toString());
    }

    @Test
    void construct_ShouldWorkWith_MDY_withDash() {
        DateConverter actual = new DateConverter("12-10-20", DateFormatKeywords.MDY, "-");
        DateConverter expected = new DateConverter("2020-12-10");

        assertEquals(expected.getLocalDate(), actual.getLocalDate());
        assertEquals("12-10-20", actual.toString());
    }

    @Test
    void construct_ShouldWorkWith_MDY_withSpace() {
        DateConverter actual = new DateConverter("12 10 20", DateFormatKeywords.MDY, "&");
        DateConverter expected = new DateConverter("2020-12-10");

        assertEquals(expected.getLocalDate(), actual.getLocalDate());
        assertEquals("12 10 20", actual.toString());
    }

    @Test
    void construct_ShouldWorkWith_JUL_withSpace() {
        DateConverter actual = new DateConverter("12 123", DateFormatKeywords.JUL, "&");
        DateConverter expected = new DateConverter("2012-05-02");

        assertEquals(expected.getLocalDate(), actual.getLocalDate());
        assertEquals("12 123", actual.toString());
    }

    @Test
    void construct_ShouldWorkWith_YMD_withSpace() {
        DateConverter actual = new DateConverter("44 05 02", DateFormatKeywords.YMD, "&");
        DateConverter expected = new DateConverter("1944-05-02");

        assertEquals(expected.getLocalDate(), actual.getLocalDate());
        assertEquals("44 05 02", actual.toString());
    }

    @Test
    void format_ShouldWorkWith_CMDY_withSpace_and_Asterisk() {
        DateConverter date = new DateConverter("2021-01-04");

        assertEquals("121 01 04", date.formatToString(DateFormatKeywords.CYMD, "&"));
    }

    @Test
    void format_ShouldWorkWith_LONGJUL_withSpace_and_Asterisk() {
        DateConverter date = new DateConverter("2021-01-01");

        assertEquals("2021-001", date.formatToString(DateFormatKeywords.LONGJUL, "-"));
    }

    @Test
    void test_formatToString_with_string_format() {
        DateConverter date = new DateConverter("2020-02-27");
        assertEquals("02/27/20", date.formatToString("MDY"));
        assertEquals("02/27/20", date.formatToString("*MDY"));
        assertEquals("02/27/20", date.formatToString("MDY/"));
        assertEquals("02/27/20", date.formatToString("*MDY/"));
    }

    @Test
    void test_formatToString_with_string_format_and_separator() {
        DateConverter date = new DateConverter("2020-02-27");
        assertEquals("02-27-20", date.formatToString("MDY", "-"));
        assertEquals("02 27 20", date.formatToString("MDY", "&"));
        assertEquals("022720", date.formatToString("MDY", "0"));
    }

    @Test
    void test_copyToFormat_with_string_format() {
        DateConverter date = new DateConverter("2020-02-27");
        LocalDate result = date.copyToFormat("MDY");
        assertEquals(LocalDate.of(2020, 2, 27), result);
    }

    @Test
    void test_constructor_with_LocalDate_and_DateFormatKeywords() {
        LocalDate localDate = LocalDate.of(2020, 2, 27);
        DateConverter date = new DateConverter(localDate, EUR);
        assertEquals("27.02.2020", date.toString());
        assertEquals(localDate, date.getLocalDate());
    }

    @Test
    void test_constructor_with_LocalDate_DateFormatKeywords_and_separator() {
        LocalDate localDate = LocalDate.of(2020, 2, 27);
        DateConverter date = new DateConverter(localDate, MDY, "-");
        assertEquals("02-27-20", date.toString());
        assertEquals(localDate, date.getLocalDate());
    }

    @Test
    void test_constructor_with_LocalDate_and_string_format() {
        LocalDate localDate = LocalDate.of(2020, 2, 27);
        DateConverter date = new DateConverter(localDate, "*EUR");
        assertEquals("27.02.2020", date.toString());
        assertEquals(localDate, date.getLocalDate());
    }

    @Test
    void test_constructor_with_LocalDate_string_format_and_separator() {
        LocalDate localDate = LocalDate.of(2020, 2, 27);
        DateConverter date = new DateConverter(localDate, "*MDY", "-");
        assertEquals("02-27-20", date.toString());
        assertEquals(localDate, date.getLocalDate());
    }

    @Test
    void test_century_format_with_year_before_1900() {
        assertThrows(IllegalArgumentException.class, () -> new DateConverter("1888-02-27").formatToString(CYMD));
    }

    @Test
    void test_century_format_with_year_after_2899() {
        assertThrows(IllegalArgumentException.class, () -> new DateConverter("2900-02-27").formatToString(CYMD));
    }

    @Test
    void test_100_year_format_with_yy_interpretation() {
        // In Java, yy format is between 2000 and 2099, while in RPG is between 1940 and 2039
        DateConverter date1 = new DateConverter("01/01/20", MDY);
        assertEquals(LocalDate.of(2020, 1, 1), date1.getLocalDate());

        DateConverter date2 = new DateConverter("01/01/40", MDY);
        assertEquals(LocalDate.of(1940, 1, 1), date2.getLocalDate());

        DateConverter date3 = new DateConverter("01/01/39", MDY);
        assertEquals(LocalDate.of(2039, 1, 1), date3.getLocalDate());
    }

    @Test
    void test_constructor_with_string_and_string_format() {
        DateConverter date = new DateConverter("27.02.2020", "*EUR");
        assertEquals("27.02.2020", date.toString());
        assertEquals(LocalDate.of(2020, 2, 27), date.getLocalDate());
    }

    @Test
    void test_formatSeparator_preserved() {
        DateConverter date1 = new DateConverter("02-27-20", MDY, "-");
        assertEquals("-", date1.getFormatSeparator());
        assertEquals("02-27-20", date1.toString());

        DateConverter date2 = new DateConverter("02 27 20", MDY, "&");
        assertEquals("&", date2.getFormatSeparator());
        assertEquals("02 27 20", date2.toString());
    }

    @Test
    void test_format_separator_replacement() {
        DateConverter date = new DateConverter("2020-02-27");

        // Test & replacement with space
        assertEquals("2020 02 27", date.formatToString(ISO, "&"));

        // Test 0 replacement with empty string
        assertEquals("20200227", date.formatToString(ISO, "0"));

        // Test custom separator
        assertEquals("2020/02/27", date.formatToString(ISO, "/"));
    }

    @Test
    void test_getters() {
        DateConverter date = new DateConverter("27-02-2020", EUR, "-");
        assertEquals(LocalDate.of(2020, 2, 27), date.getLocalDate());
        assertEquals(EUR, date.getFormat());
        assertEquals("-", date.getFormatSeparator());
    }

    @Test
    void test_equals_and_hashCode() {
        DateConverter date1 = new DateConverter("2020-02-27");
        DateConverter date2 = new DateConverter("2020-02-27");
        DateConverter date3 = new DateConverter("2020-02-28");

        assertEquals(date1, date2);
        assertNotEquals(date1, date3);
        assertEquals(date1.hashCode(), date2.hashCode());
    }
}
