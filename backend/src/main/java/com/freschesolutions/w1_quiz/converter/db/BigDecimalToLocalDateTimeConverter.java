package com.freschesolutions.w1_quiz.converter.db;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.freschesolutions.w1_quiz.converter.*;

@Converter
public class BigDecimalToLocalDateTimeConverter implements AttributeConverter<LocalDateTime, BigDecimal> {
    private static final Logger log = LoggerFactory.getLogger(BigDecimalToLocalDateTimeConverter.class);

    @Override
    public BigDecimal convertToDatabaseColumn(LocalDateTime dateTime) {
        try {
            if (dateTime == null) {
                log.trace("Converting LocalDateTime null to database");
                return BigDecimal.ZERO;
            }
            log.trace("Converting LocalDateTime {} to database", dateTime);

            String formatted = new TimestampConverter(dateTime, 0).formatToString(TimeStampFormatKeywords.ISO0);
            BigDecimal dbValue = new BigDecimal(formatted);

            log.trace("Converted LocalDateTime {} to BigDecimal {}", dateTime, dbValue);
            return dbValue;
        } catch (Exception e) {
            log.error("Error converting LocalDateTime to BigDecimal YYYYMMDDHHMMSS: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    public LocalDateTime convertToEntityAttribute(BigDecimal dbData) {
        try {
            if (dbData == null || dbData.longValue() == 0L) {
                log.trace("Converting BigDecimal null/zero to LocalDateTime");
                return TimestampConverter.DEFAULT_VALUE;
            }
            log.trace("Converting BigDecimal {} from database", dbData);

            String dateTimeString = dbData.toPlainString();
            // Ensure the string is 20 digits long
            if (dateTimeString.length() < 20) {
                dateTimeString = String.format("%020d", dbData.longValue());
            } else if (dateTimeString.contains(".")) {
                // Remove decimal point if present
                dateTimeString = dateTimeString.substring(0, dateTimeString.indexOf("."));
            }
            LocalDateTime dateTime =
                    new TimestampConverter(dateTimeString, TimeStampFormatKeywords.ISO0, 0).getTimestamp();

            log.trace("Converted BigDecimal {} to LocalDateTime {}", dbData, dateTime);
            return dateTime;
        } catch (Exception e) {
            log.error("Error converting BigDecimal YYYYMMDDHHMMSS to LocalDateTime: {}", e.getMessage());
            throw e;
        }
    }
}
