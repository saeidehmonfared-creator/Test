package com.freschesolutions.w1_quiz.converter;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import lombok.Getter;

@Getter
public enum TimeStampFormatKeywords {
    HOURS("*HOURS", "HH", Collections.singletonList("")),
    MINUTES("*MINUTES", "mm", Collections.singletonList("")),
    SECONDS("*SECONDS", "ss", Collections.singletonList("")),
    MSECONDS("*MSECONDS", "SSSSSS", Collections.singletonList("")),
    DAYS("*DAYS", "dd", Collections.singletonList("")),
    MONTHS("*MONTHS", "MM", Collections.singletonList("")),
    YEARS("*YEARS", "yyyy", Collections.singletonList("")),
    H("*H", "HH", Collections.singletonList("")),
    MN("*MN", "mm", Collections.singletonList("")),
    S("*S", "ss", Collections.singletonList("")),
    MS("*MS", "SSSSSS", Collections.singletonList("")),
    D("*D", "dd", Collections.singletonList("")),
    M("*M", "MM", Collections.singletonList("")),
    Y("*Y", "yyyy", Collections.singletonList("")),
    ISO0("*ISO0", "yyyyMMddHHmmssSSSSSS", Collections.singletonList("")),
    ISO("*ISO", "yyyy-MM-dd-HH.mm.ss.SSSSSS", Constants.ALL_SEPARATORS),
    CURRENT_ZONED_DATETIME_FORMAT("CURRENT_ZONED_DATETIME_FORMAT", "yyyyMMddHHmmssSSZZ", Collections.singletonList(""));

    private final String label;

    private final String pattern;

    private final List<String> separators;

    TimeStampFormatKeywords(String label, String pattern, List<String> separators) {
        this.label = label;
        this.pattern = pattern;
        this.separators = separators;
    }

    public static TimeStampFormatKeywords parse(String format) {
        if (StringUtils.isNotBlank(format)) {
            return Arrays.stream(values())
                    .filter(v -> v.label.equals(format.toUpperCase())
                            || v.label.substring(1).equals(format.toUpperCase()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Invalid time format: " + format));
        } else {
            throw new IllegalArgumentException("Time format cannot be blank:" + format);
        }
    }

    /**
     * Parses a string and returns the corresponding pattern of the enum constant.
     *
     * <p>This method attempts to parse the provided string into an enum constant by matching it
     * against different patterns, labels, and formats. It first converts the string to uppercase and
     * checks if it matches any enum constant name or label. If a match is found, the pattern of the
     * corresponding enum constant is returned. If no direct match is found, the method performs
     * additional transformations to attempt to find a match. If no match is found, an exception is
     * thrown.
     *
     * @param format the string value to parse into an enum constant
     * @return string thr pattern of the enum constant corresponding to the provided string
     * @throws IllegalArgumentException if no matching enum constant is found for the provided string
     */
    public static String parseAndReturnPattern(String format) {
        if (StringUtils.isNotBlank(format)) {
            String lastCharacter = String.valueOf(format.charAt(format.length() - 1));
            if (TimeStampFormatKeywords.Constants.ALL_SEPARATORS.contains(lastCharacter)) {
                String restOfString = format.substring(0, format.length() - 1);
                return filterSeparator(restOfString, lastCharacter);
            } else {
                return Arrays.stream(values())
                        .filter(v -> v.label.equals(format.toUpperCase())
                                || v.label.substring(1).equals(format.toUpperCase())
                                || v.pattern.equals(format))
                        .findFirst()
                        .map(TimeStampFormatKeywords::getPattern)
                        .orElseThrow(() -> new IllegalArgumentException("Invalid time format: " + format));
            }
        } else {
            throw new IllegalArgumentException("Time format cannot be blank: " + format);
        }
    }

    /**
     * Retrieves the separator from the end of a string, if present.
     *
     * <p>This method checks if the last character of the provided string is one of the defined date
     * separators. If it is, the separator is returned. If no separator is found, the method returns
     * null.
     *
     * @param value the string to check for a separator at the end
     * @return String the separator character if found, or null if no separator is present
     */
    public static String getSeparator(String value) {
        if (value != null && !value.isEmpty()) {
            String lastChar = String.valueOf(value.charAt(value.length() - 1));
            if (TimeStampFormatKeywords.Constants.ALL_SEPARATORS.contains(lastChar)) {
                return lastChar;
            }
        }
        return null;
    }

    /**
     * Applies a separator to a time format string.
     *
     * <p>Replaces existing separators in the given time format with the specified one. If '0',
     * separators are removed; if '&', they are replaced with spaces.
     *
     * @param format The time format string to modify.
     * @param separator The separator to apply.
     * @return String The modified time format.
     * @throws IllegalArgumentException if the separator is invalid.
     */
    public static String filterSeparator(String format, String separator) {
        if (!TimeStampFormatKeywords.Constants.ALL_SEPARATORS.contains(separator) && !"0".equals(separator)) {
            throw new IllegalArgumentException("Invalid time separator");
        }

        format = parse(format).getPattern();
        String replacement;
        if ("&".equals(separator)) {
            replacement = " ";
        } else if ("0".equals(separator)) {
            replacement = "";
        } else {
            replacement = separator;
        }
        for (String s : TimeStampFormatKeywords.Constants.ALL_SEPARATORS) {
            format = format.replace(s, replacement);
        }
        return format;
    }

    @Override
    public String toString() {
        return this.getLabel();
    }

    public static List<String> getAllSeparators() {
        return Constants.ALL_SEPARATORS;
    }

    private static final class Constants {

        private static final List<String> ALL_SEPARATORS = List.of("-", ".");
    }
}
