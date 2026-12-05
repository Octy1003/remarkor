// Added for ReMarkor
package net.gsantner.markor.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ReMarkorSearchFilterTest {
    @Test
    public void emptyFilterTakesEverything() {
        assertTrue(new ReMarkorSearchFilter(" , ").isEmpty());
        assertTrue(new ReMarkorSearchFilter(null).matches("a.json"));
    }

    @Test
    public void anyEntryMatches() {
        final ReMarkorSearchFilter filter = new ReMarkorSearchFilter("2026, .md, .txt");
        assertTrue(filter.matches("notes_2026.json"));
        assertTrue(filter.matches("README.MD"));
        assertTrue(filter.matches("a.txt"));
        assertFalse(filter.matches("a.mdx"));
        assertFalse(filter.matches("amd"));
    }

    @Test
    public void regexAndInvalidRegex() {
        assertTrue(new ReMarkorSearchFilter("^todo").matches("Todo.txt"));
        assertFalse(new ReMarkorSearchFilter("^todo").matches("my todo.txt"));
        assertTrue(new ReMarkorSearchFilter("a(").matches("a(1).md"));
    }

    @Test
    public void sizeLimit() {
        assertEquals(1024 * 1024, ReMarkorSearchFilter.bytes("1"));
        assertEquals(512 * 1024, ReMarkorSearchFilter.bytes("0,5"));
        assertEquals(0, ReMarkorSearchFilter.bytes(""));
        assertEquals(0, ReMarkorSearchFilter.bytes("0"));
    }
}
