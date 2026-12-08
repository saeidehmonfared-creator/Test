package com.freschesolutions.w1_quiz.converter.db;

import java.time.Month;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Converter
public class IntegerToMonthConverter implements AttributeConverter<Month, Integer> {
    private static final Logger log = LoggerFactory.getLogger(IntegerToMonthConverter.class);

    @Override
    public Integer convertToDatabaseColumn(Month month) {
        try {
            if (month == null) {
                log.trace("Converting Month null to database");
                return 0;
            }
            log.trace("Converting Month {} to database", month);

            Integer dbValue = month.getValue();

            log.trace("Converted Month {} to Integer {}", month, dbValue);
            return dbValue;
        } catch (Exception e) {
            log.error("Error converting Month to Integer: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    public Month convertToEntityAttribute(Integer dbData) {
        try {
            if (dbData == null || dbData == 0) {
                log.trace("Converting Integer null/zero to Month");
                // Return January instead of null for RPG compatibility
                return Month.JANUARY;
            }
            log.trace("Converting Integer {} from database", dbData);

            if (dbData < 1 || dbData > 12) {
                throw new IllegalArgumentException("Month value must be between 1-12, was: " + dbData);
            }

            Month month = Month.of(dbData);

            log.trace("Converted Integer {} to Month {}", dbData, month);
            return month;
        } catch (Exception e) {
            log.error("Error converting Integer to Month: {}", e.getMessage());
            throw e;
        }
    }
}
