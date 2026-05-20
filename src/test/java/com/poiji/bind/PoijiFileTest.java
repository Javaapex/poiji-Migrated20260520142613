package com.poiji.bind;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class PoijiFileTest {

    @TempDir
    Path tempDir;

    private File testFile;

    @BeforeEach
    void setUp() {
        testFile = tempDir.resolve("test.xlsx").toFile();
    }

    @Test
    void testFileReturnsExactSameInstance() {
        PoijiFile<File> poijiFile = new PoijiFile<>(testFile);
        File result = poijiFile.file();
        assertSame(testFile, result, "file() should return the exact same instance passed to constructor");
    }

    @Test
    void testFileReturnsCorrectFile() {
        PoijiFile<File> poijiFile = new PoijiFile<>(testFile);
        File result = poijiFile.file();
        assertEquals(testFile.getAbsolutePath(), result.getAbsolutePath(),
                "file() should return file with same absolute path");
    }

    @Test
    void testFileWithNullReturnsNull() {
        PoijiFile<File> poijiFile = new PoijiFile<>(null);
        File result = poijiFile.file();
        assertNull(result, "file() should return null when constructed with null");
    }

    @Test
    void testFileWithSubclassOfFile() {
        File subclassFile = new File(tempDir.toFile(), "subclass_test.xlsx") {
            @Override
            public String getName() {
                return "custom_name.xlsx";
            }
        };
        PoijiFile<File> poijiFile = new PoijiFile<>(subclassFile);
        File result = poijiFile.file();
        assertSame(subclassFile, result, "file() should return the exact subclass instance");
        assertEquals("custom_name.xlsx", result.getName(),
                "file() should preserve subclass behavior");
    }

    @Test
    void testFileReturnValueIsNotMutated() {
        PoijiFile<File> poijiFile = new PoijiFile<>(testFile);
        File firstCall = poijiFile.file();
        File secondCall = poijiFile.file();
        assertSame(firstCall, secondCall, "Multiple calls to file() should return the same instance");
    }

    @Test
    void testFileWithSpecificFileName() {
        File namedFile = new File(tempDir.toFile(), "specific_name.csv");
        PoijiFile<File> poijiFile = new PoijiFile<>(namedFile);
        File result = poijiFile.file();
        assertEquals("specific_name.csv", result.getName(),
                "file() should return file with correct name");
    }

    @Test
    void testFileWithAbsolutePath() {
        File absoluteFile = tempDir.resolve("absolute_path_test.xlsx").toFile();
        PoijiFile<File> poijiFile = new PoijiFile<>(absoluteFile);
        File result = poijiFile.file();
        assertTrue(result.isAbsolute(), "file() should return file with absolute path when constructed with absolute path");
        assertEquals(absoluteFile.getAbsolutePath(), result.getAbsolutePath());
    }

    @Test
    void testFileDoesNotModifyOriginalReference() {
        File originalFile = new File(tempDir.toFile(), "original.xlsx");
        PoijiFile<File> poijiFile = new PoijiFile<>(originalFile);
        File returned = poijiFile.file();
        assertEquals(originalFile.getPath(), returned.getPath(),
                "file() should not modify the original file reference");
    }

    @Test
    void testFileWithDifferentExtensions() {
        File xlsFile = new File(tempDir.toFile(), "test.xls");
        PoijiFile<File> poijiFile = new PoijiFile<>(xlsFile);
        File result = poijiFile.file();
        assertEquals("test.xls", result.getName(),
                "file() should return file with correct .xls extension");
    }

    @Test
    void testFileWithNestedDirectory() {
        File nestedFile = tempDir.resolve("subdir/nested.xlsx").toFile();
        PoijiFile<File> poijiFile = new PoijiFile<>(nestedFile);
        File result = poijiFile.file();
        assertSame(nestedFile, result, "file() should return the nested file instance unchanged");
        assertTrue(result.getPath().contains("subdir"),
                "file() should preserve nested directory structure in path");
    }
}