package com.poiji.exception;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class PoijiMultiRowExceptionTest {

    @Test
    void testConstructorAndGetMessage() {
        List<PoijiMultiRowException.PoijiRowSpecificException> errors = new ArrayList<>();
        PoijiMultiRowException exception = new PoijiMultiRowException("Test error message", errors);

        assertEquals("Test error message", exception.getMessage());
    }

    @Test
    void testGetErrorsReturnsProvidedList() {
        PoijiMultiRowException.PoijiRowSpecificException rowException =
                new PoijiMultiRowException.PoijiRowSpecificException("ColumnA", "fieldA", 1);
        List<PoijiMultiRowException.PoijiRowSpecificException> errors = Arrays.asList(rowException);

        PoijiMultiRowException exception = new PoijiMultiRowException("Some message", errors);

        List<PoijiMultiRowException.PoijiRowSpecificException> result = exception.getErrors();
        assertNotNull(result);
        assertEquals(1, result.size());
        assertSame(rowException, result.get(0));
    }

    @Test
    void testGetErrorsWithEmptyList() {
        List<PoijiMultiRowException.PoijiRowSpecificException> errors = Collections.emptyList();
        PoijiMultiRowException exception = new PoijiMultiRowException("Empty errors", errors);

        List<PoijiMultiRowException.PoijiRowSpecificException> result = exception.getErrors();
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetErrorsWithMultipleEntries() {
        PoijiMultiRowException.PoijiRowSpecificException ex1 =
                new PoijiMultiRowException.PoijiRowSpecificException("Col1", "field1", 2);
        PoijiMultiRowException.PoijiRowSpecificException ex2 =
                new PoijiMultiRowException.PoijiRowSpecificException("Col2", "field2", 5);
        PoijiMultiRowException.PoijiRowSpecificException ex3 =
                new PoijiMultiRowException.PoijiRowSpecificException("Col3", "field3", 10);

        List<PoijiMultiRowException.PoijiRowSpecificException> errors = Arrays.asList(ex1, ex2, ex3);
        PoijiMultiRowException exception = new PoijiMultiRowException("Multiple errors", errors);

        List<PoijiMultiRowException.PoijiRowSpecificException> result = exception.getErrors();
        assertEquals(3, result.size());
        assertSame(ex1, result.get(0));
        assertSame(ex2, result.get(1));
        assertSame(ex3, result.get(2));
    }

    @Test
    void testIsInstanceOfPoijiException() {
        PoijiMultiRowException exception = new PoijiMultiRowException("msg", Collections.emptyList());
        assertTrue(exception instanceof PoijiException);
    }

    @Test
    void testIsInstanceOfRuntimeException() {
        PoijiMultiRowException exception = new PoijiMultiRowException("msg", Collections.emptyList());
        assertTrue(exception instanceof RuntimeException);
    }

    @Test
    void testGetErrorsWithNullList() {
        PoijiMultiRowException exception = new PoijiMultiRowException("Null errors", null);
        assertNull(exception.getErrors());
    }

    @Test
    void testPoijiRowSpecificExceptionGetColumnName() {
        PoijiMultiRowException.PoijiRowSpecificException rowException =
                new PoijiMultiRowException.PoijiRowSpecificException("MyColumn", "myField", 7);

        assertEquals("MyColumn", rowException.getColumnName());
    }

    @Test
    void testPoijiRowSpecificExceptionGetFieldName() {
        PoijiMultiRowException.PoijiRowSpecificException rowException =
                new PoijiMultiRowException.PoijiRowSpecificException("MyColumn", "myField", 7);

        assertEquals("myField", rowException.getFieldName());
    }

    @Test
    void testPoijiRowSpecificExceptionGetRowNum() {
        PoijiMultiRowException.PoijiRowSpecificException rowException =
                new PoijiMultiRowException.PoijiRowSpecificException("MyColumn", "myField", 7);

        assertEquals(Integer.valueOf(7), rowException.getRowNum());
    }

    @Test
    void testPoijiRowSpecificExceptionMessage() {
        PoijiMultiRowException.PoijiRowSpecificException rowException =
                new PoijiMultiRowException.PoijiRowSpecificException("ColumnX", "fieldY", 3);

        String message = rowException.getMessage();
        assertNotNull(message);
        assertTrue(message.contains("ColumnX"));
        assertTrue(message.contains("fieldY"));
        assertTrue(message.contains("3"));
        assertTrue(message.contains("null"));
        assertTrue(message.contains("mandatory"));
    }

    @Test
    void testPoijiRowSpecificExceptionMessageFormat() {
        PoijiMultiRowException.PoijiRowSpecificException rowException =
                new PoijiMultiRowException.PoijiRowSpecificException("SomeColumn", "someField", 42);

        String expectedMessage = "