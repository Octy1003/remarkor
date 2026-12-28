// Added for ReMarkor
package net.gsantner.markor.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class ReMarkorStatsChartTest {

    private static ReMarkorStatsData sample() {
        final ReMarkorStatsData data = new ReMarkorStatsData();
        data.add("d", "/a", ReMarkorStatsData.EDIT_MS, 90_000);
        data.add("d", "/a", ReMarkorStatsData.TYPED, 10);
        data.add("d", "/b", ReMarkorStatsData.VIEW_MS, 120_000);
        data.add("d", "/short", ReMarkorStatsData.EDIT_MS, 5_000);
        data.categories.put("Work", 0xFF0000FF);
        data.categoryOf.put("/a", "Work");
        return data;
    }

    @Test
    public void listsLongEnoughFilesLongestFirst() {
        assertEquals(Arrays.asList("/b", "/a"), ReMarkorStatsChart.files(sample(), "d", 60_000));
        assertEquals(3, ReMarkorStatsChart.files(sample(), "d", 0).size());
    }

    @Test
    public void buildsBars() {
        final Map<String, Long> bar = ReMarkorStatsChart.bar(sample(), "d", true, false, 60_000);
        assertEquals(Long.valueOf(90_000), bar.get("Work"));
        assertEquals(Long.valueOf(120_000), bar.get(ReMarkorStatsChart.NO_CATEGORY));
        assertEquals(1, ReMarkorStatsChart.bar(sample(), "d", false, true, 60_000).size());

        final List<Map<String, Long>> bars = new ArrayList<>();
        bars.add(ReMarkorStatsChart.bar(sample(), "d", false, false, 0));
        ReMarkorStatsChart.groupSmall(bars, 2);
        assertEquals(Long.valueOf(95_000), bars.get(0).get(ReMarkorStatsChart.OTHER));
        assertEquals(Long.valueOf(120_000), bars.get(0).get("/b"));
    }

    @Test
    public void picksColorsAndAxis() {
        final ReMarkorStatsData data = sample();
        assertEquals(0xFF0000FF, ReMarkorStatsChart.chosenColor(data, "/a"));
        data.colorOf.put("/a", 0xFF00FF00);
        assertEquals(0xFF00FF00, ReMarkorStatsChart.chosenColor(data, "/a"));
        assertEquals(0, ReMarkorStatsChart.chosenColor(data, "/b"));
        assertEquals(4 * 60_000, ReMarkorStatsChart.axisTop(1, true));
        assertEquals(200, ReMarkorStatsChart.axisTop(101, false));
        assertEquals(1000, ReMarkorStatsChart.axisTop(401, false));
        final java.util.Set<Integer> shades = new java.util.HashSet<>();
        for (int i = 0; i < 18; i++) {
            shades.add(ReMarkorStatsChart.autoColor(0xFF64F0E2, i, true));
        }
        assertEquals(18, shades.size());
    }

    @Test
    public void ownColorKeepsItsOwnPart() {
        final ReMarkorStatsData data = sample();
        data.colorOf.put("/a", 0xFF00FF00);
        final Map<String, Long> bar = ReMarkorStatsChart.bar(data, "d", true, false, 60_000);
        assertEquals(Long.valueOf(90_000), bar.get("/a"));
        assertEquals(Arrays.asList("/a", ReMarkorStatsChart.NO_CATEGORY), ReMarkorStatsChart.order(data, true, bar.keySet()));
        assertEquals(Arrays.asList("/b"), ReMarkorStatsChart.shadeOrder(data, Arrays.asList("d"), 60_000));
    }

    @Test
    public void countsDaysAndWeeks() {
        assertEquals("2026-12-28", ReMarkorStatsChart.monday("2027-01-03"));
        assertEquals("2027-01-01", ReMarkorStatsChart.shift("2026-12-31", 1));
        assertEquals(4, ReMarkorStatsChart.between("2026-03-28", "2026-03-31").size());
        assertEquals(0, ReMarkorStatsChart.between("2026-03-28", "2026-03-27").size());
    }

    @Test
    public void sumsAndAveragesUsedDaysOnly() {
        final ReMarkorStatsData data = new ReMarkorStatsData();
        data.add("2026-12-21", "/a", ReMarkorStatsData.EDIT_MS, 100_000);
        data.add("2026-12-23", "/a", ReMarkorStatsData.EDIT_MS, 200_000);
        data.add("2026-12-23", "/b", ReMarkorStatsData.EDIT_MS, 400_000);
        final List<String> week = ReMarkorStatsChart.between("2026-12-21", "2026-12-27");
        assertEquals(350_000, ReMarkorStatsChart.average(data, week, false, false, 60_000));
        assertEquals(700_000, ReMarkorStatsChart.average(data, week, true, false, 60_000));
        assertEquals(Long.valueOf(300_000), ReMarkorStatsChart.sum(data, week, false, false, 60_000).get("/a"));
        assertEquals("/b", ReMarkorStatsChart.numbers(data, week, 60_000).keySet().iterator().next());
    }

    @Test
    public void addsUpPerCategory() {
        final ReMarkorStatsData data = sample();
        final Map<String, long[]> sums = ReMarkorStatsChart.perCategory(data,
                ReMarkorStatsChart.numbers(data, Arrays.asList("d"), 0));
        assertEquals(125_000, sums.get(ReMarkorStatsChart.NO_CATEGORY)[ReMarkorStatsData.EDIT_MS]
                + sums.get(ReMarkorStatsChart.NO_CATEGORY)[ReMarkorStatsData.VIEW_MS]);
        assertEquals(10, sums.get("Work")[ReMarkorStatsData.TYPED]);
    }

    @Test
    public void categoriesFollowChanges() {
        final ReMarkorStatsData data = sample();
        data.renameCategory("Work", "Job");
        assertEquals("Job", data.categoryOf.get("/a"));
        data.move("/a", "/c");
        assertEquals("Job", data.categoryOf.get("/c"));
        data.deleteCategory("Job");
        assertTrue(data.categoryOf.isEmpty());
    }
}
