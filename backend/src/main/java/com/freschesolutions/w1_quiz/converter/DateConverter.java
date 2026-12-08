package com.freschesolutions.w1_quiz.converter;

import static com.freschesolutions.w1_quiz.converter.DateFormatKeywords.*;

import java.math.BigDecimal;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

import org.apache.commons.lang3.StringUtils;

import lombok.Data;

/**
 * @see <a href=https://www.ibm.com/support/knowledgecenter/ssw_ibm_i_74/rzasd/ddate.htm>ddate</a>
 */
@Data
public class DateConverter implements Comparable<LocalDate> {
    public static final String NOW = "NOW";

    private LocalDate localDate;
    private final DateFormatKeywords format;
    private final String formatSeparator;
    private LocalDate localCachedDate;

    public DateConverter() {
        this.format = ISO;
        this.localDate = ISO.getDefaultValue();
        this.formatSeparator = null;
    }

    public DateConverter(String date) {
        this(date, ISO);
    }

    public DateConverter(LocalDate localDate, DateFormatKeywords format) {
        this.localDate = localDate;
        this.format = format;
        this.formatSeparator = null;
    }

    public DateConverter(LocalDate localDate, DateFormatKeywords format, String separator) {
        this.localDate = localDate;
        this.format = format;
        this.formatSeparator = separator;
    }

    public DateConverter(LocalDate localDate, String format) {
        this.localDate = localDate;
        this.format = DateFormatKeywords.parse(format);
        this.formatSeparator = DateFormatKeywords.getSeparator(format);
    }

    public DateConverter(LocalDate localDate, String format, String separator) {
        this.localDate = localDate;
        this.format = DateFormatKeywords.parse(format);
        this.formatSeparator = separator;
    }

    public DateConverter(String date, DateFormatKeywords format) {
        this(date, format, null);
    }

    public DateConverter(String date, DateFormatKeywords format, String separator) {
        this.format = format;
        String rawFormatLabel = format.getLabel() + (separator != null ? separator : StringUtils.EMPTY);
        if (Objects.isNull(date)) {
            this.localDate = format.getDefaultValue();
        } else if (StringUtils.isBlank(date)) {
            throw new DateTimeException("Invalid value for date: " + date);
        } else if (NOW.equals(date)) {
            this.localDate = LocalDate.now();
        } else {
            String formatPattern = format.getPattern();
            if (separator != null) {
                formatPattern = parseAndReturnPattern(rawFormatLabel);
            }
            if (ONE_HUNDRED_YEARS_MAX_FORMAT.contains(format)) {
                // In java, yy format is between 2000 and 2099, while in RPG is between 1940 and 2039
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern(formatPattern);
                LocalDate localDateValue = formatter.parse(date, LocalDate::from);
                this.localDate = localDateValue.getYear() > 2039 ? localDateValue.minusYears(100) : localDateValue;
            } else if (CENTURY_FORMATS.contains(format)) {
                // C symbol is not supported by DateTimeFormatter, so we have to offset year
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern(formatPattern.substring(1));
                LocalDate localDateValue = formatter.parse(date.substring(1), LocalDate::from);
                int centuryOffSet = Integer.parseInt(date.substring(0, 1)) - 1;
                this.localDate = localDateValue.plusYears(centuryOffSet * 100L);
            } else {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern(formatPattern);
                this.localDate = formatter.parse(date, LocalDate::from);
            }
        }
        this.formatSeparator = separator;
    }

    public DateConverter(String date, String format) {
        this(date, DateFormatKeywords.parse(format), DateFormatKeywords.getSeparator(format));
    }

    public LocalDate addYears(long years) {
        LocalDate newDate = this.localDate.plusYears(years);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(ISO.getPattern());
        return new DateConverter(newDate.format(formatter)).copyToFormat(this.format, this.getFormatSeparator());
    }

    public LocalDate addYears(BigDecimal years) {
        return this.addYears(years.longValue());
    }

