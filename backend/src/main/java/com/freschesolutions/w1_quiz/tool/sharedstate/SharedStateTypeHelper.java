package com.freschesolutions.w1_quiz.tool.sharedstate;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

@Component
public class SharedStateTypeHelper {

    public static final String TYPE_CHAR = "*CHAR";
    public static final String TYPE_DEC = "*DEC";
    public static final String TYPE_LGL = "*LGL";

    public static final String LOGICAL_TRUE = "1";
    public static final String LOGICAL_FALSE = "0";

    /* ============================================================
       STRING HANDLING
    ============================================================ */
    public String setStringValue(String value, int length) {
        if (value == null) value = "";
        return value.length() > length ? value.substring(0, length) : String.format("%-" + length + "s", value);
    }

    /* ============================================================
       DECIMAL HANDLING
    ============================================================ */
    public BigDecimal getDecimalValue(String value) {
        if (StringUtils.isBlank(value)) return BigDecimal.ZERO;

        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException ignored) {
            return BigDecimal.ZERO;
        }
    }

    public String setDecimalValue(BigDecimal value, int length, int decimals) {
        if (value == null) value = BigDecimal.ZERO;
        value = value.setScale(decimals, RoundingMode.HALF_UP);

        String format = "%0" + length + "." + decimals + "f";
        return String.format(format, value);
    }

    private String convertDecimalToString(Object value) {
        if (value instanceof BigDecimal) {
            return value.toString();
        }
        if (value instanceof Number) {
            return new BigDecimal(value.toString()).toString();
        }
        if (value instanceof String) {
            try {
                return new BigDecimal(((String) value).trim()).toString();
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Invalid decimal value: " + value + ". Must be a valid number.");
            }
        }

        throw new IllegalArgumentException("Decimal shared state requires BigDecimal, Number, or String, got: "
                + value.getClass().getName());
    }

    /* ============================================================
       LOGICAL HANDLING
    ============================================================ */
    public boolean getBooleanValue(String value) {
        return LOGICAL_TRUE.equals(value);
    }

    public String setBooleanValue(boolean value) {
        return value ? LOGICAL_TRUE : LOGICAL_FALSE;
    }

    private String convertLogicalToString(Object value) {
        if (value instanceof Boolean) {
            return setBooleanValue((Boolean) value);
        }

        if (value instanceof String) {
            String v = ((String) value).trim();

            if ("1".equals(v) || "true".equalsIgnoreCase(v)) return LOGICAL_TRUE;
            if ("0".equals(v) || "false".equalsIgnoreCase(v)) return LOGICAL_FALSE;

            throw new IllegalArgumentException("Invalid boolean value: " + v);
        }

        throw new IllegalArgumentException("Logical shared state requires Boolean or String, got: "
                + value.getClass().getName());
    }

    /* ============================================================
       OBJECT → STRING CONVERSION
    ============================================================ */
    public String convertValueToString(Object value, String type) {
        if (value == null) return "";

        switch (type) {
            case TYPE_CHAR:
                return value.toString();
            case TYPE_DEC:
                return convertDecimalToString(value);
            case TYPE_LGL:
                return convertLogicalToString(value);
            default:
                return value.toString();
        }
    }

    /* ============================================================
       STRING → TYPED VALUE CONVERSION
    ============================================================ */
    public Object convertStringToValue(String value, String type) {
        if (value == null) value = "";

        switch (type) {
            case TYPE_CHAR:
                return value;
            case TYPE_DEC:
                return getDecimalValue(value);
            case TYPE_LGL:
                return getBooleanValue(value);
            default:
                return value;
        }
    }
}
