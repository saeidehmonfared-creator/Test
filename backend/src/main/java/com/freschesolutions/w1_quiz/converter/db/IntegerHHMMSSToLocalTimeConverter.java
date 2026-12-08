package com.freschesolutions.w1_quiz.converter.db;

import java.time.LocalTime;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.freschesolutions.w1_quiz.converter.*;

@Converter
public class IntegerHHMMSSToLocalTimeConverter implements AttributeConverter<LocalTime, Integer> {
    private static final Logger log = LoggerFactory.getLogger(IntegerHHMMSSToLocalTimeConverter.class);

    @Override
    public Integer convertToDatabaseColumn(LocalTime time) {
        try {
            if (time == null) {
                log.trace("Converting LocalTime null to database");
                // Return 0 instead of null for RPG compatibility
                return 0;
            }
            log.trace("Converting LocalTime {} to database", time);

            String formatted = new TimeConverter(time, TimeFormatKeywords.ISO0).formatToString(TimeFormatKeywords.ISO0);
            Integer dbValue = Integer.valueOf(formatted);

            log.trace("Converted LocalTime {} to Integer {}", time, dbValue);
            return dbValue;
        } catch (Exception e) {
            log.error("Error converting LocalTime to Integer HHMMSS: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    public LocalTime convertToEntityAttribute(Integer dbData) {
        try {
            if (dbData == null || dbData == 0) {
                log.trace("Converting Integer null/zero to LocalTime");
                // Return midnight instead of null for RPG compatibility
                return LocalTime.MIDNIGHT;
            }
            log.trace("Converting Integer {} from database", dbData);

            String timeString = String.format("%06d", dbData);
            LocalTime time = new TimeConverter(timeString, TimeFormatKeywords.ISO0).getLocalTime();

            log.trace("Converted Integer {} to LocalTime {}", dbData, time);
            return time;
        } catch (Exception e) {
            log.error("Error converting Integer HHMMSS to LocalTime: {}", e.getMessage());
            throw e;
        }
    }
}
