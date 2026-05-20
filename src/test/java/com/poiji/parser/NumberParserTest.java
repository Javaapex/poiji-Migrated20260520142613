package com.poiji.parser;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

public class NumberParserTest {

    private NumberParser parserUS;
    private NumberParser parserDE;

    @BeforeEach
    void setUp() {
        parserUS = new NumberParser(NumberFormat.getInstance(Locale.US));
        parserDE = new NumberParser(NumberFormat.getInstance(Locale.GERMANY));
    }

    @Test
    void parse_validInteger_returnsCorrectNumber() {
        Number result = parserUS.parse("42");
        assertEquals(42L, result.longValue());
    }

    @Test
    void parse_validDecimal_returnsCorrectNumber() {
        Number result = parserUS.parse("3.14");
        assertEquals(3.14, result.doubleValue(), 0.0001);
    }

    @Test
    void parse_negativeNumber_returnsCorrectNumber() {
        Number result = parserUS.parse("-100");
        assertEquals(-100L, result.longValue());
    }

    @Test
    void parse_nullValue_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> parserUS.parse(null));
    }

    @Test
    void parse_emptyString_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> parserUS.parse(""));
    }

    @Test
    void parse_blankString_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> parserUS.parse("   "));
    }

    @Test
    void parse_nonNumericString_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> parserUS.parse("abc"));
    }

    @Test
    void parse_partiallyNumericString_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> parserUS.parse("123abc"));
    }

    @Test
    void parse_stringWithLeadingSpaces_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> parserUS.parse("  123"));
    }

    @Test
    void parse_stringWithTrailingSpaces_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> parserUS.parse("123  "));
    }

    @Test
    void parse_zero_returnsZero() {
        Number result = parserUS.parse("0");
        assertEquals(0L, result.longValue());
    }

    @Test
    void parse_largeNumber_returnsCorrectValue() {
        Number result = parserUS.parse("1000000");
        assertEquals(1000000L, result.longValue());
    }

    @Test
    void parse_numberWithThousandsSeparatorUS_returnsCorrectValue() {
        Number result = parserUS.parse("1,000,000");
        assertEquals(1000000L, result.longValue());
    }

    @Test
    void parse_germanLocaleDecimal_returnsCorrectValue() {
        Number result = parserDE.parse("3,14");
        assertEquals(3.14, result.doubleValue(), 0.0001);
    }

    @Test
    void parse_germanLocaleThousandsSeparator_returnsCorrectValue() {
        Number result = parserDE.parse("1.000");
        assertEquals(1000L, result.longValue());
    }

    @Test
    void parse_usDotSeparatorInGermanLocale_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> parserDE.parse("3.14"));
    }

    @Test
    void parse_singleDigit_returnsCorrectValue() {
        Number result = parserUS.parse("7");
        assertEquals(7L, result.longValue());
    }

    @Test
    void parse_negativeDecimal_returnsCorrectValue() {
        Number result = parserUS.parse("-3.14");
        assertEquals(-3.14, result.doubleValue(), 0.0001);
    }

    @Test
    void parse_specialCharacterOnly_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> parserUS.parse("$"));
    }

    @Test
    void parse_dotOnly_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> parserUS.parse("."));
    }

    @Test
    void parse_commaOnly_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> parserUS.parse(","));
    }

    @Test
    void parse_withCustomDecimalFormat_returnsCorrectValue() {
        DecimalFormat df = new DecimalFormat("#.##");
        NumberParser customParser = new NumberParser(df);
        Number result = customParser.parse("2.75");
        assertEquals(2.75, result.doubleValue(), 0.0001);
    }

    @Test
    void parse_withCustomDecimalFormat_invalidInput_throwsNumberFormatException() {
        DecimalFormat df = new DecimalFormat("#.##");
        NumberParser customParser = new NumberParser(df);
        assertThrows(NumberFormatException.class, () -> customParser.parse("xyz"));
    }

    @Test
    void parse_tabCharacter_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> parserUS.parse("\t"));
    }

    @Test
    void parse_newlineCharacter_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> parserUS.parse("\n"));
    }

    @Test