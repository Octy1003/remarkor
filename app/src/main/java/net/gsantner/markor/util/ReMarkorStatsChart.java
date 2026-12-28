// Added for ReMarkor
package net.gsantner.markor.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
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

    /** One bar: file path or category -> milliseconds or typed characters */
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
            if (byCategory) {
                key = data.categoryOf.containsKey(path) ? data.categoryOf.get(path) : NO_CATEGORY;
            }
            bar.put(key, value + (bar.containsKey(key) ? bar.get(key) : 0));
        }
        return bar;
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
            return 1440 * minute;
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
     * Automatic colors: starting at the theme's color and going around the color wheel, in the
     * widest possible steps, so that neighbors differ. Brightness follows the theme
     */
    public static int autoColor(final int accent, final int index, final boolean darkTheme) {
        final float[] hsl = toHsl(accent);
        final float hue = (hsl[0] + index * 137.5f) % 360;
        final float saturation = Math.max(0.35f, Math.min(0.8f, hsl[1]));
        // After one round of the wheel, a little darker or lighter
        final float lightness = (darkTheme ? 0.65f : 0.45f) + (index / 8 % 3 - 1) * 0.1f * (index < 8 ? 0 : 1);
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
