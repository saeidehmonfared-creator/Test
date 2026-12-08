package com.freschesolutions.w1_quiz.converter.db;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class ShortConverter implements AttributeConverter<Short, Short> {

    @Override
    public Short convertToDatabaseColumn(Short attribute) {
        if (attribute == null) {
            return (short) 0;
        }
        return attribute;
    }

    @Override
    public Short convertToEntityAttribute(Short dbData) {
        return dbData;
    }
}
