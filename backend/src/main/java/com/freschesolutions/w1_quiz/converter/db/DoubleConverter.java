package com.freschesolutions.w1_quiz.converter.db;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class DoubleConverter implements AttributeConverter<Double, Double> {

    @Override
    public Double convertToDatabaseColumn(Double attribute) {
        if (attribute == null) {
            return 0.0D;
        }
        return attribute;
    }

    @Override
    public Double convertToEntityAttribute(Double dbData) {
        return dbData;
    }
}
