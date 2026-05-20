package com.poiji.bind;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.*;

public class PoijiInputStreamTest {

    private ByteArrayInputStream byteArrayInputStream;
    private PoijiInputStream<ByteArrayInputStream> poijiInputStream;

    @BeforeEach
    void setUp() {
        byteArrayInputStream = new ByteArrayInputStream(new byte[]{1, 2, 3});
        poijiInputStream = new PoijiInputStream<>(byteArrayInputStream);
    }

    @Test
    void testStreamReturnsNonNullValue() {
        ByteArrayInputStream result = poijiInputStream.stream();
        assertNotNull(result);
    }

    @Test
    void testStreamReturnsSameInstance() {
        ByteArrayInputStream result = poijiInputStream.stream();
        assertSame(byteArrayInputStream, result);
    }

    @Test
    void testStreamReturnsSameInstanceOnMultipleCalls() {
        ByteArrayInputStream firstCall = poijiInputStream.stream();
        ByteArrayInputStream secondCall = poijiInputStream.stream();
        assertSame(firstCall, secondCall);
    }

    @Test
    void testStreamWithEmptyByteArrayInputStream() {
        ByteArrayInputStream emptyStream = new ByteArrayInputStream(new byte[0]);
        PoijiInputStream<ByteArrayInputStream> emptyPoijiStream = new PoijiInputStream<>(emptyStream);
        ByteArrayInputStream result = emptyPoijiStream.stream();
        assertNotNull(result);
        assertSame(emptyStream, result);
        assertEquals(0, result.available());
    }

    @Test
    void testStreamWithByteArrayInputStreamContainingData() {
        byte[] data = new byte[]{10, 20, 30, 40, 50};
        ByteArrayInputStream dataStream = new ByteArrayInputStream(data);
        PoijiInputStream<ByteArrayInputStream> dataPoijiStream = new PoijiInputStream<>(dataStream);
        ByteArrayInputStream result = dataPoijiStream.stream();
        assertNotNull(result);
        assertSame(dataStream, result);
        assertEquals(5, result.available());
    }

    @Test
    void testStreamReturnsCorrectTypeForByteArrayInputStream() {
        ByteArrayInputStream result = poijiInputStream.stream();
        assertInstanceOf(ByteArrayInputStream.class, result);
    }

    @Test
    void testStreamReturnsCorrectTypeForInputStream() {
        InputStream inputStream = new ByteArrayInputStream(new byte[]{7, 8, 9});
        PoijiInputStream<InputStream> genericPoijiStream = new PoijiInputStream<>(inputStream);
        InputStream result = genericPoijiStream.stream();
        assertNotNull(result);
        assertSame(inputStream, result);
    }

    @Test
    void testStreamDataIntegrityAfterRetrieval() throws Exception {
        byte[] expectedData = new byte[]{1, 2, 3};
        ByteArrayInputStream dataStream = new ByteArrayInputStream(expectedData);
        PoijiInputStream<ByteArrayInputStream> dataPoijiStream = new PoijiInputStream<>(dataStream);

        ByteArrayInputStream result = dataPoijiStream.stream();
        byte[] actualData = result.readAllBytes();

        assertArrayEquals(expectedData, actualData);
    }

    @Test
    void testStreamWithLargeByteArray() {
        byte[] largeData = new byte[10000];
        for (int i = 0; i < largeData.length; i++) {
            largeData[i] = (byte) (i % 256);
        }
        ByteArrayInputStream largeStream = new ByteArrayInputStream(largeData);
        PoijiInputStream<ByteArrayInputStream> largePoijiStream = new PoijiInputStream<>(largeStream);

        ByteArrayInputStream result = largePoijiStream.stream();
        assertNotNull(result);
        assertSame(largeStream, result);
        assertEquals(10000, result.available());
    }

    @Test
    void testStreamDoesNotModifyUnderlyingStream() {
        byte[] data = new byte[]{100, 101, 102};
        ByteArrayInputStream dataStream = new ByteArrayInputStream(data);
        PoijiInputStream<ByteArrayInputStream> dataPoijiStream = new PoijiInputStream<>(dataStream);

        int availableBefore = dataStream.available();
        dataPoijiStream.stream();
        int availableAfter = dataStream.available();

        assertEquals(availableBefore, availableAfter);
    }
}