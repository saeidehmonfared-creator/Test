package com.freschesolutions.w1_quiz.converter.db;

import java.time.LocalTime;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.freschesolutions.w1_quiz.converter.*;

@Converter
public class StringHHMMSSToLocalTimeConverter implements AttributeConverter<LocalTime, String> {
    private static final Logger log = LoggerFactory.getLogger(StringHHMMSSToLocalTimeConverter.class);

    @Override
    public String convertToDatabaseColumn(LocalTime time) {
        try {
            if (time == null) {
                log.trace("Converting LocalTime null to database");
                return "      ";
            }
            log.trace("Converting LocalTime {} to database", time);

            String dbValue = new TimeConverter(time, TimeFormatKeywords.ISO0).formatToString(TimeFormatKeywords.ISO0);

            log.trace("Converted LocalTime {} to String {}", time, dbValue);
            return dbValue;
        } catch (Exception e) {
            log.error("Error converting LocalTime to String HHMMSS: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    public LocalTime convertToEntityAttribute(String dbData) {
        try {
            if (StringUtils.isBlank(dbData)) {
                log.trace("Converting String null/empty/zero to LocalTime");
                // Return midnight instead of null for RPG compatibility
                return LocalTime.MIDNIGHT;
            }
            log.trace("Converting String {} from database", dbData);

            LocalTime time = new TimeConverter(dbData.trim(), TimeFormatKeywords.ISO0).getLocalTime();

            log.trace("Converted String {} to LocalTime {}", dbData, time);
            return time;
        } catch (Exception e) {
            log.error("Error converting String HHMMSS to LocalTime: {}", e.getMessage());
            throw e;
        }
    }
}
