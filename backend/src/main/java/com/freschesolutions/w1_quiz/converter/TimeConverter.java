package com.freschesolutions.w1_quiz.converter;

import static com.freschesolutions.w1_quiz.converter.TimeFormatKeywords.*;

import java.math.BigDecimal;
import java.time.DateTimeException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;
import java.util.Locale;
import java.util.Objects;

import org.apache.commons.lang3.StringUtils;

import lombok.Data;

/**
 * @see <a href=https://www.ibm.com/support/knowledgecenter/ssw_ibm_i_74/rzasd/dtime.htm>dtime</a>
 */
@Data
public class TimeConverter implements Comparable<LocalTime> {

    public static final String NOW = "NOW";
    public static final String LOWEST_STRING_VALUE_ISO = "00.00.00";
    // Enforce right format for am-pm-of-day in USA format
    private static final Locale locale = Locale.US;

    private final TimeFormatKeywords format;
    private final String formatSeparator;
    private LocalTime localTime;
    private LocalTime localCachedTime;
    private boolean highestValue = false;

    public TimeConverter() {
        this.format = ISO;
        this.localTime = LocalTime.MIDNIGHT;
        this.formatSeparator = null;
    }

    public TimeConverter(String time) {
        this(time, ISO);
    }

    public TimeConverter(LocalTime localTime, TimeFormatKeywords format) {
        this.localTime = localTime;
        this.format = format;
        this.formatSeparator = null;
    }

    public TimeConverter(LocalTime localTime, TimeFormatKeywords format, String separator) {
        this.localTime = localTime;
        this.format = format;
        this.formatSeparator = separator;
    }

    public TimeConverter(String time, TimeFormatKeywords format) {
        this(time, format, null);
    }

    public TimeConverter(String time, TimeFormatKeywords format, String separator) {
        this.format = format;
        String rawFormatLabel = format.getLabel();
        String formatPattern = format.getPattern();
        this.formatSeparator = separator;
        if (Objects.isNull(time)) {
            this.localTime = LocalTime.MIDNIGHT;
        } else if (StringUtils.isBlank(time)) {
            throw new DateTimeException("Invalid value for time: " + time);
        } else if (NOW.equals(time)) {
            this.localTime = LocalTime.now();
        } else {
            if (separator != null) {
                rawFormatLabel += separator;
                formatPattern = TimeFormatKeywords.parseAndReturnPattern(rawFormatLabel);
            }
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(formatPattern, locale);
            TemporalAccessor temporalAccessor = formatter.parse(time);
            this.highestValue =
                    temporalAccessor.query(DateTimeFormatter.parsedExcessDays()).getDays() > 0;
            this.localTime = LocalTime.from(temporalAccessor);
        }
    }

    public LocalTime addHours(long hours) {
        LocalTime newTime = this.localTime.plusHours(hours);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(ISO.getPattern());
        return new TimeConverter(newTime.format(formatter)).copyToFormat(format, formatSeparator);
    }

    public LocalTime addHours(BigDecimal hours) {
        return this.addHours(hours.longValue());
    }

    public LocalTime addMinutes(long minutes) {
        LocalTime newTime = this.localTime.plusMinutes(minutes);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(ISO.getPattern());
        return new TimeConverter(newTime.format(formatter)).copyToFormat(format, formatSeparator);
    }

    public LocalTime addMinutes(BigDecimal minutes) {
        return this.addMinutes(minutes.longValue());
    }

    public LocalTime addSeconds(long seconds) {
        LocalTime newTime = this.localTime.plusSeconds(seconds);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(ISO.getPattern());
        return new TimeConverter(newTime.format(formatter)).copyToFormat(format, formatSeparator);
    }

    public LocalTime addSeconds(BigDecimal seconds) {
        return this.addSeconds(seconds.longValue());
    }

    public LocalTime subHours(long hours) {
        LocalTime newTime = this.localTime.minusHours(hours);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(ISO.getPattern());
        return new TimeConverter(newTime.format(formatter)).copyToFormat(format, formatSeparator);
    }

    public LocalTime subHours(BigDecimal hours) {
        return this.subHours(hours.longValue());
    }

    public LocalTime subMinutes(long minutes) {
        LocalTime newTime = this.localTime.minusMinutes(minutes);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(ISO.getPattern());
        return new TimeConverter(newTime.format(formatter)).copyToFormat(format, formatSeparator);
    }

    public LocalTime subMinutes(BigDecimal minutes) {
        return this.subMinutes(minutes.longValue());
    }

    public LocalTime subSeconds(long seconds) {
        LocalTime newTime = this.localTime.minusSeconds(seconds);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(ISO.getPattern());
        return new TimeConverter(newTime.format(formatter)).copyToFormat(format, formatSeparator);
    }

    public LocalTime subSeconds(BigDecimal seconds) {
        return this.subSeconds(seconds.longValue());
    }

    public TimestampConverter addDate(DateConverter date) {
        return new TimestampConverter(date.formatToString(DateFormatKeywords.ISO) + "-" + this.formatToString(ISO));
    }

    public String formatToString(String format) {
        return this.formatToString(TimeFormatKeywords.parse(format), getSeparator(format));
    }

    public String formatToString(TimeFormatKeywords format) {
        if (isHighestValue()) {
            return getHighestTimeString();
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format.getPattern(), locale);
        return this.localTime.format(formatter);
    }

    public String formatToString(TimeFormatKeywords format, String separator) {
        if (separator == null) {
            return this.formatToString(format);
        }
        if (isHighestValue()) {
            return getHighestTimeString(separator);
        }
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

    private String getHighestTimeString() {
        return getHighestTimeString(null);
    }

    /**
     * In RPG, midnight can be expressed as either 00 or 24. This is used to express 24:00:00
     * manually.
     */
    private String getHighestTimeString(String separator) {
        return switch (format) {
            case USA -> "12:00 AM";
            case ISO -> "24.00.00";
            case ISO0 -> "240000";
            case JIS -> "24:00:00";
            case HMS -> "24:00:00".replace(":", separator);
            default -> throw new IllegalArgumentException("Unsupported Time format: " + format);
        };
    }

    public LocalTime copyToFormat(String format) {
        return new TimeConverter(
                        this.formatToString(format),
                        TimeFormatKeywords.parse(format),
                        TimeFormatKeywords.getSeparator(format))
                .localTime;
    }

    public LocalTime copyToFormat(TimeFormatKeywords format) {
        return new TimeConverter(this.formatToString(format), format).localTime;
    }

    public LocalTime copyToFormat(TimeFormatKeywords format, String separator) {
        return new TimeConverter(this.formatToString(format, separator), format, separator).localTime;
    }

    public void clear() {
        this.localTime = LocalTime.MIDNIGHT;
    }

    public void reset() {
        this.localTime = this.localCachedTime;
    }

    public void cacheResetValue() {
        this.localCachedTime = this.localTime;
    }

    @Override
    public String toString() {
        return this.formatToString(this.format, formatSeparator);
    }

    @Override
    public int compareTo(LocalTime o) {
        int diff = this.localTime.compareTo(o);

        // If times are equal (both midnight) and this represents 24:00:00
        if (diff == 0 && this.highestValue && o.equals(LocalTime.MIDNIGHT)) {
            // 24:00:00 is considered greater than 00:00:00
            return 1;
        }

        return diff;
    }
}
