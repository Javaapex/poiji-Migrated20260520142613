package com.poiji.exception;

import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class HeaderMissingExceptionTest {

    @Test
    void testConstructorAndMessageStoredCorrectly() {
        Set<Integer> cellHeaders = Set.of(1, 2, 3);
        Set<String> cellNameHeaders = Set.of("Name", "Age");
        String message = "Headers are missing";

        HeaderMissingException exception = new HeaderMissingException(message, cellHeaders, cellNameHeaders);

        assertEquals(message, exception.getMessage());
    }

    @Test
    void testGetMissingExcelCellHeadersReturnsCorrectSet() {
        Set<Integer> cellHeaders = Set.of(10, 20, 30);
        Set<String> cellNameHeaders = Set.of("Title");
        String message = "Missing cell headers";

        HeaderMissingException exception = new HeaderMissingException(message, cellHeaders, cellNameHeaders);

        Set<Integer> result = exception.getMissingExcelCellHeaders();
        assertEquals(3, result.size());
        assertTrue(result.contains(10));
        assertTrue(result.contains(20));
        assertTrue(result.contains(30));
    }

    @Test
    void testGetMissingExcelCellNameHeadersReturnsCorrectSet() {
        Set<Integer> cellHeaders = Set.of(1);
        Set<String> cellNameHeaders = Set.of("FirstName", "LastName", "Email");
        String message = "Missing name headers";

        HeaderMissingException exception = new HeaderMissingException(message, cellHeaders, cellNameHeaders);

        Set<String> result = exception.getMissingExcelCellNameHeaders();
        assertEquals(3, result.size());
        assertTrue(result.contains("FirstName"));
        assertTrue(result.contains("LastName"));
        assertTrue(result.contains("Email"));
    }

    @Test
    void testReturnedSetsAreImmutable() {
        Set<Integer> cellHeaders = new HashSet<>(Set.of(1, 2));
        Set<String> cellNameHeaders = new HashSet<>(Set.of("Header1"));
        String message = "Immutability test";

        HeaderMissingException exception = new HeaderMissingException(message, cellHeaders, cellNameHeaders);

        Set<Integer> returnedCellHeaders = exception.getMissingExcelCellHeaders();
        Set<String> returnedCellNameHeaders = exception.getMissingExcelCellNameHeaders();

        assertThrows(UnsupportedOperationException.class, () -> returnedCellHeaders.add(99));
        assertThrows(UnsupportedOperationException.class, () -> returnedCellNameHeaders.add("NewHeader"));
    }

    @Test
    void testOriginalSetMutationDoesNotAffectStoredSet() {
        Set<Integer> cellHeaders = new HashSet<>();
        cellHeaders.add(1);
        cellHeaders.add(2);
        Set<String> cellNameHeaders = new HashSet<>();
        cellNameHeaders.add("ColA");

        HeaderMissingException exception = new HeaderMissingException("Mutation test", cellHeaders, cellNameHeaders);

        cellHeaders.add(999);
        cellNameHeaders.add("ColZ");

        assertEquals(2, exception.getMissingExcelCellHeaders().size());
        assertFalse(exception.getMissingExcelCellHeaders().contains(999));
        assertEquals(1, exception.getMissingExcelCellNameHeaders().size());
        assertFalse(exception.getMissingExcelCellNameHeaders().contains("ColZ"));
    }

    @Test
    void testEmptySetsAreHandledCorrectly() {
        Set<Integer> cellHeaders = Collections.emptySet();
        Set<String> cellNameHeaders = Collections.emptySet();
        String message = "No missing headers";

        HeaderMissingException exception = new HeaderMissingException(message, cellHeaders, cellNameHeaders);

        assertEquals(message, exception.getMessage());
        assertTrue(exception.getMissingExcelCellHeaders().isEmpty());
        assertTrue(exception.getMissingExcelCellNameHeaders().isEmpty());
    }

    @Test
    void testIsInstanceOfPoijiException() {
        Set<Integer> cellHeaders = Set.of(1);
        Set<String> cellNameHeaders = Set.of("Col");

        HeaderMissingException exception = new HeaderMissingException("Test", cellHeaders, cellNameHeaders);

        assertInstanceOf(PoijiException.class, exception);
        assertInstanceOf(RuntimeException.class, exception);
    }

    @Test
    void testExceptionCanBeThrown() {
        Set<Integer> cellHeaders = Set.of(5);
        Set<String> cellNameHeaders = Set.of("MissingCol");
        String message = "Header missing in sheet";

        HeaderMissingException thrown = assertThrows(HeaderMissingException.class, () -> {
            throw new HeaderMissingException(message, cellHeaders, cellNameHeaders);
        });

        assertEquals(message, thrown.getMessage());
        assertEquals(Set.of(5), thrown.getMissingExcelCellHeaders());
        assertEquals(Set.of("MissingCol"), thrown.getMissingExcelCellNameHeaders());
    }

    @Test
    void testSingleElementSets() {
        Set<Integer> cellHeaders = Set.of(42);
        Set<String> cellNameHeaders = Set.of("OnlyHeader");
        String message = "Single element sets";

        HeaderMissingException exception = new HeaderMissingException(message, cellHeaders, cellNameHeaders);

        assertEquals(1, exception.getMissingExcelCellHeaders().size());
        assertEquals(1, exception.getMissingExcelCellNameHeaders().size());
        assertTrue(exception.getMissingExcelCellHeaders().contains(42));
        assertTrue(exception.getMissingExcelCellNameHeaders().contains("OnlyHeader"));