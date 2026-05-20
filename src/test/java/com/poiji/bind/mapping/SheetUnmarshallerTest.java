package com.poiji.bind.mapping;

import com.poiji.annotation.ExcelCell;
import com.poiji.exception.PoijiException;
import com.poiji.option.PoijiOptions;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SheetUnmarshallerTest {

    @Mock
    private Sheet mockSheet;

    @Mock
    private HSSFWorkbook mockHSSFWorkbook;

    @Mock
    private XSSFWorkbook mockXSSFWorkbook;

    private PoijiOptions options;

    public static class SimpleModel {
        @ExcelCell(0)
        public String name;
    }

    @BeforeEach
    void setUp() {
        options = PoijiOptions.PoijiOptionsBuilder.settings().build();
    }

    @Test
    void testGetSheetNameReturnsEmpty() {
        when(mockSheet.getWorkbook()).thenReturn(mockHSSFWorkbook);
        SheetUnmarshaller unmarshaller = new SheetUnmarshaller(mockSheet, options);
        Optional<String> result = unmarshaller.getSheetName(SimpleModel.class, options);
        assertNotNull(result);
        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);
    }

    @Test
    void testGetSheetNameReturnsEmptyForAnyType() {
        when(mockSheet.getWorkbook()).thenReturn(mockXSSFWorkbook);
        SheetUnmarshaller unmarshaller = new SheetUnmarshaller(mockSheet, options);
        Optional<String> result = unmarshaller.getSheetName(Object.class, options);
        assertFalse(result.isPresent());
    }

    @Test
    void testGetSheetNameReturnsEmptyWithNullType() {
        when(mockSheet.getWorkbook()).thenReturn(mockHSSFWorkbook);
        SheetUnmarshaller unmarshaller = new SheetUnmarshaller(mockSheet, options);
        Optional<String> result = unmarshaller.getSheetName(null, options);
        assertFalse(result.isPresent());
    }

    @Test
    void testUnmarshalThrowsPoijiExceptionForUnsupportedWorkbook() {
        Workbook unsupportedWorkbook = mock(Workbook.class);
        when(mockSheet.getWorkbook()).thenReturn(unsupportedWorkbook);

        SheetUnmarshaller unmarshaller = new SheetUnmarshaller(mockSheet, options);

        PoijiException exception = assertThrows(PoijiException.class, () -> {
            unmarshaller.unmarshal(SimpleModel.class, obj -> {});
        });

        assertEquals("Workbook is not supported.", exception.getMessage());
    }

    @Test
    void testUnmarshalWithHSSFWorkbookDoesNotThrow() {
        HSSFWorkbook realHSSFWorkbook = new HSSFWorkbook();
        Sheet realSheet = realHSSFWorkbook.createSheet("TestSheet");

        PoijiOptions realOptions = PoijiOptions.PoijiOptionsBuilder.settings().build();
        SheetUnmarshaller unmarshaller = new SheetUnmarshaller(realSheet, realOptions);

        List<SimpleModel> results = new ArrayList<>();
        assertDoesNotThrow(() -> unmarshaller.unmarshal(SimpleModel.class, results::add));
    }

    @Test
    void testUnmarshalWithXSSFWorkbookDoesNotThrow() {
        XSSFWorkbook realXSSFWorkbook = new XSSFWorkbook();
        Sheet realSheet = realXSSFWorkbook.createSheet("TestSheet");

        PoijiOptions realOptions = PoijiOptions.PoijiOptionsBuilder.settings().build();
        SheetUnmarshaller unmarshaller = new SheetUnmarshaller(realSheet, realOptions);

        List<SimpleModel> results = new ArrayList<>();
        assertDoesNotThrow(() -> unmarshaller.unmarshal(SimpleModel.class, results::add));
    }

    @Test
    void testUnmarshalWithHSSFWorkbookProcessesRows() {
        HSSFWorkbook realHSSFWorkbook = new HSSFWorkbook();
        Sheet realSheet = realHSSFWorkbook.createSheet("TestSheet");

        org.apache.poi.ss.usermodel.Row headerRow = realSheet.createRow(0);
        headerRow.createCell(0).setCellValue("name");

        org.apache.poi.ss.usermodel.Row dataRow = realSheet.createRow(1);
        dataRow.createCell(0).setCellValue("TestValue");

        PoijiOptions realOptions = PoijiOptions.PoijiOptionsBuilder.settings().build();
        SheetUnmarshaller unmarshaller = new SheetUnmarshaller(realSheet, realOptions);

        List<SimpleModel> results = new ArrayList<>();
        unmarshaller.unmarshal(SimpleModel.class, results::add);

        assertFalse(results.isEmpty());
    }

    @Test
    void testUnmarshalWithXSSFWorkbookProcessesRows