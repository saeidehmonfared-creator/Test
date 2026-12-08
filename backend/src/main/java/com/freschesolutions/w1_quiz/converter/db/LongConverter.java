package com.freschesolutions.w1_quiz.converter.db;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class LongConverter implements AttributeConverter<Long, Long> {

    @Override
    public Long convertToDatabaseColumn(Long attribute) {
        if (attribute == null) {
            return 0L;
        }
        return attribute;
    }

    @Override
    public Long convertToEntityAttribute(Long dbData) {
        return dbData;
    }
}