    public LocalDate addMonths(long months) {
        LocalDate newDate = this.localDate.plusMonths(months);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(ISO.getPattern());
        return new DateConverter(newDate.format(formatter)).copyToFormat(this.format, this.getFormatSeparator());
    }

    public LocalDate addMonths(BigDecimal months) {
        return this.addMonths(months.longValue());
    }

    public LocalDate addDays(long days) {
        LocalDate newDate = this.localDate.plusDays(days);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(ISO.getPattern());
        return new DateConverter(newDate.format(formatter)).copyToFormat(this.format, this.getFormatSeparator());
    }

    public LocalDate addDays(BigDecimal days) {
        return this.addDays(days.longValue());
    }

    public LocalDate subYears(long years) {
        LocalDate newDate = this.localDate.minusYears(years);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(ISO.getPattern());
        return new DateConverter(newDate.format(formatter)).copyToFormat(this.format, this.formatSeparator);
    }

    public LocalDate subMonths(long months) {
        LocalDate newDate = this.localDate.minusMonths(months);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(ISO.getPattern());
        return new DateConverter(newDate.format(formatter)).copyToFormat(this.format, this.formatSeparator);
    }

    public LocalDate subDays(long days) {
        LocalDate newDate = this.localDate.minusDays(days);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(ISO.getPattern());
        return new DateConverter(newDate.format(formatter)).copyToFormat(this.format, this.formatSeparator);
    }

    public TimestampConverter addTime(TimeConverter time) {
        return new TimestampConverter(
                this.formatToString(ISO) + "-" + time.formatToString(TimeFormatKeywords.ISO, this.formatSeparator));
    }

    public String formatToString(DateFormatKeywords format) {

        String result;
        if (CENTURY_FORMATS.contains(format)) {
            DateTimeFormatter formatter =
                    DateTimeFormatter.ofPattern(format.getPattern().substring(1));
            result = getCentury() + formatter.format(this.localDate);
        } else {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format.getPattern());
            result = this.localDate.format(formatter);
        }

        return result;
    }

    public String formatToString(String format) {
        return this.formatToString(parse(format), getSeparator(format));
    }

    public String formatToString(DateFormatKeywords format, String separator) {
        if (separator == null) {
            return this.formatToString(format);
        } else {
            String replacement;
            if ("&".equals(separator)) {
                replacement = " ";
            } else if ("0".equals(separator)) {
                replacement = "";
            } else {
                replacement = separator;
            }

            String result = formatToString(format);
            for (String s : format.getSeparators()) {
                result = result.replace(s, replacement);
            }

            return result;
        }
    }

    public String formatToString(String format, String separator) {
        return this.formatToString(parse(format), separator);
    }

    public LocalDate copyToFormat(DateFormatKeywords format) {
        return this.copyToFormat(format, null);
    }

    public LocalDate copyToFormat(DateFormatKeywords format, String separator) {
        return new DateConverter(this.formatToString(format, separator), format, separator).getLocalDate();
    }

    public LocalDate copyToFormat(String format) {
        return new DateConverter(
                        this.formatToString(format),
                        DateFormatKeywords.parse(format),
                        DateFormatKeywords.getSeparator(format))
                .getLocalDate();
    }

    private int getCentury() {
        int century = this.localDate.getYear() / 100 - 19;
        if (century < 0 || century >= 10) {
            throw new IllegalArgumentException("Century " + century + " out of bounds.");
        }
        return century;
    }

    public void clear() {
        this.localDate = ISO.getDefaultValue();
    }

    public void reset() {
        this.localDate = this.localCachedDate;
    }

    public void cacheResetValue() {
        this.localCachedDate = this.localDate;
    }

    @Override
    public String toString() {
        return this.formatToString(this.format, formatSeparator);
    }

    @Override
    public int compareTo(LocalDate o) {
        return this.localDate.compareTo(o);
    }
}
