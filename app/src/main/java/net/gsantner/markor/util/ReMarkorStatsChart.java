// Added for ReMarkor
package net.gsantner.markor.util;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** What the diagram and the list under it show. Plain Java, so it can be tested. */
public final class ReMarkorStatsChart {
    /** Key for files without a category */
    public static final String NO_CATEGORY = "";
    /** Key for the small files summed up. Not possible as a path or a typed name */
    public static final String OTHER = "\u0000";
    public static final int MAX_FILES = 6;

    private ReMarkorStatsChart() {
    }

    private static long time(final long[] numbers) {
        return numbers[ReMarkorStatsData.EDIT_MS] + numbers[ReMarkorStatsData.VIEW_MS];
    }

    /** The files of a day which were open long enough, longest first */
    public static List<String> files(final ReMarkorStatsData data, final String day, final long minimumMs) {
        final Map<String, long[]> numbers = data.days.get(day);
        final List<String> files = new ArrayList<>();
        if (numbers != null) {
            for (final Map.Entry<String, long[]> file : numbers.entrySet()) {
                if (time(file.getValue()) >= minimumMs) {
                    files.add(file.getKey());
                }
            }
            Collections.sort(files, (a, b) -> Long.compare(time(numbers.get(b)), time(numbers.get(a))));
        }
        return files;
    }

    /**
     * One bar: file path or category -> milliseconds or typed characters. By category, a file
     * with a color of its own keeps its own part
     */
    public static Map<String, Long> bar(final ReMarkorStatsData data, final String day, final boolean byCategory,
                                        final boolean typed, final long minimumMs) {
        final Map<String, Long> bar = new LinkedHashMap<>();
        for (final String path : files(data, day, minimumMs)) {
            final long[] numbers = data.days.get(day).get(path);
            final long value = typed ? numbers[ReMarkorStatsData.TYPED] : time(numbers);
            if (value <= 0) {
                continue;
            }
            String key = path;
            if (byCategory && !data.colorOf.containsKey(path)) {
                key = data.categoryOf.containsKey(path) ? data.categoryOf.get(path) : NO_CATEGORY;
            }
            bar.put(key, value + (bar.containsKey(key) ? bar.get(key) : 0));
        }
        return bar;
    }

    /**
     * The order of the parts, the same in every bar. By category: each category followed by its
     * files with an own color, those without a category last
     */
    public static List<String> order(final ReMarkorStatsData data, final boolean byCategory, final Set<String> keys) {
        final List<String> ordered = new ArrayList<>();
        final List<String> files = allFiles(data);
        if (byCategory) {
            final List<String> categories = new ArrayList<>(data.categories.keySet());
            categories.add(NO_CATEGORY);
            for (final String category : categories) {
                ordered.add(category);
                for (final String path : files) {
                    final String of = data.categoryOf.containsKey(path) ? data.categoryOf.get(path) : NO_CATEGORY;
                    if (data.colorOf.containsKey(path) && of.equals(category)) {
                        ordered.add(path);
                    }
                }
            }
        } else {
            ordered.addAll(files);
            ordered.add(OTHER);
        }
        ordered.retainAll(keys);
        return ordered;
    }

    /** If there are many files, all but the biggest of the shown bars become "Other" */
    public static void groupSmall(final List<Map<String, Long>> bars, final int most) {
        final Map<String, Long> totals = new LinkedHashMap<>();
        for (final Map<String, Long> bar : bars) {
            for (final Map.Entry<String, Long> part : bar.entrySet()) {
                totals.put(part.getKey(), part.getValue() + (totals.containsKey(part.getKey()) ? totals.get(part.getKey()) : 0));
            }
        }
        if (totals.size() <= most) {
            return;
        }
        final List<String> keys = new ArrayList<>(totals.keySet());
        Collections.sort(keys, (a, b) -> Long.compare(totals.get(b), totals.get(a)));
        final Set<String> kept = new LinkedHashSet<>(keys.subList(0, most - 1));
        for (final Map<String, Long> bar : bars) {
            long other = 0;
            for (final String key : new ArrayList<>(bar.keySet())) {
                if (!kept.contains(key)) {
                    other += bar.remove(key);
                }
            }
            if (other > 0) {
                bar.put(OTHER, other);
            }
        }
    }

    // Days are "yyyy-MM-dd", which also sorts by date

