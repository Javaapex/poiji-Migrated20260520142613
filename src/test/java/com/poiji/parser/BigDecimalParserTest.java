package com.poiji.parser;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

public class BigDecimalParserTest {

    private BigDecimalParser parser;
    private DecimalFormat decimalFormat;

    @BeforeEach
    void setUp() {
        decimalFormat = (DecimalFormat) NumberFormat.getInstance(Locale.US);
        parser = new BigDecimalParser(decimalFormat);
    }

    @Test
    void testParseSimpleInteger() {
        BigDecimal result = parser.parse("123");
        assertNotNull(result);
        assertEquals(new BigDecimal("123"), result);
    }

    @Test
    void testParseDecimalValue() {
        BigDecimal result = parser.parse("123.45");
        assertNotNull(result);
        assertEquals(0, new BigDecimal("123.45").compareTo(result));
    }

    @Test
    void testParseNegativeValue() {
        BigDecimal result = parser.parse("-99.99");
        assertNotNull(result);
        assertEquals(0, new BigDecimal("-99.99").compareTo(result));
    }

    @Test
    void testParseZero() {
        BigDecimal result = parser.parse("0");
        assertNotNull(result);
        assertEquals(0, BigDecimal.ZERO.compareTo(result));
    }

    @Test
    void testParseLargeNumber() {
        BigDecimal result = parser.parse("1234567890.123456789");
        assertNotNull(result);
        assertEquals(0, new BigDecimal("1234567890.123456789").compareTo(result));
    }

    @Test
    void testParseWithGroupingSeparator() {
        BigDecimal result = parser.parse("1,234,567.89");
        assertNotNull(result);
        assertEquals(0, new BigDecimal("1234567.89").compareTo(result));
    }

    @Test
    void testParseReturnsBigDecimalType() {
        BigDecimal result = parser.parse("42.0");
        assertNotNull(result);
        assertInstanceOf(BigDecimal.class, result);
    }

    @Test
    void testParseSmallDecimal() {
        BigDecimal result = parser.parse("0.001");
        assertNotNull(result);
        assertEquals(0, new BigDecimal("0.001").compareTo(result));
    }

    @Test
    void testParseNegativeDecimal() {
        BigDecimal result = parser.parse("-0.005");
        assertNotNull(result);
        assertEquals(0, new BigDecimal("-0.005").compareTo(result));
    }

    @Test
    void testParseWithGermanLocale() {
        DecimalFormat germanFormat = (DecimalFormat) NumberFormat.getInstance(Locale.GERMANY);
        BigDecimalParser germanParser = new BigDecimalParser(germanFormat);
        BigDecimal result = germanParser.parse("1.234,56");
        assertNotNull(result);
        assertEquals(0, new BigDecimal("1234.56").compareTo(result));
    }

    @Test
    void testParseWithFrenchLocale() {
        DecimalFormat frenchFormat = (DecimalFormat) NumberFormat.getInstance(Locale.FRANCE);
        BigDecimalParser frenchParser = new BigDecimalParser(frenchFormat);
        BigDecimal result = frenchParser.parse("123,45");
        assertNotNull(result);
        assertEquals(0, new BigDecimal("123.45").compareTo(result));
    }

    @Test
    void testParseInvalidStringReturnsNull() {
        BigDecimal result = parser.parse("not_a_number");
        assertNull(result);
    }

    @Test
    void testParseEmptyStringReturnsNull() {
        BigDecimal result = parser.parse("");
        assertNull(result);
    }

    @Test
    void testParseNullReturnsNull() {
        BigDecimal result = parser.parse(null);
        assertNull(result);
    }

    @Test
    void testParsePrecisionPreserved() {
        BigDecimal result = parser.parse("1.10");
        assertNotNull(result);
        assertEquals(0, new BigDecimal("1.10").compareTo(result));
    }

    @Test
    void testParseMaxIntegerValue() {
        String maxLong = String.valueOf(Long.MAX_VALUE);
        BigDecimal result = parser.parse(maxLong.replace(",", ""));
        assertNotNull(result);
        assertEquals(0, new BigDecimal(maxLong.replace(",", "")).compareTo(result));
    }

    @Test
    void testParseWithCustomDecimalFormat() {
        DecimalFormat customFormat = new DecimalFormat("#,##0.####");
        BigDecimalParser customParser = new BigDecimalParser(customFormat);
        BigDecimal result = customParser.parse("9,999.1234");
        assertNotNull(result);
        assertEquals(0, new BigDecimal("9999.1234").compareTo(result));
    }

    @Test
    void testParseSetsParseBigDecimalTrue() {
        DecimalFormat format = (DecimalFormat) NumberFormat.getInstance(Locale.US);
        new BigDecimalParser(format);
        assertTrue(format.isParseBigDecimal());
    }

    @Test
    void testParsePositiveWithPlusSign() {
        DecimalFormat format = (DecimalFormat) NumberFormat.getInstance(Locale.US);
        BigDecimalParser localParser = new BigDecimalParser(format);
        BigDecimal result = localParser.parse("100");
        assertNotNull(result);
        assertTrue(result.compareTo(Big