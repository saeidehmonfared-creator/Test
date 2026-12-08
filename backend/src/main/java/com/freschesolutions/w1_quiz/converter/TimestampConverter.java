package com.freschesolutions.w1_quiz.converter;

import static com.freschesolutions.w1_quiz.converter.TimeStampFormatKeywords.*;
import static java.time.temporal.ChronoUnit.MICROS;

import java.math.BigDecimal;
import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

import org.apache.commons.lang3.StringUtils;

import lombok.Data;

/**
 * @see <a href=https://www.ibm.com/support/knowledgecenter/ssw_ibm_i_74/rzasd/dtimes.htm>dtimes</a>
 */
@Data
public class TimestampConverter implements Comparable<LocalDateTime> {

    public static final String NOW = "NOW";
    public static final Integer DEFAULT_FRACTION = 6;

    public static final LocalDateTime DEFAULT_VALUE = LocalDateTime.of(1, 1, 1, 0, 0, 0, 0);
    public static final LocalDateTime HIGHEST_VALUE = LocalDateTime.of(10000, 1, 1, 0, 0, 0, 0);

    public static final String LOWEST_STRING_VALUE_ISO = "0001-01-01-00.00.00.000000";
    private static final String HIGHEST_STRING_VALUE_ISO = "9999-12-31-24.00.00.000000";
    private static final String HIGHEST_STRING_VALUE_ISO0 = "99991231240000000000";

    private LocalDateTime timestamp;
    private LocalDateTime cachedTimestamp;

    private final TimeStampFormatKeywords format;

    private final int numOfDecimals;

    public TimestampConverter() {
        this(null, ISO, DEFAULT_FRACTION);
    }

    public TimestampConverter(String timeStamp) {
        this(timeStamp, ISO, DEFAULT_FRACTION);
    }

    public TimestampConverter(LocalDateTime localDateTime, int numOfDecimals) {
        this.timestamp = localDateTime;
        this.format = ISO;
        this.numOfDecimals = numOfDecimals;
    }

    public TimestampConverter(String timeStamp, TimeStampFormatKeywords format) {
        this(timeStamp, format, DEFAULT_FRACTION);
    }

    public TimestampConverter(String timeStamp, int numOfDecimals) {
        this(timeStamp, ISO, numOfDecimals);
    }

