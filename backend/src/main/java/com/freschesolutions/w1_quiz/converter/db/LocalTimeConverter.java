package com.freschesolutions.w1_quiz.converter.db;

import java.time.LocalTime;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class LocalTimeConverter implements AttributeConverter<LocalTime, java.sql.Time> {

    @Override
    public java.sql.Time convertToDatabaseColumn(LocalTime attribute) {
        if (attribute == null) {
            return java.sql.Time.valueOf(LocalTime.of(0, 0, 0));
        }
        return java.sql.Time.valueOf(attribute);
    }

    @Override
    public LocalTime convertToEntityAttribute(java.sql.Time dbData) {
        if (dbData == null) {
            return null;
        }
        return dbData.toLocalTime();
    }
}