    private static Calendar calendar(final String day) {
        final Calendar calendar = new GregorianCalendar(Locale.ROOT);
        calendar.clear();
        // Noon, so that changing the clocks cannot move it to another day
        calendar.set(Integer.parseInt(day.substring(0, 4)), Integer.parseInt(day.substring(5, 7)) - 1,
                Integer.parseInt(day.substring(8, 10)), 12, 0);
        return calendar;
    }

    public static Date date(final String day) {
        return calendar(day).getTime();
    }

    public static String day(final Calendar calendar) {
        return String.format(Locale.ROOT, "%04d-%02d-%02d", calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH) + 1, calendar.get(Calendar.DAY_OF_MONTH));
    }

    public static String shift(final String day, final int days) {
        final Calendar calendar = calendar(day);
        calendar.add(Calendar.DAY_OF_MONTH, days);
        return day(calendar);
    }

    public static String monday(final String day) {
        return shift(day, -((calendar(day).get(Calendar.DAY_OF_WEEK) + 5) % 7));
    }

    /** Both ends included */
    public static List<String> between(final String from, final String to) {
        final List<String> days = new ArrayList<>();
        for (String day = from; day.compareTo(to) <= 0; day = shift(day, 1)) {
            days.add(day);
        }
        return days;
    }

    /** One bar for several days */
    public static Map<String, Long> sum(final ReMarkorStatsData data, final List<String> days, final boolean byCategory,
                                        final boolean typed, final long minimumMs) {
        final Map<String, Long> sum = new LinkedHashMap<>();
        for (final String day : days) {
            for (final Map.Entry<String, Long> part : bar(data, day, byCategory, typed, minimumMs).entrySet()) {
                sum.put(part.getKey(), part.getValue() + (sum.containsKey(part.getKey()) ? sum.get(part.getKey()) : 0));
            }
        }
        return sum;
    }

    /** All numbers of each file over several days, longest first. The minimum counts for each day */
    public static Map<String, long[]> numbers(final ReMarkorStatsData data, final List<String> days, final long minimumMs) {
        final Map<String, long[]> sum = new LinkedHashMap<>();
        for (final String day : days) {
            for (final String path : files(data, day, minimumMs)) {
                long[] total = sum.get(path);
                if (total == null) {
                    sum.put(path, total = new long[ReMarkorStatsData.NAMES.length]);
                }
                final long[] numbers = data.days.get(day).get(path);
                for (int i = 0; i < total.length; i++) {
                    total[i] += numbers[i];
                }
            }
        }
        final List<String> paths = new ArrayList<>(sum.keySet());
        Collections.sort(paths, (a, b) -> Long.compare(time(sum.get(b)), time(sum.get(a))));
        final Map<String, long[]> sorted = new LinkedHashMap<>();
        for (final String path : paths) {
            sorted.put(path, sum.get(path));
        }
        return sorted;
    }

    /** The files' numbers added up per category, longest first. Files without one under NO_CATEGORY */
    public static Map<String, long[]> perCategory(final ReMarkorStatsData data, final Map<String, long[]> files) {
        final Map<String, long[]> sum = new LinkedHashMap<>();
        for (final Map.Entry<String, long[]> file : files.entrySet()) {
            final String category = data.categoryOf.containsKey(file.getKey()) ? data.categoryOf.get(file.getKey()) : NO_CATEGORY;
            long[] total = sum.get(category);
            if (total == null) {
                sum.put(category, total = new long[ReMarkorStatsData.NAMES.length]);
            }
            for (int i = 0; i < total.length; i++) {
                total[i] += file.getValue()[i];
            }
        }
        final List<String> categories = new ArrayList<>(sum.keySet());
        Collections.sort(categories, (a, b) -> Long.compare(time(sum.get(b)), time(sum.get(a))));
        final Map<String, long[]> sorted = new LinkedHashMap<>();
        for (final String category : categories) {
            sorted.put(category, sum.get(category));
        }
        return sorted;
    }

    /**
     * The average of a day, or of a week. Only days on which something was open long enough
     * count, so days off do not pull it down
     */
    public static long average(final ReMarkorStatsData data, final List<String> days, final boolean byWeek,
                               final boolean typed, final long minimumMs) {
        final Set<String> used = new LinkedHashSet<>();
        long total = 0;
        for (final String day : days) {
            if (!files(data, day, minimumMs).isEmpty()) {
                used.add(byWeek ? monday(day) : day);
                for (final long value : bar(data, day, false, typed, minimumMs).values()) {
                    total += value;
                }
            }
        }
        return used.isEmpty() ? 0 : total / used.size();
    }

    /**
     * The top of the value axis: a round number, so that four steps below it are round too
     *
     * @param time values are milliseconds, else characters
     */
    public static long axisTop(final long highest, final boolean time) {
        final long minute = 60_000;
        if (time) {
            for (final long top : new long[]{4, 8, 20, 40, 60, 120, 240, 360, 480, 720, 960, 1440}) {
                if (highest <= top * minute) {
                    return top * minute;
                }
            }
            long top = 1440;
            while (highest > top * minute) {
                top *= 2;
            }
            return top * minute;
        }
        long scale = 100;
        while (true) {
            for (final long top : new long[]{scale, 2 * scale, 4 * scale}) {
                if (highest <= top) {
                    return top;
                }
            }
            scale *= 10;
        }
    }

    /** All files in the order they first appeared, so automatic colors stay the same from week to week */
    public static List<String> allFiles(final ReMarkorStatsData data) {
        final List<String> days = new ArrayList<>(data.days.keySet());
        Collections.sort(days);
        final Set<String> files = new LinkedHashSet<>();
        for (final String day : days) {
            files.addAll(data.days.get(day).keySet());
        }
        return new ArrayList<>(files);
    }

    /** A color chosen for the file, else the one of its category, else 0 */
    public static int chosenColor(final ReMarkorStatsData data, final String path) {
        if (data.colorOf.containsKey(path)) {
            return data.colorOf.get(path);
        }
        final Integer color = data.categories.get(data.categoryOf.get(path));
        return color == null ? 0 : color;
    }

    /**
     * The files of the shown days which have no color chosen, in the order they first appeared.
     * Their place in this list gives their shade, so no two on screen are the same
     */
    public static List<String> shadeOrder(final ReMarkorStatsData data, final List<String> days, final long minimumMs) {
        final Set<String> shown = new LinkedHashSet<>();
        for (final String day : days) {
            shown.addAll(files(data, day, minimumMs));
        }
        final List<String> order = allFiles(data);
        order.retainAll(shown);
        for (final java.util.Iterator<String> i = order.iterator(); i.hasNext(); ) {
            if (chosenColor(data, i.next()) != 0) {
                i.remove();
            }
        }
        return order;
    }

    /**
     * Automatic colors are around the theme's color: the hue moves by 40 degrees at most, while
     * brightness and saturation change from one to the next
     */
    public static int autoColor(final int accent, final int index, final boolean darkTheme) {
        final float[] hsl = toHsl(accent);
        final float[] hues = {0, 40, -40, -40, 40, 0};
        final float[] saturations = {0.75f, 0.60f, 0.45f, 0.80f, 0.35f, 0.35f};
        final float[] shades = darkTheme ? new float[]{0.66f, 0.38f, 0.87f, 0.50f, 0.63f, 0.29f}
                : new float[]{0.40f, 0.26f, 0.64f, 0.33f, 0.52f, 0.20f};
        final int i = index % hues.length;
        final float hue = (hsl[0] + hues[i] + 360) % 360;
        // A grey theme color stays grey
        final float saturation = hsl[1] < 0.1f ? hsl[1] : saturations[i];
        // After all six, between the shades used before
        final float lightness = shades[i] + (index / hues.length % 3) * (darkTheme ? -0.07f : 0.07f);
        return fromHsl(hue, saturation, lightness);
    }

    private static float[] toHsl(final int color) {
        final float r = (color >> 16 & 0xFF) / 255f;
        final float g = (color >> 8 & 0xFF) / 255f;
        final float b = (color & 0xFF) / 255f;
        final float max = Math.max(r, Math.max(g, b));
        final float min = Math.min(r, Math.min(g, b));
        final float delta = max - min;
        final float lightness = (max + min) / 2;
        float hue = 0;
        if (delta > 0) {
            if (max == r) {
                hue = 60 * (((g - b) / delta + 6) % 6);
            } else if (max == g) {
                hue = 60 * ((b - r) / delta + 2);
            } else {
                hue = 60 * ((r - g) / delta + 4);
            }
        }
        final float saturation = delta == 0 ? 0 : delta / (1 - Math.abs(2 * lightness - 1));
        return new float[]{hue, saturation, lightness};
    }

    private static int fromHsl(final float hue, final float saturation, final float lightness) {
        final float a = saturation * Math.min(lightness, 1 - lightness);
        int color = 0xFF;
        for (final int n : new int[]{0, 8, 4}) {
            final float k = (n + hue / 30) % 12;
            final float value = lightness - a * Math.max(-1, Math.min(Math.min(k - 3, 9 - k), 1));
            color = color << 8 | Math.round(255 * value);
        }
        return color;
    }
}
