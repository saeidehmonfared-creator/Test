package com.freschesolutions.w1_quiz.converter.db;

import java.time.LocalDate;
import java.time.YearMonth;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.freschesolutions.w1_quiz.converter.*;

@Converter
public class StringYYYYMMToYearMonthConverter implements AttributeConverter<YearMonth, String> {
    private static final Logger log = LoggerFactory.getLogger(StringYYYYMMToYearMonthConverter.class);

    @Override
    public String convertToDatabaseColumn(YearMonth yearMonth) {
        try {
            if (yearMonth == null) {
                log.trace("Converting YearMonth null to database");
                return "      ";
            }
            log.trace("Converting YearMonth {} to database", yearMonth);

            String dbValue = String.format("%04d%02d", yearMonth.getYear(), yearMonth.getMonthValue());

            log.trace("Converted YearMonth {} to String {}", yearMonth, dbValue);
            return dbValue;
        } catch (Exception e) {
            log.error("Error converting YearMonth to String YYYYMM: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    public YearMonth convertToEntityAttribute(String dbData) {
        try {
            if (StringUtils.isBlank(dbData)) {
                log.trace("Converting String null/empty/zero to YearMonth");
                // Return 0001-01 (January of year 1) instead of null for RPG compatibility
                return YearMonth.of(1, 1);
            }
            log.trace("Converting String {} from database", dbData);

            // Use DateConverter to parse as YYYYMM01 then extract YearMonth
            String dateString = dbData.trim() + "01";
            LocalDate date = new DateConverter(dateString, DateFormatKeywords.ISO0).getLocalDate();
            YearMonth yearMonth = YearMonth.from(date);

            log.trace("Converted String {} to YearMonth {}", dbData, yearMonth);
            return yearMonth;
        } catch (Exception e) {
            log.error("Error converting String YYYYMM to YearMonth: {}", e.getMessage());
            throw e;
        }
    }
}
