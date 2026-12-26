// Added for ReMarkor
package net.gsantner.markor.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.List;

public class ReMarkorMarkersTest {
    private static final String F = "[[[marker:{name}]]]";

    private static String between(final String text, final int first, final int second) {
        final List<ReMarkorMarkers.Point> found = ReMarkorMarkers.find(text, F);
        final int[] r = ReMarkorMarkers.between(text, found.get(first), found.get(second));
        return text.substring(r[0], r[1]);
    }

    @Test
    public void findsNamesWithSpecialCharacters() {
        final List<ReMarkorMarkers.Point> found = ReMarkorMarkers.find("a [[[marker:ch. 1 (ő)!]]] b [[[marker:2]]]", F);
        assertEquals(2, found.size());
        assertEquals("ch. 1 (ő)!", found.get(0).name);
    }

    @Test
    public void textBetweenLeavesTheMarkers() {
        assertEquals("one\ntwo\n", between("[[[marker:a]]]\none\ntwo\n  [[[marker:b]]]\nrest", 0, 1));
        assertEquals(" x ", between("[[[marker:a]]] x [[[marker:b]]]", 0, 1));
        assertEquals("", between("[[[marker:a]]]\n[[[marker:b]]]", 0, 1));
    }

    @Test
    public void startAndEndOfDocument() {
        final String text = "one\n[[[marker:a]]]\ntwo";
        final ReMarkorMarkers.Point a = ReMarkorMarkers.find(text, F).get(0);
        final int[] head = ReMarkorMarkers.between(text, new ReMarkorMarkers.Point(null, 0, 0), a);
        final int[] tail = ReMarkorMarkers.between(text, a, new ReMarkorMarkers.Point(null, text.length(), text.length()));
        assertEquals("one\n", text.substring(head[0], head[1]));
        assertEquals("two", text.substring(tail[0], tail[1]));
    }

    @Test
    public void pasteStandsOnItsOwnLines() {
        final String text = "[[[marker:a]]]\nold";
        final int at = ReMarkorMarkers.pastePosition(text, ReMarkorMarkers.find(text, F).get(0));
        assertEquals("new\n", ReMarkorMarkers.onOwnLines(text, at, "new"));
        assertEquals("\nnew", ReMarkorMarkers.onOwnLines("abc", 3, "new"));
        assertEquals("new", ReMarkorMarkers.onOwnLines("", 0, "new"));
    }

    @Test
    public void headersSkipCodeAndFrontMatter() {
        final String text = "---\n# yaml\n---\n# One ##\n```\n# code\n```\n## Two C#\n#tag\n";
        final List<ReMarkorMarkers.Point> found = ReMarkorMarkers.headers(text, new boolean[]{true, true, true});
        assertEquals(2, found.size());
        assertEquals("One", found.get(0).name);
        assertEquals("Two C#", found.get(1).name);
        assertEquals(1, ReMarkorMarkers.headers(text, new boolean[]{false, true, false}).size());
    }

    @Test
    public void firstHeaderGoesAlongSecondStays() {
        final String text = "# A\none\n# B\ntwo\n";
        final List<ReMarkorMarkers.Point> h = ReMarkorMarkers.headers(text, new boolean[]{true, false, false});
        final int[] r = ReMarkorMarkers.between(text, h.get(0), h.get(1));
        assertEquals("# A\none\n", text.substring(r[0], r[1]));
        assertEquals(4, ReMarkorMarkers.pastePosition(text, h.get(0)));
        assertEquals(4, ReMarkorMarkers.lineCount(text));
    }

    @Test
    public void formatsAndNames() {
        assertTrue(ReMarkorMarkers.isValidFormat("<<{name}>>"));
        assertFalse(ReMarkorMarkers.isValidFormat("{name}>>"));
        assertFalse(ReMarkorMarkers.isValidFormat("<<name>>"));
        assertFalse(ReMarkorMarkers.isValidFormat("<{name}{name}>"));
        assertTrue(ReMarkorMarkers.isValidName(F, "a b"));
        assertFalse(ReMarkorMarkers.isValidName(F, "a]"));
        assertFalse(ReMarkorMarkers.isValidName(F, " "));
    }

    @Test
    public void namesForUnnamedMarkers() {
        final String f = ReMarkorMarkers.DEFAULT_FORMAT;
        assertEquals("marker 1", ReMarkorMarkers.nextName("text", f));
        assertEquals("marker 3", ReMarkorMarkers.nextName("@@@marker 1@@@ a @@@marker 2@@@ @@@x@@@", f));
        assertEquals("marker 3", ReMarkorMarkers.nextName("@@@marker 2@@@", f));
        assertEquals("marker 2", ReMarkorMarkers.nextName("@@@marker 5@@@", f));
        assertTrue(ReMarkorMarkers.isValidName(f, "marker 1"));
        assertFalse(ReMarkorMarkers.isValidName(f, "a@"));
    }
}
