package com.freschesolutions.w1_quiz.converter.db;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.freschesolutions.w1_quiz.converter.*;

@Converter
public class BigDecimalYYMMDDToLocalDateConverter implements AttributeConverter<LocalDate, BigDecimal> {
    private static final Logger log = LoggerFactory.getLogger(BigDecimalYYMMDDToLocalDateConverter.class);

    @Override
    public BigDecimal convertToDatabaseColumn(LocalDate date) {
        try {
            if (date == null) {
                log.trace("Converting LocalDate null to database");
                // Return 0 instead of null for RPG compatibility
                return BigDecimal.ZERO;
            }
            log.trace("Converting LocalDate {} to database", date);

            String formatted = new DateConverter(date, DateFormatKeywords.YMD0).formatToString(DateFormatKeywords.YMD0);
            BigDecimal dbValue = new BigDecimal(formatted);

            log.trace("Converted LocalDate {} to BigDecimal {}", date, dbValue);
            return dbValue;
        } catch (Exception e) {
            log.error("Error converting LocalDate to BigDecimal YYMMDD: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    public LocalDate convertToEntityAttribute(BigDecimal dbData) {
        try {
            if (dbData == null || dbData.intValue() == 0) {
                log.trace("Converting BigDecimal null/zero to LocalDate");
                // Return format default value instead of null for RPG compatibility
                return DateFormatKeywords.YMD0.getDefaultValue();
            }
            log.trace("Converting BigDecimal {} from database", dbData);

            String dateString = String.format("%06d", dbData.intValue());
            LocalDate date = new DateConverter(dateString, DateFormatKeywords.YMD0).getLocalDate();

            log.trace("Converted BigDecimal {} to LocalDate {}", dbData, date);
            return date;
        } catch (Exception e) {
            log.error("Error converting BigDecimal YYMMDD to LocalDate: {}", e.getMessage());
            throw e;
        }
    }
}
