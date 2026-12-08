package com.freschesolutions.w1_quiz.converter.db;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.freschesolutions.w1_quiz.converter.*;

@Converter
public class BigDecimalCYYMMDDToLocalDateConverter implements AttributeConverter<LocalDate, BigDecimal> {
    private static final Logger log = LoggerFactory.getLogger(BigDecimalCYYMMDDToLocalDateConverter.class);

    @Override
    public BigDecimal convertToDatabaseColumn(LocalDate date) {
        try {
            if (date == null) {
                log.trace("Converting LocalDate null to database zero");
                return BigDecimal.ZERO;
            }

            int year = date.getYear();

            // Handle dates before 1900 with negative CYYMMDD format
            if (year < 1900) {
                if (year < 1800) {
                    log.warn("Date {} is before 1800, storing as zero", date);
                    return BigDecimal.ZERO;
                }

                log.trace("Converting LocalDate {} (before 1900) to negative database format", date);

                long dteValue =
                        (100 - date.getDayOfMonth()) + ((99 - date.getMonthValue()) * 100L) + ((1899 - year) * 10000L);

                BigDecimal dbValue = new BigDecimal(-dteValue);
                log.trace("Converted LocalDate {} to negative BigDecimal {}", date, dbValue);
                return dbValue;
            }

            // Validate date is within RPG century range (1900-2099)
            if (year >= 2100) {
                log.warn("Date {} is outside valid RPG century range (1900-2099), storing as zero", date);
                return BigDecimal.ZERO;
            }

            log.trace("Converting LocalDate {} to database", date);

            String formatted =
                    new DateConverter(date, DateFormatKeywords.CYMD0).formatToString(DateFormatKeywords.CYMD0);
            BigDecimal dbValue = new BigDecimal(formatted);

            log.trace("Converted LocalDate {} to BigDecimal {}", date, dbValue);
            return dbValue;
        } catch (Exception e) {
            log.error("Error converting LocalDate to BigDecimal CYYMMDD: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    public LocalDate convertToEntityAttribute(BigDecimal dbData) {
        try {
            if (dbData == null || dbData.intValue() == 0) {
                log.trace("Converting BigDecimal null/zero to LocalDate null (IBM i convention: 0 = empty date)");
                // Return null for 0 values (IBM i convention for empty dates)
                return null;
            }

            log.trace("Converting BigDecimal {} from database", dbData);

            int dbValue = dbData.intValue();

            // Handle negative values for dates before 1900
            if (dbValue < 0) {
                log.trace("Converting negative BigDecimal {} (date before 1900) from database", dbData);

                // Convert value from negative for dates < 1900-01-01
                int workValue = -dbValue;
                int day = workValue % 100;
                workValue /= 100;
                int month = workValue % 100;
                workValue /= 100;

                // For dates < 1900-01-01, flip day and month: 1=99, 2=98, etc...
                month = 99 - month;
                day = 100 - day;

                // Value for C is less than zero, YY is 98=1801, 97=1802, ..., 01=1898, 00=1899
                int year = 1899 - workValue;

                LocalDate date = LocalDate.of(year, month, day);
                log.trace("Converted negative BigDecimal {} to LocalDate {}", dbData, date);
                return date;
            }

            String dateString = String.format("%07d", dbValue);
            LocalDate date = new DateConverter(dateString, DateFormatKeywords.CYMD0).getLocalDate();

            log.trace("Converted BigDecimal {} to LocalDate {}", dbData, date);
            return date;
        } catch (Exception e) {
            log.error("Error converting BigDecimal CYYMMDD to LocalDate: {}", e.getMessage());
            throw e;
        }
    }
}
