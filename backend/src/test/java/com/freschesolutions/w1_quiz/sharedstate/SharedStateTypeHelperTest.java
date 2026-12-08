package com.freschesolutions.w1_quiz.sharedstate;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.freschesolutions.w1_quiz.tool.sharedstate.SharedStateTypeHelper;

@DisplayName("SharedStateTypeHelper Tests")
class SharedStateTypeHelperTest {

    private SharedStateTypeHelper typeHelper;

    @BeforeEach
    void setUp() {
        typeHelper = new SharedStateTypeHelper();
    }

    // -------------------------------------------------------------
    // CHAR HANDLING (pad, truncate, null, empty)
    // -------------------------------------------------------------

    @Test
    @DisplayName("Should pad string to given length")
    void shouldPadString() {
        assertEquals("Test      ", typeHelper.setStringValue("Test", 10));
    }

    @Test
    @DisplayName("Should truncate string when exceeding length")
    void shouldTruncateString() {
        assertEquals("VeryL", typeHelper.setStringValue("VeryLongString", 5));
    }

    @Test
    @DisplayName("Should handle null string as padded blanks")
    void shouldHandleNullString() {
        assertEquals("          ", typeHelper.setStringValue(null, 10));
    }

    @Test
    @DisplayName("Should handle empty string as padded blanks")
    void shouldHandleEmptyString() {
        assertEquals("          ", typeHelper.setStringValue("", 10));
    }

    // -------------------------------------------------------------
    // BOOLEAN HANDLING (*LGL)
    // -------------------------------------------------------------

    @Test
    @DisplayName("Should convert boolean true to '1'")
    void shouldConvertTrue() {
        assertEquals("1", typeHelper.setBooleanValue(true));
    }

    @Test
    @DisplayName("Should convert boolean false to '0'")
    void shouldConvertFalse() {
        assertEquals("0", typeHelper.setBooleanValue(false));
    }

    @Test
    @DisplayName("Should parse '1' as true and '0' as false")
    void shouldParseBoolean() {
        assertTrue(typeHelper.getBooleanValue("1"));
        assertFalse(typeHelper.getBooleanValue("0"));
    }

    // -------------------------------------------------------------
    // DECIMAL HANDLING (*DEC)
    // -------------------------------------------------------------

    @Test
    @DisplayName("Should parse decimal string")
    void shouldParseDecimal() {
        assertEquals(new BigDecimal("123.45"), typeHelper.getDecimalValue("123.45"));
    }

    @Test
    @DisplayName("Should format decimal with rounding and padding")
    void shouldFormatDecimal() {
        assertEquals("0000123.46", typeHelper.setDecimalValue(new BigDecimal("123.456"), 10, 2));
    }

    @Test
    @DisplayName("Should format decimal with zero decimals")
    void shouldFormatDecimalZeroDecimals() {
        assertEquals("00123", typeHelper.setDecimalValue(new BigDecimal("123.456"), 5, 0));
    }

    @Test
    @DisplayName("Should handle zero decimal")
    void shouldHandleZeroDecimal() {
        assertEquals("00000.00", typeHelper.setDecimalValue(BigDecimal.ZERO, 8, 2));
    }

    @Test
    @DisplayName("Should handle negative decimal values")
    void shouldFormatNegativeDecimal() {
        assertEquals("-000123.45", typeHelper.setDecimalValue(new BigDecimal("-123.45"), 10, 2));
    }

    @Test
    @DisplayName("Should parse negative decimal string")
    void shouldParseNegativeDecimal() {
        assertEquals(new BigDecimal("-123.45"), typeHelper.getDecimalValue("-123.45"));
    }

    @Test
    @DisplayName("Should round long decimal correctly")
    void shouldRoundLongDecimal() {
        assertEquals("01000.00", typeHelper.setDecimalValue(new BigDecimal("999.999"), 8, 2));
    }

    // -------------------------------------------------------------
    // GENERIC convertValueToString
    // -------------------------------------------------------------

    @Test
    @DisplayName("convertValueToString for CHAR returns value unchanged")
    void shouldConvertChar() {
        assertEquals("Test", typeHelper.convertValueToString("Test", "*CHAR"));
    }

    @Test
    @DisplayName("convertValueToString for LGL")
    void shouldConvertLgl() {
        assertEquals("1", typeHelper.convertValueToString(true, "*LGL"));
        assertEquals("0", typeHelper.convertValueToString(false, "*LGL"));
    }

    @Test
    @DisplayName("convertValueToString for DEC")
    void shouldConvertDec() {
        assertEquals("42", typeHelper.convertValueToString(42, "*DEC"));
        assertEquals("123.45", typeHelper.convertValueToString(new BigDecimal("123.45"), "*DEC"));
    }
}
