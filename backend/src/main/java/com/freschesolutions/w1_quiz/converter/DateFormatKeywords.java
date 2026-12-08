package com.freschesolutions.w1_quiz.converter;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

@Getter
@Slf4j
public enum DateFormatKeywords {
    DAYS("*DAYS", "dd", Collections.singletonList(""), Constants.JAN_01_0001, Constants.DEC_31_9999),
    MONTHS("*MONTHS", "MM", Collections.singletonList(""), Constants.JAN_01_0001, Constants.DEC_31_9999),
    YEARS("*YEARS", "yyyy", Collections.singletonList(""), Constants.JAN_01_0001, Constants.DEC_31_9999),
    YEAR("*YY", "yy", Collections.singletonList(""), Constants.JAN_01_0001, Constants.DEC_31_9999),
    D("*D", "dd", Collections.singletonList(""), Constants.JAN_01_0001, Constants.DEC_31_9999),
    M("*M", "MM", Collections.singletonList(""), Constants.JAN_01_0001, Constants.DEC_31_9999),
    Y("*Y", "yyyy", Collections.singletonList(""), Constants.JAN_01_0001, Constants.DEC_31_9999),
    ISO("*ISO", "yyyy-MM-dd", Collections.singletonList("-"), Constants.JAN_01_0001, Constants.DEC_31_9999),
    ISO0("*ISO0", "yyyyMMdd", Collections.singletonList(""), Constants.JAN_01_0001, Constants.DEC_31_9999),
    USA("*USA", "MM/dd/yyyy", Collections.singletonList("/"), Constants.JAN_01_0001, Constants.DEC_31_9999),
    USA0("*USA0", "MMddyyyy", Collections.singletonList(""), Constants.JAN_01_0001, Constants.DEC_31_9999),
    EUR("*EUR", "dd.MM.yyyy", Collections.singletonList("."), Constants.JAN_01_0001, Constants.DEC_31_9999),
    EUR0("*EUR0", "ddMMyyyy", Collections.singletonList(""), Constants.JAN_01_0001, Constants.DEC_31_9999),
    JIS("*JIS", "yyyy-MM-dd", Collections.singletonList("-"), Constants.JAN_01_0001, Constants.DEC_31_9999),
    JIS0("*JIS0", "yyyyMMdd", Collections.singletonList(""), Constants.JAN_01_0001, Constants.DEC_31_9999),
    LONGJUL("*LONGJUL", "yyyy/DDD", Constants.ALL_SEPARATORS, Constants.JAN_01_0001, Constants.DEC_31_9999),
    LONGJUL0("*LONGJUL0", "yyyyDDD", Collections.singletonList(""), Constants.JAN_01_0001, Constants.DEC_31_9999),
    MDY("*MDY", "MM/dd/yy", Constants.ALL_SEPARATORS, Constants.JAN_01_1940, Constants.DEC_31_2039),
    MDY0("*MDY0", "MMddyy", Collections.singletonList(""), Constants.JAN_01_0001, Constants.DEC_31_9999),
    DMY("*DMY", "dd/MM/yy", Constants.ALL_SEPARATORS, Constants.JAN_01_1940, Constants.DEC_31_2039),
    DMY0("*DMY0", "ddMMyy", Collections.singletonList(""), Constants.JAN_01_0001, Constants.DEC_31_9999),
    YMD("*YMD", "yy/MM/dd", Constants.ALL_SEPARATORS, Constants.JAN_01_1940, Constants.DEC_31_2039),
    YMD0("*YMD0", "yyMMdd", Collections.singletonList(""), Constants.JAN_01_0001, Constants.DEC_31_9999),
    JUL("*JUL", "yy/DDD", Constants.ALL_SEPARATORS, Constants.JAN_01_1940, Constants.DEC_31_2039),
    JUL0("*JUL0", "yyDDD", Collections.singletonList(""), Constants.JAN_01_0001, Constants.DEC_31_9999),
    CYMD("*CYMD", "Cyy/MM/dd", Constants.ALL_SEPARATORS, Constants.JAN_01_1900, Constants.DEC_31_2899),
    CYMD0("*CYMD0", "CyyMMdd", Collections.singletonList(""), Constants.JAN_01_0001, Constants.DEC_31_9999),
    CMDY("*CMDY", "CMM/dd/yy", Constants.ALL_SEPARATORS, Constants.JAN_01_1900, Constants.DEC_31_2899),
    CMDY0("*CMDY0", "CMMddyy", Collections.singletonList(""), Constants.JAN_01_0001, Constants.DEC_31_9999),
    CDMY("*CDMY", "Cdd/MM/yy", Constants.ALL_SEPARATORS, Constants.JAN_01_1900, Constants.DEC_31_2899),
    CDMY0("*CDMY0", "CddMMyy", Collections.singletonList(""), Constants.JAN_01_0001, Constants.DEC_31_9999);

    private final String label;
    private final String pattern;
    private final List<String> separators;
    private final LocalDate defaultValue;
    private final LocalDate highestValue;

    DateFormatKeywords(
            String label, String pattern, List<String> separators, LocalDate defaultValue, LocalDate highestValue) {
        this.label = label;
        this.pattern = pattern;
        this.separators = separators;
        this.defaultValue = defaultValue;
        this.highestValue = highestValue;
    }

