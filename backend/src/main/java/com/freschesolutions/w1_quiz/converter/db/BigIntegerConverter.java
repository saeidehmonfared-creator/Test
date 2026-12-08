package com.freschesolutions.w1_quiz.converter.db;

import java.math.BigInteger;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class BigIntegerConverter implements AttributeConverter<BigInteger, BigInteger> {

    @Override
    public BigInteger convertToDatabaseColumn(BigInteger attribute) {
        if (attribute == null) {
            return BigInteger.ZERO;
        }
        return attribute;
    }

    @Override
    public BigInteger convertToEntityAttribute(BigInteger dbData) {
        return dbData;
    }
}
