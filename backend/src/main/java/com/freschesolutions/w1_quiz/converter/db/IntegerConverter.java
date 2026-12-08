package com.freschesolutions.w1_quiz.converter.db;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class IntegerConverter implements AttributeConverter<Integer, Integer> {

    @Override
    public Integer convertToDatabaseColumn(Integer attribute) {
        if (attribute == null) {
            return 0;
        }
        return attribute;
    }

    @Override
    public Integer convertToEntityAttribute(Integer dbData) {
        return dbData;
    }
}
