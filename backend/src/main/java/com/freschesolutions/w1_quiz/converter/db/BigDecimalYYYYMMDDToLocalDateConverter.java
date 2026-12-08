package com.freschesolutions.w1_quiz.converter.db;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.freschesolutions.w1_quiz.converter.*;

@Converter
public class BigDecimalYYYYMMDDToLocalDateConverter implements AttributeConverter<LocalDate, BigDecimal> {
    private static final Logger log = LoggerFactory.getLogger(BigDecimalYYYYMMDDToLocalDateConverter.class);

    @Override
    public BigDecimal convertToDatabaseColumn(LocalDate date) {
        try {
            if (date == null) {
                log.trace("Converting LocalDate null to database");
                return BigDecimal.ZERO;
            }
            log.trace("Converting LocalDate {} to database", date);

            String formatted = new DateConverter(date, DateFormatKeywords.ISO0).formatToString(DateFormatKeywords.ISO0);
            BigDecimal dbValue = new BigDecimal(formatted);

            log.trace("Converted LocalDate {} to BigDecimal {}", date, dbValue);
            return dbValue;
        } catch (Exception e) {
            log.error("Error converting LocalDate to BigDecimal YYYYMMDD: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    public LocalDate convertToEntityAttribute(BigDecimal dbData) {
        try {
            if (dbData == null || dbData.intValue() == 0) {
                log.trace("Converting BigDecimal null/zero to LocalDate");
                return DateFormatKeywords.ISO0.getDefaultValue();
            }
            log.trace("Converting BigDecimal {} from database", dbData);

            String dateString = String.format("%08d", dbData.intValue());
            LocalDate date = new DateConverter(dateString, DateFormatKeywords.ISO0).getLocalDate();

            log.trace("Converted BigDecimal {} to LocalDate {}", dbData, date);
            return date;
        } catch (Exception e) {
            log.error("Error converting BigDecimal YYYYMMDD to LocalDate: {}", e.getMessage());
            throw e;
        }
    }
}
