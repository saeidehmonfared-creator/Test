package com.freschesolutions.w1_quiz.converter.db;

import java.time.LocalDateTime;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.freschesolutions.w1_quiz.converter.*;

@Converter
public class StringToLocalDateTimeConverter implements AttributeConverter<LocalDateTime, String> {
    private static final Logger log = LoggerFactory.getLogger(StringToLocalDateTimeConverter.class);

    @Override
    public String convertToDatabaseColumn(LocalDateTime dateTime) {
        try {
            if (dateTime == null) {
                log.trace("Converting LocalDateTime null to database");
                return "              ";
            }
            log.trace("Converting LocalDateTime {} to database", dateTime);

            String formatted = new TimestampConverter(dateTime, 0).formatToString(TimeStampFormatKeywords.ISO0);
            String dbValue = formatted;

            log.trace("Converted LocalDateTime {} to String {}", dateTime, dbValue);
            return dbValue;
        } catch (Exception e) {
            log.error("Error converting LocalDateTime to String YYYYMMDDHHMMSS: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    public LocalDateTime convertToEntityAttribute(String dbData) {
        try {
            if (StringUtils.isBlank(dbData)) {
                log.trace("Converting String null/empty/zero to LocalDateTime");
                // Return DEFAULT_VALUE instead of null for RPG compatibility
                return TimestampConverter.DEFAULT_VALUE;
            }
            log.trace("Converting String {} from database", dbData);

            String dateTimeString = dbData.trim();
            LocalDateTime dateTime =
                    new TimestampConverter(dateTimeString, TimeStampFormatKeywords.ISO0, 0).getTimestamp();

            log.trace("Converted String {} to LocalDateTime {}", dbData, dateTime);
            return dateTime;
        } catch (Exception e) {
            log.error("Error converting String YYYYMMDDHHMMSS to LocalDateTime: {}", e.getMessage());
            throw e;
        }
    }
}
