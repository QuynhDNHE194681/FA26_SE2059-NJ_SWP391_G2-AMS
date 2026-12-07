package com.example.ams.util;

import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.List;
import org.junit.Test;

public class ScopeItemUtilTest {

    @Test
    public void itemsRoundTripAndTrim() {
        String saved = ScopeItemUtil.join(new String[] { " MVC ", " OOP " }, "Objectives", 2000);
        assertEquals("MVC\nOOP", saved);
        assertEquals(List.of("MVC", "OOP"), ScopeItemUtil.split(saved));
    }

    @Test
    public void optionalEmptyListIsAllowed() {
        assertNull(ScopeItemUtil.join(null, "References", 4000));
        assertNull(ScopeItemUtil.join(new String[] { " " }, "References", 4000));
    }

    @Test(expected = IllegalArgumentException.class)
    public void emptyAddedRowIsRejected() {
        ScopeItemUtil.join(new String[] { "MVC", " " }, "Objectives", 2000);
    }

    @Test(expected = IllegalArgumentException.class)
    public void delimiterCountsTowardLengthLimit() {
        ScopeItemUtil.join(new String[] { "abc", "def" }, "Objectives", 6);
    }

    @Test(expected = IllegalArgumentException.class)
    public void excessiveRowsAreRejected() {
        String[] rows = new String[51];
        Arrays.fill(rows, "x");
        ScopeItemUtil.join(rows, "Objectives", 2000);
    }

    @Test(expected = IllegalArgumentException.class)
    public void embeddedNewlineIsRejected() {
        ScopeItemUtil.join(new String[] { "one\ntwo" }, "Objectives", 2000);
    }

    @Test
    public void legacyParagraphsAndWindowsLineEndingsLoad() {
        assertEquals(List.of("MVC", "OOP"), ScopeItemUtil.split("MVC\r\n\r\nOOP\r\n"));
        assertEquals(List.of(""), ScopeItemUtil.split(null));
    }
}
