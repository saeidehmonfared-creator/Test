package com.freschesolutions.w1_quiz.converter.db;

import java.math.BigDecimal;
import java.time.LocalTime;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.freschesolutions.w1_quiz.converter.*;

@Converter
public class BigDecimalHHMMSSToLocalTimeConverter implements AttributeConverter<LocalTime, BigDecimal> {
    private static final Logger log = LoggerFactory.getLogger(BigDecimalHHMMSSToLocalTimeConverter.class);

    @Override
    public BigDecimal convertToDatabaseColumn(LocalTime time) {
        try {
            if (time == null) {
                log.trace("Converting LocalTime null to database");
                return BigDecimal.ZERO;
            }
            log.trace("Converting LocalTime {} to database", time);

            String formatted = new TimeConverter(time, TimeFormatKeywords.ISO0).formatToString(TimeFormatKeywords.ISO0);
            BigDecimal dbValue = new BigDecimal(formatted);

            log.trace("Converted LocalTime {} to BigDecimal {}", time, dbValue);
            return dbValue;
        } catch (Exception e) {
            log.error("Error converting LocalTime to BigDecimal HHMMSS: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    public LocalTime convertToEntityAttribute(BigDecimal dbData) {
        try {
            if (dbData == null || dbData.intValue() == 0) {
                log.trace("Converting BigDecimal null/zero to LocalTime");
                return LocalTime.MIDNIGHT;
            }
            log.trace("Converting BigDecimal {} from database", dbData);

            String timeString = String.format("%06d", dbData.intValue());
            LocalTime time = new TimeConverter(timeString, TimeFormatKeywords.ISO0).getLocalTime();

            log.trace("Converted BigDecimal {} to LocalTime {}", dbData, time);
            return time;
        } catch (Exception e) {
            log.error("Error converting BigDecimal HHMMSS to LocalTime: {}", e.getMessage());
            throw e;
        }
    }
}
