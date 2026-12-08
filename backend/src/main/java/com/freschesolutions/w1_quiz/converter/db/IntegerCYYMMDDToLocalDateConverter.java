package com.freschesolutions.w1_quiz.converter.db;

import java.time.LocalDate;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.freschesolutions.w1_quiz.converter.*;

@Converter
public class IntegerCYYMMDDToLocalDateConverter implements AttributeConverter<LocalDate, Integer> {
    private static final Logger log = LoggerFactory.getLogger(IntegerCYYMMDDToLocalDateConverter.class);

    @Override
    public Integer convertToDatabaseColumn(LocalDate date) {
        try {
            if (date == null) {
                log.trace("Converting LocalDate null to database zero");
                // Return 0 instead of null for RPG compatibility
                return 0;
            }

            int year = date.getYear();

            // Handle dates before 1900 with negative CYYMMDD format
            if (year < 1900) {
                if (year < 1800) {
                    log.warn("Date {} is before 1800, storing as zero", date);
                    return 0;
                }

                log.trace("Converting LocalDate {} (before 1900) to negative database format", date);

                long dteValue =
                        (100 - date.getDayOfMonth()) + ((99 - date.getMonthValue()) * 100L) + ((1899 - year) * 10000L);

                Integer dbValue = (int) -dteValue;
                log.trace("Converted LocalDate {} to negative Integer {}", date, dbValue);
                return dbValue;
            }

            log.trace("Converting LocalDate {} to database", date);

            String formatted =
                    new DateConverter(date, DateFormatKeywords.CYMD0).formatToString(DateFormatKeywords.CYMD0);
            Integer dbValue = Integer.valueOf(formatted);

            log.trace("Converted LocalDate {} to Integer {}", date, dbValue);
            return dbValue;
        } catch (Exception e) {
            log.error("Error converting LocalDate to Integer CYYMMDD: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    public LocalDate convertToEntityAttribute(Integer dbData) {
        try {
            if (dbData == null || dbData == 0) {
                log.trace("Converting Integer null/zero to LocalDate null (IBM i convention: 0 = empty date)");
                // Return null for 0 values (IBM i convention for empty dates)
                return null;
            }

            log.trace("Converting Integer {} from database", dbData);

            // Handle negative values for dates before 1900
            if (dbData < 0) {
                log.trace("Converting negative Integer {} (date before 1900) from database", dbData);

                // Convert value from negative for dates < 1900-01-01
                int workValue = -dbData;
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
                log.trace("Converted negative Integer {} to LocalDate {}", dbData, date);
                return date;
            }

            String dateString = String.format("%07d", dbData);
            LocalDate date = new DateConverter(dateString, DateFormatKeywords.CYMD0).getLocalDate();

            log.trace("Converted Integer {} to LocalDate {}", dbData, date);
            return date;
        } catch (Exception e) {
            log.error("Error converting Integer CYYMMDD to LocalDate: {}", e.getMessage());
            throw e;
        }
    }
}
