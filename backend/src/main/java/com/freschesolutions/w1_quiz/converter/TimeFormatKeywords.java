package com.freschesolutions.w1_quiz.converter;

import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import lombok.Getter;

@Getter
public enum TimeFormatKeywords {
    HOURS(Constants.STAR_HOURS, Constants.HH, Collections.singletonList(""), Constants.H_24_00_00),
    MINUTES(Constants.STAR_MINUTES, Constants.LOWERCASE_MM, Collections.singletonList(""), Constants.H_24_00_00),
    SECONDS(Constants.STAR_SECONDS, Constants.LOWERCASE_SS, Collections.singletonList(""), Constants.H_24_00_00),
    H(Constants.STAR_H, Constants.HH, Collections.singletonList(""), Constants.H_24_00_00),
    MN(Constants.STAR_MN, Constants.LOWERCASE_MM, Collections.singletonList(""), Constants.H_24_00_00),
    S(Constants.STAR_S, Constants.LOWERCASE_SS, Collections.singletonList(""), Constants.H_24_00_00),
    HMS(Constants.STAR_HMS, Constants.HHmmss_FORMAT_WITH_COLON, List.of(":", ".", ",", "&"), Constants.H_24_00_00),
    HMS0(Constants.STAR_HMS0, Constants.HHmmss_FORMAT, Collections.singletonList("."), Constants.H_24_00_00),
    ISO(Constants.STAR_ISO, Constants.HHmmss_FORMAT_WITH_DOT, Collections.singletonList("."), Constants.H_24_00_00),
    ISO0(Constants.STAR_ISO0, Constants.HHmmss_FORMAT, Collections.singletonList(""), Constants.H_24_00_00),
    USA(
            Constants.STAR_USA,
            Constants.LOWERCASE_HH_COLON_LOWERCASE_MM_A,
            Collections.singletonList(":"),
            Constants.H_12_00_AM),
    EUR(Constants.STAR_EUR, Constants.HHmmss_FORMAT_WITH_DOT, Collections.singletonList("."), Constants.H_24_00_00),
    EUR0(Constants.STAR_EUR0, Constants.HHmmss_FORMAT, Collections.singletonList(""), Constants.H_24_00_00),
    JIS(Constants.STAR_JIS, Constants.HHmmss_FORMAT_WITH_COLON, Collections.singletonList(":"), Constants.H_24_00_00),
    JIS0(Constants.STAR_JIS0, Constants.HHmmss_FORMAT, Collections.singletonList(""), Constants.H_24_00_00),
    HHMMSShh(
            Constants.HHMMSS_LOWERCASE_HH,
            Constants.HH_LOWERCASE_MM_LOWERCASE_SS_SS,
            Collections.singletonList(""),
            Constants.H_24_00_00);

    private final String label;
    private final String pattern;
    private final List<String> separators;
    private final LocalTime highestValue;

    TimeFormatKeywords(String label, String pattern, List<String> separators, LocalTime highestValue) {
        this.label = label;
        this.pattern = pattern;
        this.separators = separators;
        this.highestValue = highestValue;
    }

    public static TimeFormatKeywords parse(String format) {

        String lastCharacter = String.valueOf(format.charAt(format.length() - 1));
        if (TimeFormatKeywords.Constants.ALL_SEPARATORS.contains(lastCharacter)) {
            format = format.substring(0, format.length() - 1);
        }
        if (StringUtils.isNotBlank(format)) {
            String finalFormat = format;
            return Arrays.stream(values())
                    .filter(v -> v.label.equals(finalFormat.toUpperCase())
                            || v.label.substring(1).equals(finalFormat.toUpperCase())
                            || v.pattern.equals(finalFormat))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Invalid time format: " + finalFormat));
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
            if (TimeFormatKeywords.Constants.ALL_SEPARATORS.contains(lastCharacter)) {
                String restOfString = format.substring(0, format.length() - 1);
                return filterSeparator(restOfString, lastCharacter);
            } else {
                return Arrays.stream(values())
                        .filter(v -> v.label.equals(format.toUpperCase())
                                || v.label.substring(1).equals(format.toUpperCase())
                                || v.pattern.equals(format))
                        .findFirst()
                        .map(TimeFormatKeywords::getPattern)
                        .orElseThrow(() -> new IllegalArgumentException("Invalid time format: " + format));
            }
        } else {
            throw new IllegalArgumentException("Time format cannot be blank: " + format);
        }
    }

    /**
     * Retrieves the separator from the end of a string, if present.
     *
     * <p>This method checks if the last character of the provided string is one of the defined time
     * separators. If it is, the separator is returned. If no separator is found, the method returns
     * null.
     *
     * @param value the string to check for a separator at the end
     * @return String the separator character if found, or null if no separator is present
     */
    public static String getSeparator(String value) {
        if (value != null && !value.isEmpty()) {
            String lastChar = String.valueOf(value.charAt(value.length() - 1));
            if (TimeFormatKeywords.Constants.ALL_SEPARATORS.contains(lastChar)) {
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
        if (!TimeFormatKeywords.Constants.ALL_SEPARATORS.contains(separator) && !"0".equals(separator)) {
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
        for (String s : TimeFormatKeywords.Constants.ALL_SEPARATORS) {
            format = format.replace(s, replacement);
        }
        return format;
    }

    @Override
    public String toString() {
        return this.getLabel();
    }

    private static final class Constants {
        private static final String STAR_HOURS = "*HOURS";
        private static final String HH = "HH";
        private static final String LOWERCASE_MM = "mm";
        private static final String STAR_SECONDS = "*SECONDS";
        private static final String LOWERCASE_SS = "ss";
        private static final String STAR_H = "*H";
        private static final String STAR_MN = "*MN";
        private static final String STAR_S = "*S";
        private static final String STAR_HMS = "*HMS";
        private static final String STAR_HMS0 = "*HMS0";
        private static final String STAR_ISO = "*ISO";
        private static final String STAR_ISO0 = "*ISO0";
        private static final String STAR_USA = "*USA";
        private static final String LOWERCASE_HH_COLON_LOWERCASE_MM_A = "hh:mm a";
        private static final String STAR_EUR = "*EUR";
        private static final String STAR_EUR0 = "*EUR0";
        private static final String STAR_JIS = "*JIS";
        private static final String STAR_JIS0 = "*JIS0";

        private static final String HHMMSS_LOWERCASE_HH = "HHMMSShh";
        private static final String HH_LOWERCASE_MM_LOWERCASE_SS_SS = "HHmmssSS";

        private static final String STAR_MINUTES = "*MINUTES";

        private static final LocalTime H_24_00_00 = LocalTime.MIDNIGHT;
        private static final LocalTime H_12_00_AM = LocalTime.NOON;
        private static final String HHmmss_FORMAT = "HHmmss";
        private static final String HHmmss_FORMAT_WITH_DOT = "HH.mm.ss";
        private static final String HHmmss_FORMAT_WITH_COLON = "HH:mm:ss";

        public static final List<String> ALL_SEPARATORS = List.of(":", ".", ",", "&");
    }
}
