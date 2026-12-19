package com.example.catalog;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class SearchParamsTest {

    @Test
    void trimsAndLowercasesQuery() {
        assertEquals("alpha", SearchParams.parse("  ALPHA ", null, null, null).prefix());
    }

    @Test
    void appliesDefaults() {
        SearchParams p = SearchParams.parse(null, "", null, null);
        assertEquals("", p.prefix());
        assertNull(p.category());
        assertEquals(0, p.page());
        assertEquals(20, p.size());
    }

    @Test
    void categoryIsCaseSensitive() {
        assertEquals(Category.TOOLS, SearchParams.parse("", " TOOLS ", null, null).category());
        assertThrows(InvalidSearchException.class, () -> SearchParams.parse("", "tools", null, null));
        assertThrows(InvalidSearchException.class, () -> SearchParams.parse("", "TO", null, null));
    }

    @Test
    void rejectsOutOfRangePageAndSize() {
        assertThrows(InvalidSearchException.class, () -> SearchParams.parse("", null, "-1", null));
        assertThrows(InvalidSearchException.class, () -> SearchParams.parse("", null, "1001", null));
        assertThrows(InvalidSearchException.class, () -> SearchParams.parse("", null, null, "0"));
        assertThrows(InvalidSearchException.class, () -> SearchParams.parse("", null, null, "101"));
        assertThrows(InvalidSearchException.class, () -> SearchParams.parse("", null, null, "abc"));
    }

    @Test
    void acceptsBoundaryValues() {
        SearchParams p = SearchParams.parse("", null, "1000", "100");
        assertEquals(1000, p.page());
        assertEquals(100, p.size());
    }

    @Test
    void enforcesQueryLengthAfterTrim() {
        assertEquals(80, SearchParams.parse("  " + "a".repeat(80) + "  ", null, null, null).prefix().length());
        assertThrows(InvalidSearchException.class, () -> SearchParams.parse("a".repeat(81), null, null, null));
    }
}