    public static final List<DateFormatKeywords> STANDARD_FORMATS =
            List.of(ISO, ISO0, USA, USA0, EUR, EUR0, JIS, JIS0, LONGJUL, LONGJUL0);
    public static final List<DateFormatKeywords> ONE_HUNDRED_YEARS_MAX_FORMAT =
            List.of(YMD, YMD0, DMY, DMY0, MDY, MDY0, JUL, JUL0);
    public static final List<DateFormatKeywords> CENTURY_FORMATS = List.of(CDMY, CDMY0, CMDY, CMDY0, CYMD, CYMD0);

    /**
     * Parses a string and returns the corresponding enum constant.
     *
     * <p>This method attempts to parse the provided string into an enum constant by matching it
     * against different patterns, labels, and formats. It first converts the string to uppercase and
     * checks if it matches any enum constant name or label. If a match is found, the corresponding
     * enum constant is returned. If no direct match is found, the method performs additional
     * transformations to attempt to find a match. If no match is found, an exception is thrown.
     *
     * @param format the string value to parse into an enum constant
     * @return EnumType the enum constant corresponding to the provided string
     * @throws IllegalArgumentException if no matching enum constant is found for the provided string
     */
    public static DateFormatKeywords parse(String format) {
        String lastCharacter = String.valueOf(format.charAt(format.length() - 1));
        if (Constants.ALL_SEPARATORS.contains(lastCharacter)) {
            format = format.substring(0, format.length() - 1);
        }
        if (StringUtils.isNotBlank(format)) {
            String finalFormat = format;
            return Arrays.stream(values())
                    .filter(v -> v.label.equals(finalFormat.toUpperCase())
                            || v.label.substring(1).equals(finalFormat.toUpperCase())
                            || v.pattern.equals(finalFormat))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Invalid date format: " + finalFormat));
        } else {
            throw new IllegalArgumentException("Date format cannot be blank:" + format);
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
            if (Constants.ALL_SEPARATORS.contains(lastCharacter)) {
                String restOfString = format.substring(0, format.length() - 1);
                return filterSeparator(restOfString, lastCharacter);
            } else {
                return Arrays.stream(values())
                        .filter(v -> v.label.equals(format.toUpperCase())
                                || v.label.substring(1).equals(format.toUpperCase())
                                || v.pattern.equals(format))
                        .findFirst()
                        .map(DateFormatKeywords::getPattern)
                        .orElseThrow(() -> new IllegalArgumentException("Invalid date format: " + format));
            }
        } else {
            throw new IllegalArgumentException("Date format cannot be blank: " + format);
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
            if (Constants.ALL_SEPARATORS.contains(lastChar)) {
                return lastChar;
            }
        }
        return null;
    }

    /**
     * Maps the current enum instance to its corresponding short date format.
     *
     * <p>This method returns a specific short date format based on the current enum case. If the enum
     * case is not explicitly mapped, it returns the current instance.
     *
     * @return DateFormatKeywords the corresponding short date format or the current instance if no
     *     mapping is found
     */
    public DateFormatKeywords getShortFormat() {
        DateFormatKeywords formatValue;
        switch (this) {
            case USA:
                formatValue = MDY;
                break;
            case EUR:
                formatValue = DMY;
                break;
            case ISO, JIS:
                formatValue = YMD;
                break;
            case LONGJUL:
                formatValue = JUL;
                break;
            default:
                return this;
        }
        return formatValue;
    }

    /**
     * Maps the current enum instance to its corresponding long date format.
     *
     * <p>This method returns a specific long date format based on the current enum case. If the enum
     * case is not explicitly mapped, it returns the current instance.
     *
     * @return DateFormatKeywords the corresponding long date format or the current instance if no
     *     mapping is found
     */
    public DateFormatKeywords getLongFormat() {
        DateFormatKeywords formatValue;
        switch (this) {
            case MDY:
                formatValue = USA;
                break;
            case DMY:
                formatValue = EUR;
                break;
            case YMD:
                formatValue = ISO;
                break;
            case JUL:
                formatValue = LONGJUL;
                break;
            default:
                return this;
        }
        return formatValue;
    }

    /**
     * Applies a separator to a date format string.
     *
     * <p>Replaces existing separators in the given date format with the specified one. If '0',
     * separators are removed; if '&', they are replaced with spaces.
     *
     * @param format The date format string to modify.
     * @param separator The separator to apply.
     * @return String The modified date format.
     * @throws IllegalArgumentException if the separator is invalid.
     */
    public static String filterSeparator(String format, String separator) {
        if (!Constants.ALL_SEPARATORS.contains(separator) && !"0".equals(separator)) {
            throw new IllegalArgumentException("Invalid date separator");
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
        for (String s : Constants.ALL_SEPARATORS) {
            format = format.replace(s, replacement);
        }
        return format;
    }

    @Override
    public String toString() {
        return this.getLabel();
    }

    private static final class Constants {
        private static final LocalDate JAN_01_0001 = LocalDate.of(1, 1, 1);
        private static final LocalDate JAN_01_1940 = LocalDate.of(1940, 1, 1);
        private static final LocalDate JAN_01_1900 = LocalDate.of(1900, 1, 1);
        public static final LocalDate DEC_31_9999 = LocalDate.of(9999, 12, 31);
        public static final LocalDate DEC_31_2039 = LocalDate.of(2039, 12, 31);
        public static final LocalDate DEC_31_2899 = LocalDate.of(2899, 12, 31);

        public static final List<String> ALL_SEPARATORS = List.of("/", "-", ".", ",", "&");

        private static final String ALL_SEPARATORS_REGEX = "[-/.,& ]";
    }

    public static String getAllSeparatorsRegex() {
        return Constants.ALL_SEPARATORS_REGEX;
    }
}
