package com.freschesolutions.w1_quiz.converter.db;

import java.time.LocalDate;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.freschesolutions.w1_quiz.converter.*;

@Converter
public class IntegerJulianToLocalDateConverter implements AttributeConverter<LocalDate, Integer> {
    private static final Logger log = LoggerFactory.getLogger(IntegerJulianToLocalDateConverter.class);

    @Override
    public Integer convertToDatabaseColumn(LocalDate date) {
        try {
            if (date == null) {
                log.trace("Converting LocalDate null to database");
                // Return 0 instead of null for RPG compatibility
                return 0;
            }
            log.trace("Converting LocalDate {} to database", date);

            String formatted = new DateConverter(date, DateFormatKeywords.JUL0).formatToString(DateFormatKeywords.JUL0);
            Integer dbValue = Integer.valueOf(formatted);

            log.trace("Converted LocalDate {} to Integer Julian {}", date, dbValue);
            return dbValue;
        } catch (Exception e) {
            log.error("Error converting LocalDate to Integer Julian YYDDD: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    public LocalDate convertToEntityAttribute(Integer dbData) {
        try {
            if (dbData == null || dbData == 0) {
                log.trace("Converting Integer null/zero to LocalDate");
                // Return default date instead of null for RPG compatibility
                return DateFormatKeywords.JUL0.getDefaultValue();
            }
            log.trace("Converting Integer Julian {} from database", dbData);

            String dateString = String.format("%05d", dbData);
            LocalDate date = new DateConverter(dateString, DateFormatKeywords.JUL0).getLocalDate();

            log.trace("Converted Integer Julian {} to LocalDate {}", dbData, date);
            return date;
        } catch (Exception e) {
            log.error("Error converting Integer Julian YYDDD to LocalDate: {}", e.getMessage());
            throw e;
        }
    }
}
