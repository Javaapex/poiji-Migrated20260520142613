# Test Plan: Poiji Java Migration Project

---

## 1. Unit Test Inventory

### 1.1 Annotation Classes

| Class | Method/Element | Assertions |
|---|---|---|
| `DisableCellFormatXLS` | `value()` default | Assert default returns `true` |
| `DisableCellFormatXLS` | Retention policy | Assert `@Retention(RUNTIME)` is present via reflection |
| `DisableCellFormatXLS` | Target | Assert `@Target(FIELD)` is present |
| `ExcelCell` | `value()` | Assert column index is stored and returned correctly |
| `ExcelCell` | `mandatoryHeader()` default | Assert default returns `false` |
| `ExcelCell` | `mandatoryCell()` default | Assert default returns `false` |
| `ExcelCell` | Retention policy | Assert `@Retention(RUNTIME)` is present |
| `ExcelCell` | Target | Assert `@Target(FIELD)` is present |

```java
// Example Unit Test Skeleton
@Test
void disableCellFormatXLS_defaultValue_shouldBeTrue() throws Exception {
    DisableCellFormatXLS annotation = SampleModel.class
        .getDeclaredField("sampleField")
        .getAnnotation(DisableCellFormatXLS.class);
    assertTrue(annotation.value());
}

@Test
void excelCell_defaults_shouldBeCorrect() throws Exception {
    ExcelCell annotation = SampleModel.class
        .getDeclaredField("mappedField")
        .getAnnotation(ExcelCell.class);
    assertEquals(0, annotation.value());
    assertFalse(annotation.mandatoryHeader());
    assertFalse(annotation.mandatoryCell());
}
```

### 1.2 Core Binding Classes (`com.poiji.bind`)

| Class/Function | What to Assert |
|---|---|
| `Poiji.fromExcel(File, Class)` | Returns non-null list; list size matches row count |
| `Poiji.fromExcel(InputStream, PoijiExcelType, Class)` | Correct deserialization from stream |
| `Poiji.fromExcel(File, Class, PoijiOptions)` | Options are respected (e.g., skip rows) |
| Cell-to-field mapping | String, Integer, Double, Boolean, Date fields map correctly |
| Mandatory header missing | Throws expected exception |
| Mandatory cell missing | Throws expected exception |

### 1.3 Configuration Classes (`com.poiji.config`)

| Class/Function | What to Assert |
|---|---|
| `PoijiOptions.Builder` | All builder fields set and retrieved correctly |
| Default options | Assert default skip rows = 0, default date pattern is set |
| Custom date format | Assert custom pattern is applied during parsing |

### 1.4 Exception Classes (`com.poiji.exception`)

| Class | What to Assert |
|---|---|
| `PoijiException` | Message and cause are propagated correctly |
| `InvalidExcelFileExtension` | Thrown when unsupported file type is provided |
| `IllegalCastException` | Thrown on type mismatch during cell mapping |

### 1.5 Option Classes (`com.poiji.option`)

| Class/Function | What to Assert |
|---|---|
| `PoijiOptions.sheetIndex()` | Returns correct sheet index |
| `PoijiOptions.sheetName()` | Returns correct sheet name |
| `PoijiOptions.headerCount()` | Returns correct header row count |
| `PoijiOptions.password()` | Returns correct password value |

### 1.6 Parser Classes (`com.poiji.parser`)

| Class/Function | What to Assert |
|---|---|
| XLS parser | Parses `.xls` file and returns correct model list |
| XLSX parser | Parses `.xlsx` file and returns correct model list |
| Empty sheet | Returns empty list, no exception |
| Null cell handling | Null cells mapped to null or default value without crash |

### 1.7 Utility Classes (`com.poiji.util`)

| Class/Function | What to Assert |
|---|---|
| `AnnotationUtil.getAnnotation()` | Returns correct annotation for annotated field |
| `AnnotationUtil.getAnnotation()` | Returns null/empty for unannotated field |
| `CastUtil.castValue()` | Correct casting for all supported types |
| `CastUtil.castValue()` | Throws `IllegalCastException` for unsupported types |

---

## 2. Automated Test Plan

### 2.1 Integration Tests

#### File Parsing Integration

```
Test Suite: ExcelParsingIntegrationTest
```

| Test ID | Description | Input | Expected Output |
|---|---|---|---|
| IT-001 | Parse valid `.xls` file | `sample.xls` with 5 rows | List of 5 model objects |
| IT-002 | Parse valid `.xlsx` file | `sample.xlsx` with 5 rows | List of 5 model objects |
| IT-003 | Parse multi-sheet workbook | `.xlsx` with 3 sheets | Data from sheet index 0 by default |
| IT-004 | Parse by sheet name | `PoijiOptions` with `sheetName("Sheet2")` | Data from Sheet2 |
| IT-005 | Parse password-protected file | Encrypted `.xlsx` | Correct data after decryption |
| IT-006 | Parse file with merged cells | `.xlsx` with merged cells | No exception; merged value mapped |
| IT-007 | Parse large file (1000+ rows) | Large `.xlsx` | All rows parsed; no OOM error |
| IT-008 | Parse from `InputStream` | Valid stream of `.xlsx` | Same result as file-based parse |

#### Annotation Behavior Integration

| Test ID | Description | Expected Output |
|---|---|---|
| IT-009 | `@ExcelCell` maps correct column index | Field value matches cell at specified index |
| IT-010 | `@DisableCellFormatXLS`