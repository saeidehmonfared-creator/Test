package com.freschesolutions.w1_quiz.converter;

import java.util.Arrays;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

public enum DateTimeUnit {
    MSECONDS(Arrays.asList("MSECONDS", "MS")),
    SECONDS(Arrays.asList("SECONDS", "S")),
    MINUTES(Arrays.asList("MINUTES", "MN")),
    HOURS(Arrays.asList("HOURS", "H")),
    DAYS(Arrays.asList("DAYS", "D")),
    MONTHS(Arrays.asList("MONTHS", "M")),
    YEARS(Arrays.asList("YEARS", "Y"));

    private final List<String> labels;

    DateTimeUnit(List<String> labels) {
        this.labels = labels.stream()
                .filter(StringUtils::isNotBlank)
                .map(String::toUpperCase)
                .toList();
    }

    public String getLabel() {
        return this.labels.get(0);
    }

    public static final List<DateTimeUnit> DATE_UNITS = Arrays.asList(YEARS, MONTHS, DAYS);
    public static final List<DateTimeUnit> TIME_UNITS = Arrays.asList(HOURS, MINUTES, SECONDS);

    public static DateTimeUnit parse(String label) {
        String unit;
        if (label.charAt(0) == '*') {
            unit = label.substring(1).toUpperCase();
        } else {
            unit = label.toUpperCase();
        }

        return Arrays.stream(DateTimeUnit.values())
                .filter(u -> u.labels.contains(unit))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid time unit " + unit));
    }
}
