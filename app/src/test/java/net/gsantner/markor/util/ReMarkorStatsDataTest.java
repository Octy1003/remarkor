// Added for ReMarkor
package net.gsantner.markor.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ReMarkorStatsDataTest {

    private static long get(final ReMarkorStatsData data, final String path, final int kind) {
        return data.days.get("d").get(path)[kind];
    }

    @Test
    public void countsOnlyWhatDiffers() {
        final ReMarkorStatsData data = new ReMarkorStatsData();
        data.change("d", "f", "hell", "hello", false);
        data.change("d", "f", "teh", "the", false);
        assertEquals(3, get(data, "f", ReMarkorStatsData.TYPED));
        assertEquals(2, get(data, "f", ReMarkorStatsData.REMOVED));
    }

    @Test
    public void separatesPastedAndBulk() {
        final String long40 = "0123456789012345678901234567890123456789";
        final ReMarkorStatsData data = new ReMarkorStatsData();
        data.change("d", "f", "", "abc", true);
        data.change("d", "f", "", long40, false);
        data.change("d", "f", long40, "x", false);
        assertEquals(43, get(data, "f", ReMarkorStatsData.PASTED));
        assertEquals(40, get(data, "f", ReMarkorStatsData.REMOVED_BULK));
        assertEquals(1, get(data, "f", ReMarkorStatsData.TYPED));
    }

    @Test
    public void listPrefixIsNotTyped() {
        final ReMarkorStatsData data = new ReMarkorStatsData();
        data.change("d", "f", "", "\n- [ ] ", false);
        assertEquals(1, get(data, "f", ReMarkorStatsData.TYPED));
    }

    @Test
    public void toolsCountOnlyTheDifference() {
        final ReMarkorStatsData data = new ReMarkorStatsData();
        data.toolChange("d", "f", "word", "**word**");
        data.toolChange("d", "f", "**word**", "word");
        data.toolChange("d", "f", "one\ntwo", "two\none");
        data.toolChange("d", "f", "a", "\ta");
        assertEquals(4, get(data, "f", ReMarkorStatsData.PASTED));
        assertEquals(4, get(data, "f", ReMarkorStatsData.REMOVED));
        assertEquals(0, get(data, "f", ReMarkorStatsData.TYPED));
    }

    @Test
    public void restoreDoesNotDouble() {
        final ReMarkorStatsData data = new ReMarkorStatsData();
        data.add("d", "f", ReMarkorStatsData.TYPED, 5);
        final ReMarkorStatsData copy = new ReMarkorStatsData();
        copy.add("d", "f", ReMarkorStatsData.TYPED, 3);
        copy.add("d", "g", ReMarkorStatsData.TYPED, 2);
        data.restore(copy, false);
        data.restore(copy, false);
        assertEquals(5, get(data, "f", ReMarkorStatsData.TYPED));
        assertEquals(2, get(data, "g", ReMarkorStatsData.TYPED));
        data.restore(copy, true);
        assertEquals(3, get(data, "f", ReMarkorStatsData.TYPED));
    }

    @Test
    public void historyFollowsRenames() {
        final ReMarkorStatsData data = new ReMarkorStatsData();
        data.add("d", "/n/a/x.md", ReMarkorStatsData.TYPED, 2);
        data.add("d", "/n/b/x.md", ReMarkorStatsData.TYPED, 3);
        data.add("d", "/n/ab.md", ReMarkorStatsData.TYPED, 1);
        assertTrue(data.move("/n/a", "/n/b"));
        assertFalse(data.move("/n/a", "/n/c"));
        assertEquals(5, get(data, "/n/b/x.md", ReMarkorStatsData.TYPED));
        assertEquals(1, get(data, "/n/ab.md", ReMarkorStatsData.TYPED));
    }

    @Test
    public void stopsWhenIdle() {
        assertEquals(1000, ReMarkorStatsData.activeTime(10_000, 9000, 9500, 60_000));
        assertEquals(1000, ReMarkorStatsData.activeTime(69_000, 68_000, 9000, 60_000));
        assertEquals(0, ReMarkorStatsData.activeTime(70_000, 69_000, 9000, 60_000));
        assertEquals(2000, ReMarkorStatsData.activeTime(50_000, 10_000, 49_000, 60_000));
    }

    @Test
    public void onlyRealDaysAreDays() {
        assertTrue(ReMarkorStatsData.isDay("2026-12-29"));
        assertTrue(ReMarkorStatsData.isDay("2028-02-29"));
        assertFalse(ReMarkorStatsData.isDay("2026-02-29"));
        assertFalse(ReMarkorStatsData.isDay("2026-13-01"));
        assertFalse(ReMarkorStatsData.isDay("2026-1-5"));
        assertFalse(ReMarkorStatsData.isDay(""));
    }
}
