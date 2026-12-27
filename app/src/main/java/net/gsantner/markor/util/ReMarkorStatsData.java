// Added for ReMarkor
package net.gsantner.markor.util;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The statistics themselves: plain numbers per day and file, and the rules for counting them.
 * Plain Java, so it can be tested.
 */
public final class ReMarkorStatsData {
    // The kinds of numbers. New ones go at the end, they are saved by name
    public static final int EDIT_MS = 0;
    public static final int VIEW_MS = 1;
    public static final int TYPED = 2;
    public static final int PASTED = 3;
    public static final int REMOVED = 4;
    public static final int REMOVED_BULK = 5;
    public static final String[] NAMES = {"edit_ms", "view_ms", "typed", "pasted", "removed", "removed_bulk"};

    /** This many characters in one go are not typing */
    public static final int BULK = 30;

    /** day (yyyy-MM-dd) -> file path -> numbers */
    public final Map<String, Map<String, long[]>> days = new LinkedHashMap<>();

    public void add(final String day, final String path, final int kind, final long amount) {
        if (amount > 0) {
            numbers(day, path)[kind] += amount;
        }
    }

    private long[] numbers(final String day, final String path) {
        Map<String, long[]> files = days.get(day);
        if (files == null) {
            days.put(day, files = new LinkedHashMap<>());
        }
        long[] numbers = files.get(path);
        if (numbers == null) {
            files.put(path, numbers = new long[NAMES.length]);
        }
        return numbers;
    }

    /**
     * One change the user made to the text
     *
     * @param before what was there
     * @param after  what is there now
     * @param pasted it came from "Paste"
     */
    public void change(final String day, final String path, final CharSequence before, final CharSequence after, final boolean pasted) {
        // Keyboards often replace a whole word to add one letter: only the part that differs counts
        final int shorter = Math.min(before.length(), after.length());
        int start = 0;
        while (start < shorter && before.charAt(start) == after.charAt(start)) {
            start++;
        }
        int end = 0;
        while (end < shorter - start && before.charAt(before.length() - 1 - end) == after.charAt(after.length() - 1 - end)) {
            end++;
        }
        final int removed = before.length() - start - end;
        final int added = after.length() - start - end;
        add(day, path, removed >= BULK ? REMOVED_BULK : REMOVED, removed);
        if (pasted || added >= BULK) {
            add(day, path, PASTED, added);
        } else {
            // Enter in a list also brings the indent and the bullet: only the Enter was typed
            add(day, path, TYPED, added > 1 && after.charAt(start) == '\n' ? 1 : added);
        }
    }

    /**
     * One change made by a tool, such as a toolbar button. Only what it makes longer or shorter counts,
     * so moving, sorting or indenting lines adds nothing.
     */
    public void toolChange(final String day, final String path, final CharSequence before, final CharSequence after) {
        final int difference = after.length() - before.length();
        if (difference == 0 || withoutSpaces(before).equals(withoutSpaces(after))) {
            return;
        }
        if (difference > 0) {
            add(day, path, PASTED, difference);
        } else {
            add(day, path, -difference >= BULK ? REMOVED_BULK : REMOVED, -difference);
        }
    }

    private static String withoutSpaces(final CharSequence text) {
        final StringBuilder result = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            if (!Character.isWhitespace(text.charAt(i))) {
                result.append(text.charAt(i));
            }
        }
        return result.toString();
    }

    /**
     * Take over the numbers of a saved copy
     *
     * @param replace forget what is here first. Otherwise the higher number wins, so nothing is doubled
     */
    public void restore(final ReMarkorStatsData copy, final boolean replace) {
        if (replace) {
            days.clear();
        }
        for (final Map.Entry<String, Map<String, long[]>> day : copy.days.entrySet()) {
            for (final Map.Entry<String, long[]> file : day.getValue().entrySet()) {
                final long[] here = numbers(day.getKey(), file.getKey());
                for (int i = 0; i < here.length; i++) {
                    here[i] = Math.max(here[i], file.getValue()[i]);
                }
            }
        }
    }

    /** A file or folder was renamed or moved: its history goes with it */
    public boolean move(final String from, final String to) {
        boolean changed = false;
        for (final Map<String, long[]> files : days.values()) {
            final List<String> moved = new ArrayList<>();
            for (final String path : files.keySet()) {
                if (path.equals(from) || path.startsWith(from + "/")) {
                    moved.add(path);
                }
            }
            for (final String path : moved) {
                final long[] numbers = files.remove(path);
                final String target = to + path.substring(from.length());
                final long[] there = files.get(target);
                if (there == null) {
                    files.put(target, numbers);
                } else {
                    for (int i = 0; i < there.length; i++) {
                        there[i] += numbers[i];
                    }
                }
                changed = true;
            }
        }
        return changed;
    }

    /** Time to add for one tick of the clock: none once nothing has happened for longer than the limit */
    public static long activeTime(final long now, final long lastTick, final long lastInput, final long idleLimit) {
        // A tick that comes very late means the app was asleep, not that it was read all along
        return now - lastInput > idleLimit ? 0 : Math.max(0, Math.min(now - lastTick, 2000));
    }
}
