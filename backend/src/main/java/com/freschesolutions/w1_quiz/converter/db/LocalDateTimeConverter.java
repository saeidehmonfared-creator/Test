package com.freschesolutions.w1_quiz.converter.db;

import java.time.LocalDateTime;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class LocalDateTimeConverter implements AttributeConverter<LocalDateTime, java.sql.Timestamp> {

    @Override
    public java.sql.Timestamp convertToDatabaseColumn(LocalDateTime attribute) {
        if (attribute == null) {
            return java.sql.Timestamp.valueOf(LocalDateTime.of(1, 1, 1, 0, 0, 0, 0));
        }
        return java.sql.Timestamp.valueOf(attribute);
    }

    @Override
    public LocalDateTime convertToEntityAttribute(java.sql.Timestamp dbData) {
        if (dbData == null) {
            return null;
        }
        return dbData.toLocalDateTime();
    }
}
