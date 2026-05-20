package com.poiji.bind.mapping;

import org.apache.poi.xssf.model.StylesTable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PoijiNumberFormatTest {

    private PoijiNumberFormat poijiNumberFormat;

    @Mock
    private StylesTable stylesTable;

    @BeforeEach
    void setUp() {
        poijiNumberFormat = new PoijiNumberFormat();
    }

    @Test
    void testPutAndGetNumberFormat_basicEntry() {
        short index = 1;
        String fmt = "#,##0.00";

        poijiNumberFormat.putNumberFormat(index, fmt);

        String result = poijiNumberFormat.getNumberFormatAt(index);
        assertEquals("#,##0.00", result);
    }

    @Test
    void testPutAndGetNumberFormat_multipleEntries() {
        poijiNumberFormat.putNumberFormat((short) 1, "0.00");
        poijiNumberFormat.putNumberFormat((short) 2, "#,##0");
        poijiNumberFormat.putNumberFormat((short) 3, "yyyy-MM-dd");

        assertEquals("0.00", poijiNumberFormat.getNumberFormatAt((short) 1));
        assertEquals("#,##0", poijiNumberFormat.getNumberFormatAt((short) 2));
        assertEquals("yyyy-MM-dd", poijiNumberFormat.getNumberFormatAt((short) 3));
    }

    @Test
    void testGetNumberFormatAt_nonExistentKey_returnsNull() {
        short nonExistentIndex = 99;

        String result = poijiNumberFormat.getNumberFormatAt(nonExistentIndex);

        assertNull(result);
    }

    @Test
    void testPutNumberFormat_overwritesExistingEntry() {
        short index = 5;
        poijiNumberFormat.putNumberFormat(index, "0.00");
        poijiNumberFormat.putNumberFormat(index, "#,##0.000");

        String result = poijiNumberFormat.getNumberFormatAt(index);
        assertEquals("#,##0.000", result);
    }

    @Test
    void testPutNumberFormat_withNullFormat() {
        short index = 10;
        poijiNumberFormat.putNumberFormat(index, null);

        String result = poijiNumberFormat.getNumberFormatAt(index);
        assertNull(result);
    }

    @Test
    void testPutNumberFormat_withEmptyStringFormat() {
        short index = 7;
        poijiNumberFormat.putNumberFormat(index, "");

        String result = poijiNumberFormat.getNumberFormatAt(index);
        assertEquals("", result);
    }

    @Test
    void testPutNumberFormat_withZeroIndex() {
        short index = 0;
        String fmt = "General";

        poijiNumberFormat.putNumberFormat(index, fmt);

        assertEquals("General", poijiNumberFormat.getNumberFormatAt(index));
    }

    @Test
    void testPutNumberFormat_withMaxShortIndex() {
        short index = Short.MAX_VALUE;
        String fmt = "0%";

        poijiNumberFormat.putNumberFormat(index, fmt);

        assertEquals("0%", poijiNumberFormat.getNumberFormatAt(index));
    }

    @Test
    void testOverrideExcelNumberFormats_callsStylesPutForEachEntry() {
        poijiNumberFormat.putNumberFormat((short) 1, "0.00");
        poijiNumberFormat.putNumberFormat((short) 2, "#,##0");

        poijiNumberFormat.overrideExcelNumberFormats(stylesTable);

        verify(stylesTable, times(1)).putNumberFormat((short) 1, "0.00");
        verify(stylesTable, times(1)).putNumberFormat((short) 2, "#,##0");
        verifyNoMoreInteractions(stylesTable);
    }

    @Test
    void testOverrideExcelNumberFormats_withNoEntries_doesNotCallStyles() {
        poijiNumberFormat.overrideExcelNumberFormats(stylesTable);

        verifyNoInteractions(stylesTable);
    }

    @Test
    void testOverrideExcelNumberFormats_withSingleEntry() {
        short index = 3;
        String fmt = "yyyy-MM-dd";
        poijiNumberFormat.putNumberFormat(index, fmt);

        poijiNumberFormat.overrideExcelNumberFormats(stylesTable);

        verify(stylesTable, times(1)).putNumberFormat(index, fmt);
        verifyNoMoreInteractions(stylesTable);
    }

    @Test
    void testOverrideExcelNumberFormats_withNullFormat_stillCallsStyles() {
        short index = 4;
        poijiNumberFormat.putNumberFormat(index, null);

        poijiNumberFormat.overrideExcelNumberFormats(stylesTable);

        verify(stylesTable, times(1)).putNumberFormat(index, null);
    }

    @Test
    void testGetNumberFormatAt_afterMultiplePuts_returnsCorrectValues() {
        poijiNumberFormat.putNumberFormat((short) 10, "format10");
        poijiNumberFormat.putNumberFormat((short) 20, "format20");
        poijiNumberFormat.putNumberFormat((short) 30, "format30");

        assertEquals("format10", poijiNumberFormat.getNumberFormatAt((short) 10));
        assertEquals("format20", po