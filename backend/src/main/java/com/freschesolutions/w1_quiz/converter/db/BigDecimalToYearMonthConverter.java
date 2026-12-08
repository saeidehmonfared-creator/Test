package com.freschesolutions.w1_quiz.converter.db;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.freschesolutions.w1_quiz.converter.*;

@Converter
public class BigDecimalToYearMonthConverter implements AttributeConverter<YearMonth, BigDecimal> {
    private static final Logger log = LoggerFactory.getLogger(BigDecimalToYearMonthConverter.class);

    @Override
    public BigDecimal convertToDatabaseColumn(YearMonth yearMonth) {
        try {
            if (yearMonth == null) {
                log.trace("Converting YearMonth null to database");
                return BigDecimal.ZERO;
            }
            log.trace("Converting YearMonth {} to database", yearMonth);

            int value = yearMonth.getYear() * 100 + yearMonth.getMonthValue();
            BigDecimal dbValue = BigDecimal.valueOf(value);

            log.trace("Converted YearMonth {} to BigDecimal {}", yearMonth, dbValue);
            return dbValue;
        } catch (Exception e) {
            log.error("Error converting YearMonth to BigDecimal YYYYMM: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    public YearMonth convertToEntityAttribute(BigDecimal dbData) {
        try {
            if (dbData == null || dbData.intValue() == 0) {
                log.trace("Converting BigDecimal null/zero to YearMonth");
                // Return 0001-01 (January of year 1) instead of null for RPG compatibility
                return YearMonth.of(1, 1);
            }
            log.trace("Converting BigDecimal {} from database", dbData);

            String dateString = String.format("%06d01", dbData.intValue());
            LocalDate date = new DateConverter(dateString, DateFormatKeywords.ISO0).getLocalDate();
            YearMonth yearMonth = YearMonth.from(date);

            log.trace("Converted BigDecimal {} to YearMonth {}", dbData, yearMonth);
            return yearMonth;
        } catch (Exception e) {
            log.error("Error converting BigDecimal YYYYMM to YearMonth: {}", e.getMessage());
            throw e;
        }
    }
}
