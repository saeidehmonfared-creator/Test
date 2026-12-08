package com.freschesolutions.w1_quiz.converter.db;

import java.math.BigDecimal;
import java.time.MonthDay;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.freschesolutions.w1_quiz.converter.*;

@Converter
public class BigDecimalMMDDToMonthDayConverter implements AttributeConverter<MonthDay, BigDecimal> {
    private static final Logger log = LoggerFactory.getLogger(BigDecimalMMDDToMonthDayConverter.class);

    @Override
    public BigDecimal convertToDatabaseColumn(MonthDay monthDay) {
        try {
            if (monthDay == null) {
                log.trace("Converting MonthDay null to database");
                return BigDecimal.ZERO;
            }
            log.trace("Converting MonthDay {} to database", monthDay);

            int value = monthDay.getMonthValue() * 100 + monthDay.getDayOfMonth();
            BigDecimal dbValue = BigDecimal.valueOf(value);

            log.trace("Converted MonthDay {} to BigDecimal {}", monthDay, dbValue);
            return dbValue;
        } catch (Exception e) {
            log.error("Error converting MonthDay to BigDecimal MMDD: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    public MonthDay convertToEntityAttribute(BigDecimal dbData) {
        try {
            if (dbData == null || dbData.intValue() == 0) {
                log.trace("Converting BigDecimal null/zero to MonthDay");
                // Return January 1st instead of null for RPG compatibility
                return MonthDay.of(1, 1);
            }
            log.trace("Converting BigDecimal {} from database", dbData);

            int intValue = dbData.intValue();
            int month = intValue / 100;
            int day = intValue % 100;

            MonthDay monthDay = MonthDay.of(month, day);

            log.trace("Converted BigDecimal {} to MonthDay {}", dbData, monthDay);
            return monthDay;
        } catch (Exception e) {
            log.error("Error converting BigDecimal MMDD to MonthDay: {}", e.getMessage());
            throw e;
        }
    }
}
