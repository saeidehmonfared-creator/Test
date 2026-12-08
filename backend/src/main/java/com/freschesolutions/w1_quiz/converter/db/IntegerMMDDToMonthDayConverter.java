package com.freschesolutions.w1_quiz.converter.db;

import java.time.MonthDay;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.freschesolutions.w1_quiz.converter.*;

@Converter
public class IntegerMMDDToMonthDayConverter implements AttributeConverter<MonthDay, Integer> {
    private static final Logger log = LoggerFactory.getLogger(IntegerMMDDToMonthDayConverter.class);

    @Override
    public Integer convertToDatabaseColumn(MonthDay monthDay) {
        try {
            if (monthDay == null) {
                log.trace("Converting MonthDay null to database");
                return 0;
            }
            log.trace("Converting MonthDay {} to database", monthDay);

            Integer dbValue = monthDay.getMonthValue() * 100 + monthDay.getDayOfMonth();

            log.trace("Converted MonthDay {} to Integer {}", monthDay, dbValue);
            return dbValue;
        } catch (Exception e) {
            log.error("Error converting MonthDay to Integer MMDD: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    public MonthDay convertToEntityAttribute(Integer dbData) {
        try {
            if (dbData == null || dbData == 0) {
                log.trace("Converting Integer null/zero to MonthDay");
                // Return January 1st instead of null for RPG compatibility
                return MonthDay.of(1, 1);
            }
            log.trace("Converting Integer {} from database", dbData);

            int month = dbData / 100;
            int day = dbData % 100;

            MonthDay monthDay = MonthDay.of(month, day);

            log.trace("Converted Integer {} to MonthDay {}", dbData, monthDay);
            return monthDay;
        } catch (Exception e) {
            log.error("Error converting Integer MMDD to MonthDay: {}", e.getMessage());
            throw e;
        }
    }
}
