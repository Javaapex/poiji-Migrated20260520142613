package com.poiji.config;


import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import com.poiji.option.PoijiOptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class DefaultFormattingTest {

    private DefaultFormatting defaultFormatting;

    @BeforeEach
    void setUp() {
        defaultFormatting = new DefaultFormatting();
    }

    @Test
    void testTransform_noCaseInsensitive_noIgnoreWhitespaces_returnsOriginalValue() {
        PoijiOptions options = mock(PoijiOptions.class);
        when(options.getCaseInsensitive()).thenReturn(false);
        when(options.getIgnoreWhitespaces()).thenReturn(false);

        String result = defaultFormatting.transform(options, "Hello World");

        assertEquals("Hello World", result);
    }

    @Test
    void testTransform_caseInsensitiveTrue_convertsToLowerCase() {
        PoijiOptions options = mock(PoijiOptions.class);
        when(options.getCaseInsensitive()).thenReturn(true);
        when(options.getIgnoreWhitespaces()).thenReturn(false);

        String result = defaultFormatting.transform(options, "Hello World");

        assertEquals("hello world", result);
    }

    @Test
    void testTransform_ignoreWhitespacesTrue_trimsValue() {
        PoijiOptions options = mock(PoijiOptions.class);
        when(options.getCaseInsensitive()).thenReturn(false);
        when(options.getIgnoreWhitespaces()).thenReturn(true);

        String result = defaultFormatting.transform(options, "  Hello World  ");

        assertEquals("Hello World", result);
    }

    @Test
    void testTransform_caseInsensitiveAndIgnoreWhitespaces_convertsToLowerCaseAndTrims() {
        PoijiOptions options = mock(PoijiOptions.class);
        when(options.getCaseInsensitive()).thenReturn(true);
        when(options.getIgnoreWhitespaces()).thenReturn(true);

        String result = defaultFormatting.transform(options, "  Hello World  ");

        assertEquals("hello world", result);
    }

    @Test
    void testTransform_caseInsensitiveTrue_emptyString_returnsEmptyString() {
        PoijiOptions options = mock(PoijiOptions.class);
        when(options.getCaseInsensitive()).thenReturn(true);
        when(options.getIgnoreWhitespaces()).thenReturn(false);

        String result = defaultFormatting.transform(options, "");

        assertEquals("", result);
    }

    @Test
    void testTransform_ignoreWhitespacesTrue_onlyWhitespace_returnsEmptyString() {
        PoijiOptions options = mock(PoijiOptions.class);
        when(options.getCaseInsensitive()).thenReturn(false);
        when(options.getIgnoreWhitespaces()).thenReturn(true);

        String result = defaultFormatting.transform(options, "     ");

        assertEquals("", result);
    }

    @Test
    void testTransform_bothOptionsTrue_onlyWhitespace_returnsEmptyString() {
        PoijiOptions options = mock(PoijiOptions.class);
        when(options.getCaseInsensitive()).thenReturn(true);
        when(options.getIgnoreWhitespaces()).thenReturn(true);

        String result = defaultFormatting.transform(options, "     ");

        assertEquals("", result);
    }

    @Test
    void testTransform_caseInsensitiveTrue_mixedCaseWithNumbers_convertsLettersToLowerCase() {
        PoijiOptions options = mock(PoijiOptions.class);
        when(options.getCaseInsensitive()).thenReturn(true);
        when(options.getIgnoreWhitespaces()).thenReturn(false);

        String result = defaultFormatting.transform(options, "ABC123DEF");

        assertEquals("abc123def", result);
    }

    @Test
    void testTransform_ignoreWhitespacesTrue_noLeadingOrTrailingWhitespace_returnsSameValue() {
        PoijiOptions options = mock(PoijiOptions.class);
        when(options.getCaseInsensitive()).thenReturn(false);
        when(options.getIgnoreWhitespaces()).thenReturn(true);

        String result = defaultFormatting.transform(options, "NoWhitespace");

        assertEquals("NoWhitespace", result);
    }

    @Test
    void testTransform_bothOptionsFalse_preservesCaseAndWhitespace() {
        PoijiOptions options = mock(PoijiOptions.class);
        when(options.getCaseInsensitive()).thenReturn(false);
        when(options.getIgnoreWhitespaces()).thenReturn(false);

        String result = defaultFormatting.transform(options, "  UPPER lower  ");

        assertEquals("  UPPER lower  ", result);
    }

    @Test
    void testTransform_caseInsensitiveAndIgnoreWhitespaces_specialCharacters() {
        PoijiOptions options = mock(PoijiOptions.class);
        when(options.getCaseInsensitive()).thenReturn(true);
        when(options.getIgnoreWhitespaces()).thenReturn(true);

        String result = defaultFormatting.transform(options, "