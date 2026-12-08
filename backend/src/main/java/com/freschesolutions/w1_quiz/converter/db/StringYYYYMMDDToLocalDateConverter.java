package com.freschesolutions.w1_quiz.converter.db;

import java.time.LocalDate;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.freschesolutions.w1_quiz.converter.*;

@Converter
public class StringYYYYMMDDToLocalDateConverter implements AttributeConverter<LocalDate, String> {
    private static final Logger log = LoggerFactory.getLogger(StringYYYYMMDDToLocalDateConverter.class);

    @Override
    public String convertToDatabaseColumn(LocalDate date) {
        try {
            if (date == null) {
                log.trace("Converting LocalDate null to database");
                return "        ";
            }
            log.trace("Converting LocalDate {} to database", date);

            String dbValue = new DateConverter(date, DateFormatKeywords.ISO0).formatToString(DateFormatKeywords.ISO0);

            log.trace("Converted LocalDate {} to String {}", date, dbValue);
            return dbValue;
        } catch (Exception e) {
            log.error("Error converting LocalDate to String YYYYMMDD: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    public LocalDate convertToEntityAttribute(String dbData) {
        try {
            if (StringUtils.isBlank(dbData)) {
                log.trace("Converting String null/empty/zero to LocalDate");
                // Return default date instead of null for RPG compatibility
                return DateFormatKeywords.ISO0.getDefaultValue();
            }
            log.trace("Converting String {} from database", dbData);

            LocalDate date = new DateConverter(dbData.trim(), DateFormatKeywords.ISO0).getLocalDate();

            log.trace("Converted String {} to LocalDate {}", dbData, date);
            return date;
        } catch (Exception e) {
            log.error("Error converting String YYYYMMDD to LocalDate: {}", e.getMessage());
            throw e;
        }
    }
}
