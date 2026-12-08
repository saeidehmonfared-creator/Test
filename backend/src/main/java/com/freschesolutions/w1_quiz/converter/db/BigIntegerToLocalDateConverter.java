package com.freschesolutions.w1_quiz.converter.db;

import java.math.BigInteger;
import java.time.LocalDate;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.freschesolutions.w1_quiz.converter.*;

@Converter
public class BigIntegerToLocalDateConverter implements AttributeConverter<LocalDate, BigInteger> {
    private static final Logger log = LoggerFactory.getLogger(BigIntegerToLocalDateConverter.class);

    @Override
    public BigInteger convertToDatabaseColumn(LocalDate date) {
        try {
            if (date == null) {
                log.trace("Converting LocalDate null to database");
                // Return 0 instead of null for RPG compatibility
                return BigInteger.ZERO;
            }
            log.trace("Converting LocalDate {} to database", date);

            String formatted = new DateConverter(date, DateFormatKeywords.ISO0).formatToString(DateFormatKeywords.ISO0);
            BigInteger dbValue = new BigInteger(formatted);

            log.trace("Converted LocalDate {} to BigInteger {}", date, dbValue);
            return dbValue;
        } catch (Exception e) {
            log.error("Error converting LocalDate to BigInteger YYYYMMDD: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    public LocalDate convertToEntityAttribute(BigInteger dbData) {
        try {
            if (dbData == null || dbData.equals(BigInteger.ZERO)) {
                log.trace("Converting BigInteger null/zero to LocalDate");
                // Return default date from format instead of null for RPG compatibility
                return DateFormatKeywords.ISO0.getDefaultValue();
            }
            log.trace("Converting BigInteger {} from database", dbData);

            String dateString = String.format("%08d", dbData);
            LocalDate date = new DateConverter(dateString, DateFormatKeywords.ISO0).getLocalDate();

            log.trace("Converted BigInteger {} to LocalDate {}", dbData, date);
            return date;
        } catch (Exception e) {
            log.error("Error converting BigInteger YYYYMMDD to LocalDate: {}", e.getMessage());
            throw e;
        }
    }
}
