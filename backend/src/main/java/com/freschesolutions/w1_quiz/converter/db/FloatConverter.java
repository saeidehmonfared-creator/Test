package com.freschesolutions.w1_quiz.converter.db;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class FloatConverter implements AttributeConverter<Float, Float> {

    @Override
    public Float convertToDatabaseColumn(Float attribute) {
        if (attribute == null) {
            return 0.0F;
        }
        return attribute;
    }

    @Override
    public Float convertToEntityAttribute(Float dbData) {
        return dbData;
    }
}
