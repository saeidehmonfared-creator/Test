package com.freschesolutions.w1_quiz.converter.db;

import java.time.LocalDate;
import java.time.YearMonth;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.freschesolutions.w1_quiz.converter.*;

@Converter
public class IntegerYYYYMMToYearMonthConverter implements AttributeConverter<YearMonth, Integer> {
    private static final Logger log = LoggerFactory.getLogger(IntegerYYYYMMToYearMonthConverter.class);

    @Override
    public Integer convertToDatabaseColumn(YearMonth yearMonth) {
        try {
            if (yearMonth == null) {
                log.trace("Converting YearMonth null to database");
                return 0;
            }
            log.trace("Converting YearMonth {} to database", yearMonth);

            Integer dbValue = yearMonth.getYear() * 100 + yearMonth.getMonthValue();

            log.trace("Converted YearMonth {} to Integer {}", yearMonth, dbValue);
            return dbValue;
        } catch (Exception e) {
            log.error("Error converting YearMonth to Integer YYYYMM: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    public YearMonth convertToEntityAttribute(Integer dbData) {
        try {
            if (dbData == null || dbData == 0) {
                log.trace("Converting Integer null/zero to YearMonth");
                // Return 0001-01 (January of year 1) instead of null for RPG compatibility
                return YearMonth.of(1, 1);
            }
            log.trace("Converting Integer {} from database", dbData);

            // Use DateConverter to parse as YYYYMM01 then extract YearMonth
            String dateString = String.format("%06d01", dbData);
            LocalDate date = new DateConverter(dateString, DateFormatKeywords.ISO0).getLocalDate();
            YearMonth yearMonth = YearMonth.from(date);

            log.trace("Converted Integer {} to YearMonth {}", dbData, yearMonth);
            return yearMonth;
        } catch (Exception e) {
            log.error("Error converting Integer YYYYMM to YearMonth: {}", e.getMessage());
            throw e;
        }
    }
}
