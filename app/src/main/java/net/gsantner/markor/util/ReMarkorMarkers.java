// Added for ReMarkor
package net.gsantner.markor.util;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** The text rules of markers. Plain Java, so it can be tested without a phone. */
public final class ReMarkorMarkers {
    public static final String NAME = "{name}";
    public static final String DEFAULT_FORMAT = "[[[marker:" + NAME + "]]]";
    /** Larger pieces are not copied to the clipboard, which cannot take very long texts. */
    public static final int COPY_LIMIT = 100_000;

    /** A marker in the text, or the start or end of the document (those have no name and no length). */
    public static final class Point {
        public final String name;
        public final int start;
        public final int end;

        public Point(final String name, final int start, final int end) {
            this.name = name;
            this.start = start;
            this.end = end;
        }

        public boolean isMarker() {
            return name != null;
        }
    }

    private ReMarkorMarkers() {
    }

    /** One {name}, with something before and after it, all on one line. */
    public static boolean isValidFormat(final String format) {
        if (format == null || format.indexOf('\n') >= 0) {
            return false;
        }
        final int at = format.indexOf(NAME);
        return at > 0 && at == format.lastIndexOf(NAME)
                && !format.substring(0, at).trim().isEmpty()
                && !format.substring(at + NAME.length()).trim().isEmpty();
    }

    public static String markerText(final String format, final String name) {
        return format.replace(NAME, name);
    }

    public static List<Point> find(final CharSequence text, final String format) {
        final int at = format.indexOf(NAME);
        final Pattern pattern = Pattern.compile(Pattern.quote(format.substring(0, at))
                + "(.+?)" + Pattern.quote(format.substring(at + NAME.length())));
        final List<Point> markers = new ArrayList<>();
        final Matcher matcher = pattern.matcher(text);
        while (matcher.find()) {
            markers.add(new Point(matcher.group(1), matcher.start(), matcher.end()));
        }
        return markers;
    }

    /** A name is fine if the marker made with it is read back with the same name. */
    public static boolean isValidName(final String format, final String name) {
        if (name == null || name.trim().isEmpty() || name.indexOf('\n') >= 0) {
            return false;
        }
        final String marker = markerText(format, name);
        final List<Point> found = find(marker, format);
        return found.size() == 1 && found.get(0).name.equals(name) && found.get(0).end == marker.length();
    }

    /**
     * {from, to} of the text between two points, the earlier one first. The markers are not part of
     * it, and neither are the line break after the first or the indentation before the second.
     */
    public static int[] between(final CharSequence text, final Point first, final Point second) {
        int from = first.end;
        if (first.isMarker() && from < text.length() && text.charAt(from) == '\n') {
            from++;
        }
        int to = second.start;
        if (second.isMarker()) {
            int line = to;
            while (line > 0 && (text.charAt(line - 1) == ' ' || text.charAt(line - 1) == '\t')) {
                line--;
            }
            if (line == 0 || text.charAt(line - 1) == '\n') {
                to = line;
            }
        }
        return new int[]{from, Math.max(from, to)};
    }

    /** Where to insert, when pasting after a point (at the start or end of the document for those). */
    public static int pastePosition(final CharSequence text, final Point point) {
        int at = point.end;
        if (point.isMarker() && at < text.length() && text.charAt(at) == '\n') {
            at++;
        }
        return at;
    }

    /** The content with the line breaks it needs to stand on its own lines at this position. */
    public static String onOwnLines(final CharSequence text, final int at, final String content) {
        final String before = at > 0 && text.charAt(at - 1) != '\n' ? "\n" : "";
        final String after = at < text.length() && text.charAt(at) != '\n' && !content.endsWith("\n") ? "\n" : "";
        return before + content + after;
    }
}