    public TimestampConverter(String timeStamp, TimeStampFormatKeywords format, int numOfDecimals) {
        this.format = format;
        this.numOfDecimals = numOfDecimals;
        if (Objects.isNull(timeStamp)) {
            this.timestamp = DEFAULT_VALUE;
        } else if (timeStamp.equals(getHighestTimeStampString(format, numOfDecimals))) {
            this.timestamp = HIGHEST_VALUE;
        } else if (StringUtils.isBlank(timeStamp)) {
            throw new DateTimeException("Invalid value for timestamp: " + timeStamp);
        } else if (NOW.equals(timeStamp)) {
            this.timestamp = LocalDateTime.now();
        } else {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format.getPattern());
            this.timestamp = formatter.parse(resizeTimeStamp(timeStamp), LocalDateTime::from);
        }
    }

    public String formatToString(String format) {
        TimeStampFormatKeywords timeFormat = TimeStampFormatKeywords.parse(format);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(timeFormat.getPattern());
        return this.timestamp.format(formatter);
    }

    public String formatToString(TimeStampFormatKeywords format) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format.getPattern());
        return this.timestamp.format(formatter);
    }

    public LocalDateTime copyToFormat(String format) {
        return new TimestampConverter(this.formatToString(format), TimeStampFormatKeywords.parse(format), numOfDecimals)
                .timestamp;
    }

    public LocalDateTime copyToFormat(TimeStampFormatKeywords format) {
        return new TimestampConverter(this.formatToString(format), format, numOfDecimals).timestamp;
    }

    public LocalDateTime addYears(long years) {
        LocalDateTime newTimeStamp = this.timestamp.plusYears(years);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format.getPattern());
        return new TimestampConverter(newTimeStamp.format(formatter)).timestamp;
    }

    public LocalDateTime addYears(BigDecimal years) {
        return this.addYears(years.longValue());
    }

    public LocalDateTime addMonths(long months) {
        LocalDateTime newTimeStamp = this.timestamp.plusMonths(months);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format.getPattern());
        return new TimestampConverter(newTimeStamp.format(formatter)).timestamp;
    }

    public LocalDateTime addMonths(BigDecimal months) {
        return this.addMonths(months.longValue());
    }

    public LocalDateTime addDays(long days) {
        LocalDateTime newTimeStamp = this.timestamp.plusDays(days);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format.getPattern());
        return new TimestampConverter(newTimeStamp.format(formatter)).timestamp;
    }

    public LocalDateTime addDays(BigDecimal days) {
        return this.addDays(days.longValue());
    }

    public LocalDateTime addHours(long hours) {
        LocalDateTime newTime = this.timestamp.plusHours(hours);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format.getPattern());
        return new TimestampConverter(newTime.format(formatter)).timestamp;
    }

    public LocalDateTime addHours(BigDecimal hours) {
        return this.addHours(hours.longValue());
    }

    public LocalDateTime addMinutes(long minutes) {
        LocalDateTime newTime = this.timestamp.plusMinutes(minutes);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format.getPattern());
        return new TimestampConverter(newTime.format(formatter)).timestamp;
    }

    public LocalDateTime addMinutes(BigDecimal minutes) {
        return this.addMinutes(minutes.longValue());
    }

    public LocalDateTime addSeconds(long seconds) {
        LocalDateTime newTime = this.timestamp.plusSeconds(seconds);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format.getPattern());
        return new TimestampConverter(newTime.format(formatter)).timestamp;
    }

    public LocalDateTime addSeconds(BigDecimal seconds) {
        return this.addSeconds(seconds.longValue());
    }

    public LocalDateTime addMSeconds(long microseconds) {
        LocalDateTime newTime = this.timestamp.plus(microseconds, MICROS);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format.getPattern());
        return new TimestampConverter(newTime.format(formatter)).timestamp;
    }

    public LocalDateTime addMSeconds(BigDecimal microseconds) {
        return this.addMSeconds(microseconds.longValue());
    }

    public LocalDateTime subYears(long years) {
        LocalDateTime newTimeStamp = this.timestamp.minusYears(years);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format.getPattern());
        return new TimestampConverter(newTimeStamp.format(formatter)).timestamp;
    }

    public LocalDateTime subYears(BigDecimal years) {
        return this.subYears(years.longValue());
    }

    public LocalDateTime subMonths(long months) {
        LocalDateTime newTimeStamp = this.timestamp.minusMonths(months);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format.getPattern());
        return new TimestampConverter(newTimeStamp.format(formatter)).timestamp;
    }

    public LocalDateTime subMonths(BigDecimal months) {
        return this.subMonths(months.longValue());
    }

    public LocalDateTime subDays(long days) {
        LocalDateTime newTimeStamp = this.timestamp.minusDays(days);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format.getPattern());
        return new TimestampConverter(newTimeStamp.format(formatter)).timestamp;
    }

    public LocalDateTime subDays(BigDecimal days) {
        return this.subDays(days.longValue());
    }

    public LocalDateTime subHours(long hours) {
        LocalDateTime newTime = this.timestamp.minusHours(hours);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format.getPattern());
        return new TimestampConverter(newTime.format(formatter)).timestamp;
    }

    public LocalDateTime subHours(BigDecimal hours) {
        return this.subHours(hours.longValue());
    }

    public LocalDateTime subMinutes(long minutes) {
        LocalDateTime newTime = this.timestamp.minusMinutes(minutes);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format.getPattern());
        return new TimestampConverter(newTime.format(formatter)).timestamp;
    }

    public LocalDateTime subMinutes(BigDecimal minutes) {
        return this.subMinutes(minutes.longValue());
    }

    public LocalDateTime subSeconds(long seconds) {
        LocalDateTime newTime = this.timestamp.minusSeconds(seconds);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format.getPattern());
        return new TimestampConverter(newTime.format(formatter)).timestamp;
    }

    public LocalDateTime subSeconds(BigDecimal seconds) {
        return this.subSeconds(seconds.longValue());
    }

    public LocalDateTime subMSeconds(long microseconds) {
        LocalDateTime newTime = this.timestamp.minus(microseconds, MICROS);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format.getPattern());
        return new TimestampConverter(newTime.format(formatter)).timestamp;
    }

    public LocalDateTime subMSeconds(BigDecimal microseconds) {
        return this.subMSeconds(microseconds.longValue());
    }

    public String formatToString() {
        if (timestamp.equals(HIGHEST_VALUE)) {
            return getHighestTimeStampString(format, numOfDecimals);
        }
        String formatPattern = this.format.getPattern();
        if (StringUtils.isNotBlank(formatPattern) && formatPattern.contains(MSECONDS.getPattern())) {
            String target = MSECONDS.getPattern();
            String replacement = StringUtils.repeat("S", this.numOfDecimals);
            if (ISO.equals(this.format) && this.numOfDecimals == 0) {
                target = "." + target;
            }
            formatPattern = formatPattern.replace(target, replacement);
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(formatPattern);
        return this.timestamp.format(formatter);
    }

    private String resizeTimeStamp(String timeStamp) {
        int length = timeStamp.length();
        String result = timeStamp;
        if (length == 19 && format == ISO) {
            String separator = ".";
            result = StringUtils.rightPad(timeStamp + separator, 26, "0");
        } else if (length >= 21 && length < 26) {
            result = StringUtils.rightPad(timeStamp, 26, "0");
        } else if (length >= 14 && length <= 19 && format == ISO0) {
            result = StringUtils.rightPad(timeStamp, 20, "0");
        }
        return result;
    }

    /**
     * In RPG, the highest value is 9999-12-31 at 24:00, which means 10000-01-01 for java. We need to
     * translate this when formatting.
     */
    private String getHighestTimeStampString(TimeStampFormatKeywords format, int numOfDecimals) {
        return switch (format) {
            case ISO -> {
                boolean removeLastSeparator = numOfDecimals > 0;
                yield HIGHEST_STRING_VALUE_ISO.substring(
                        0, HIGHEST_STRING_VALUE_ISO.length() - (6 - numOfDecimals) - (removeLastSeparator ? 0 : 1));
            }
            case ISO0 ->
                HIGHEST_STRING_VALUE_ISO0.substring(0, HIGHEST_STRING_VALUE_ISO0.length() - (6 - numOfDecimals));
            default -> throw new IllegalArgumentException("Unsupported TimeStamp format: " + format);
        };
    }

    public void reset() {
        this.timestamp = this.cachedTimestamp;
    }

    public void cacheResetValue() {
        this.cachedTimestamp = this.timestamp;
    }

    public void clear() {
        this.timestamp = DEFAULT_VALUE;
    }

    @Override
    public String toString() {
        return this.formatToString();
    }

    @Override
    public int compareTo(LocalDateTime o) {
        return this.timestamp.compareTo(o);
    }

    /** Initialize the TimeStamp using a Date and a Time */
    public void createFromDateAndTime(DateConverter date, TimeConverter time) {
        this.timestamp = LocalDateTime.of(date.getLocalDate(), time.getLocalTime());
    }
}
