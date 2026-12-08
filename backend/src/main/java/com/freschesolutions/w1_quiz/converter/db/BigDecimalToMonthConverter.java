package com.freschesolutions.w1_quiz.converter.db;

import java.math.BigDecimal;
import java.time.Month;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.freschesolutions.w1_quiz.converter.*;

@Converter
public class BigDecimalToMonthConverter implements AttributeConverter<Month, BigDecimal> {
    private static final Logger log = LoggerFactory.getLogger(BigDecimalToMonthConverter.class);

    @Override
    public BigDecimal convertToDatabaseColumn(Month month) {
        try {
            if (month == null) {
                log.trace("Converting Month null to database");
                return BigDecimal.ZERO;
            }
            log.trace("Converting Month {} to database", month);

            BigDecimal dbValue = BigDecimal.valueOf(month.getValue());

            log.trace("Converted Month {} to BigDecimal {}", month, dbValue);
            return dbValue;
        } catch (Exception e) {
            log.error("Error converting Month to BigDecimal: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    public Month convertToEntityAttribute(BigDecimal dbData) {
        try {
            if (dbData == null || dbData.intValue() == 0) {
                log.trace("Converting BigDecimal null/zero to Month");
                // Return January instead of null for RPG compatibility
                return Month.JANUARY;
            }
            log.trace("Converting BigDecimal {} from database", dbData);

            int monthValue = dbData.intValue();
            if (monthValue < 1 || monthValue > 12) {
                throw new IllegalArgumentException("Month value must be between 1-12, was: " + monthValue);
            }

            Month month = Month.of(monthValue);

            log.trace("Converted BigDecimal {} to Month {}", dbData, month);
            return month;
        } catch (Exception e) {
            log.error("Error converting BigDecimal to Month: {}", e.getMessage());
            throw e;
        }
    }
}
