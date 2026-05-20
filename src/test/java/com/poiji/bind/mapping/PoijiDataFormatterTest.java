package com.poiji.bind.mapping;


import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import com.poiji.option.PoijiOptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class PoijiDataFormatterTest {

    private PoijiOptions rawDataOptions;
    private PoijiOptions nonRawDataOptions;

    @BeforeEach
    void setUp() {
        rawDataOptions = PoijiOptions.PoijiOptionsBuilder.settings()
                .rawData(true)
                .build();

        nonRawDataOptions = PoijiOptions.PoijiOptionsBuilder.settings()
                .rawData(false)
                .build();
    }

    // formatRawCellContents: non-date format, rawData=true => NumberToTextConverter result
    @Test
    void testFormatRawCellContents_nonDateFormat_rawDataTrue_returnsRawText() {
        PoijiDataFormatter formatter = new PoijiDataFormatter(rawDataOptions);
        // formatIndex=0 with "General" is not a date format
        String result = formatter.formatRawCellContents(12345.678, 0, "General", false);
        // NumberToTextConverter.toText(12345.678)
        String expected = org.apache.poi.ss.util.NumberToTextConverter.toText(12345.678);
        assertEquals(expected, result);
    }

    @Test
    void testFormatRawCellContents_nonDateFormat_rawDataTrue_integerValue() {
        PoijiDataFormatter formatter = new PoijiDataFormatter(rawDataOptions);
        String result = formatter.formatRawCellContents(42.0, 0, "General", false);
        String expected = org.apache.poi.ss.util.NumberToTextConverter.toText(42.0);
        assertEquals(expected, result);
    }

    @Test
    void testFormatRawCellContents_nonDateFormat_rawDataTrue_negativeValue() {
        PoijiDataFormatter formatter = new PoijiDataFormatter(rawDataOptions);
        String result = formatter.formatRawCellContents(-99.5, 0, "General", false);
        String expected = org.apache.poi.ss.util.NumberToTextConverter.toText(-99.5);
        assertEquals(expected, result);
    }

    @Test
    void testFormatRawCellContents_nonDateFormat_rawDataTrue_zeroValue() {
        PoijiDataFormatter formatter = new PoijiDataFormatter(rawDataOptions);
        String result = formatter.formatRawCellContents(0.0, 0, "General", false);
        String expected = org.apache.poi.ss.util.NumberToTextConverter.toText(0.0);
        assertEquals(expected, result);
    }

    // formatRawCellContents: non-date format, rawData=false => delegates to super
    @Test
    void testFormatRawCellContents_nonDateFormat_rawDataFalse_delegatesToSuper() {
        PoijiDataFormatter formatter = new PoijiDataFormatter(nonRawDataOptions);
        // When rawData=false, should delegate to DataFormatter.formatRawCellContents
        // DataFormatter with "General" format and value 42.0 typically returns "42"
        String result = formatter.formatRawCellContents(42.0, 0, "General", false);
        assertNotNull(result);
        // Should NOT be the raw NumberToTextConverter output necessarily,
        // but DataFormatter formats it differently (e.g. "42" vs "42")
        // The key check: it should not throw and should return a non-null string
        assertFalse(result.isEmpty());
    }

    @Test
    void testFormatRawCellContents_nonDateFormat_rawDataFalse_largeNumber() {
        PoijiDataFormatter formatter = new PoijiDataFormatter(nonRawDataOptions);
        String result = formatter.formatRawCellContents(1000000.0, 0, "General", false);
        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    // formatRawCellContents: date format, rawData=true => delegates to super (not raw)
    @Test
    void testFormatRawCellContents_dateFormat_rawDataTrue_delegatesToSuper() {
        PoijiDataFormatter formatter = new PoijiDataFormatter(rawDataOptions);
        // formatIndex=14 is a built-in date format "m/d/yy"
        // Even with rawData=true, date formats should delegate to super
        String result = formatter.formatRawCellContents(44000.0, 14, "m/d/yy", false);
        assertNotNull(result);
        // Should NOT be the raw double text
        String rawText = org.apache.poi.ss.util.NumberToTextConverter.toText(44000.0);
        assertNotEquals(rawText, result);
    }

    @Test
    void testFormatRawCellContents_dateFormat_rawDataFalse_delegatesToSuper() {
        PoijiDataFormatter formatter = new PoijiDataFormatter(nonRawDataOptions);
        // formatIndex=14 is a built-in date format "m/d/yy"
        String result = formatter.formatRawCellContents(44000.0, 14, "m/d/yy", false);
        assertNotNull(result);
        String rawText = org.apache.poi.ss.util.NumberToTextConverter.toText(44000.0);
        assertNotEquals(rawText, result);
    }

    @Test
    void testFormatRawCellContents_dateFormat