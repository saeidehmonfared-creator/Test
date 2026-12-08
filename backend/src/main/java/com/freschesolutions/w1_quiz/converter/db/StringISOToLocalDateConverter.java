package com.freschesolutions.w1_quiz.converter.db;

import java.time.LocalDate;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.freschesolutions.w1_quiz.converter.*;

@Converter
public class StringISOToLocalDateConverter implements AttributeConverter<LocalDate, String> {
    private static final Logger log = LoggerFactory.getLogger(StringISOToLocalDateConverter.class);

    @Override
    public String convertToDatabaseColumn(LocalDate date) {
        try {
            if (date == null) {
                log.trace("Converting LocalDate null to database");
                return "          ";
            }
            log.trace("Converting LocalDate {} to database", date);

            String dbValue = new DateConverter(date, DateFormatKeywords.ISO).formatToString(DateFormatKeywords.ISO);

            log.trace("Converted LocalDate {} to String {}", date, dbValue);
            return dbValue;
        } catch (Exception e) {
            log.error("Error converting LocalDate to String ISO: {}", e.getMessage());
            throw e;
        }
    }

    @Override
    public LocalDate convertToEntityAttribute(String dbData) {
        try {
            if (StringUtils.isBlank(dbData)) {
                log.trace("Converting String null/empty to LocalDate");
                // Return default date instead of null for RPG compatibility
                return DateFormatKeywords.ISO.getDefaultValue();
            }
            log.trace("Converting String {} from database", dbData);

            LocalDate date = new DateConverter(dbData.trim(), DateFormatKeywords.ISO).getLocalDate();

            log.trace("Converted String {} to LocalDate {}", dbData, date);
            return date;
        } catch (Exception e) {
            log.error("Error converting String ISO to LocalDate: {}", e.getMessage());
            throw e;
        }
    }
}
