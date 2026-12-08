package com.freschesolutions.w1_quiz.converter.db;

import java.math.BigDecimal;
import java.time.Year;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.freschesolutions.w1_quiz.converter.*;

@Converter
public class BigDecimalToYearConverter implements AttributeConverter<Year, BigDecimal> {
    private static final Logger log = LoggerFactory.getLogger(BigDecimalToYearConverter.class);

    @Override
    public BigDecimal convertToDatabaseColumn(Year year) {
        try {
            if (year == null) {
                log.trace("Converting Year null to database");
                return BigDecimal.ZERO;
            }
            log.trace("Converting Year {} to database", year);

            BigDecimal dbValue = BigDecimal.valueOf(year.getValue());

            log.trace("Converted Year {} to BigDecimal {}", year, dbValue);
            return dbValue;
        } catch (Exception e) {
            log.error("Error converting Year to BigDecimal YYYY: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    public Year convertToEntityAttribute(BigDecimal dbData) {
        try {
            if (dbData == null || dbData.intValue() == 0) {
                log.trace("Converting BigDecimal null/zero to Year");
                // Return Year.of(1) (0001) instead of null for RPG compatibility
                return Year.of(1);
            }
            log.trace("Converting BigDecimal {} from database", dbData);

            Year year = Year.of(dbData.intValue());

            log.trace("Converted BigDecimal {} to Year {}", dbData, year);
            return year;
        } catch (Exception e) {
            log.error("Error converting BigDecimal YYYY to Year: {}", e.getMessage());
            throw e;
        }
    }
}
