package com.freschesolutions.w1_quiz.converter.db;

import java.time.Year;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.freschesolutions.w1_quiz.converter.*;

@Converter
public class IntegerToYearConverter implements AttributeConverter<Year, Integer> {
    private static final Logger log = LoggerFactory.getLogger(IntegerToYearConverter.class);

    @Override
    public Integer convertToDatabaseColumn(Year year) {
        try {
            if (year == null) {
                log.trace("Converting Year null to database");
                return 0;
            }
            log.trace("Converting Year {} to database", year);

            Integer dbValue = year.getValue();

            log.trace("Converted Year {} to Integer {}", year, dbValue);
            return dbValue;
        } catch (Exception e) {
            log.error("Error converting Year to Integer YYYY: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    public Year convertToEntityAttribute(Integer dbData) {
        try {
            if (dbData == null || dbData == 0) {
                log.trace("Converting Integer null/zero to Year");
                // Return Year.of(1) (0001) instead of null for RPG compatibility
                return Year.of(1);
            }
            log.trace("Converting Integer {} from database", dbData);

            Year year = Year.of(dbData);

            log.trace("Converted Integer {} to Year {}", dbData, year);
            return year;
        } catch (Exception e) {
            log.error("Error converting Integer YYYY to Year: {}", e.getMessage());
            throw e;
        }
    }
}
