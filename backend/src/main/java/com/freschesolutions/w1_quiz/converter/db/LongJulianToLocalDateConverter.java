package com.freschesolutions.w1_quiz.converter.db;

import java.time.LocalDate;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.freschesolutions.w1_quiz.converter.*;

@Converter
public class LongJulianToLocalDateConverter implements AttributeConverter<LocalDate, Long> {
    private static final Logger log = LoggerFactory.getLogger(LongJulianToLocalDateConverter.class);

    @Override
    public Long convertToDatabaseColumn(LocalDate date) {
        try {
            if (date == null) {
                log.trace("Converting LocalDate null to database");
                return 0L;
            }
            log.trace("Converting LocalDate {} to database", date);

            String formatted =
                    new DateConverter(date, DateFormatKeywords.LONGJUL0).formatToString(DateFormatKeywords.LONGJUL0);
            Long dbValue = Long.valueOf(formatted);

            log.trace("Converted LocalDate {} to Long Julian {}", date, dbValue);
            return dbValue;
        } catch (Exception e) {
            log.error("Error converting LocalDate to Long Julian YYYYDDD: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    public LocalDate convertToEntityAttribute(Long dbData) {
        try {
            if (dbData == null || dbData == 0L) {
                log.trace("Converting Long null/zero to LocalDate");
                // Return default date instead of null for RPG compatibility
                return DateFormatKeywords.LONGJUL0.getDefaultValue();
            }
            log.trace("Converting Long Julian {} from database", dbData);

            String dateString = String.format("%07d", dbData);
            LocalDate date = new DateConverter(dateString, DateFormatKeywords.LONGJUL0).getLocalDate();

            log.trace("Converted Long Julian {} to LocalDate {}", dbData, date);
            return date;
        } catch (Exception e) {
            log.error("Error converting Long Julian YYYYDDD to LocalDate: {}", e.getMessage());
            throw e;
        }
    }
}
