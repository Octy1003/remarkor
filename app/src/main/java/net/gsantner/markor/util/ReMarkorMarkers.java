// Added for ReMarkor
package net.gsantner.markor.util;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** The text rules of markers. Plain Java, so it can be tested without a phone. */
public final class ReMarkorMarkers {
    public static final String NAME = "{name}";
    public static final String DEFAULT_FORMAT = "@@@" + NAME + "@@@";
    public static final String[] BUILT_IN_FORMATS = {DEFAULT_FORMAT, "[[[marker:" + NAME + "]]]"};
    /** Above this a copy may not arrive, as the clipboard cannot take very long texts. */
    public static final int COPY_LIMIT = 100_000;

    private static final Pattern HEADER = Pattern.compile("^ {0,3}(#{1,3})[ \\t]+(.*\\S)");

    /**
     * A marker or a header in the text, or the start or end of the document (those have no name).
     * A header has no length and sits at the start of its line: its title belongs to what follows.
     */
    public static final class Point {
        public final String name;
        public final int start;
        public final int end;

        /** 1 to 3 for a header, 0 for everything else. */
        public final int level;

        public Point(final String name, final int start, final int end) {
            this(name, start, end, 0);
        }

        private Point(final String name, final int start, final int end, final int level) {
            this.level = level;
            this.name = name;
            this.start = start;
            this.end = end;
        }

        public boolean isMarker() {
            return name != null && level == 0;
        }
    }

    /**
     * The # headers of the wanted levels (index 0 is H1). Lines in code blocks and in the settings
     * block at the top of a file (between --- lines) are not headers.
     */
    public static List<Point> headers(final CharSequence text, final boolean[] wanted) {
        final List<Point> headers = new ArrayList<>();
        final String[] lines = text.toString().split("\n", -1);
        String fence = null;
        boolean frontMatter = lines.length > 0 && lines[0].trim().equals("---");
        int start = 0;
        for (int i = 0; i < lines.length; start += lines[i].length() + 1, i++) {
            final String line = lines[i];
            final String trimmed = line.trim();
            if (frontMatter) {
                frontMatter = i == 0 || !(trimmed.equals("---") || trimmed.equals("..."));
            } else if (fence != null) {
                if (trimmed.startsWith(fence)) {
                    fence = null;
                }
            } else if (trimmed.startsWith("```") || trimmed.startsWith("~~~")) {
                fence = trimmed.substring(0, 3);
            } else {
                final Matcher matcher = HEADER.matcher(line);
                if (matcher.find() && wanted[matcher.group(1).length() - 1]) {
                    final String title = matcher.group(2).replaceAll("[ \\t]+#+$", "").trim();
                    headers.add(new Point(title, start, start, matcher.group(1).length()));
                }
            }
        }
        return headers;
    }

    /** Lines as an editor counts them, without an empty one after the last line break. */
    public static int lineCount(final CharSequence text) {
        int lines = text.length() == 0 || text.charAt(text.length() - 1) == '\n' ? 0 : 1;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == '\n') {
                lines++;
            }
        }
        return lines;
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

    /** The name for a marker added without one: "marker N", counting the ones already there. */
    public static String nextName(final CharSequence text, final String format) {
        final Set<String> taken = new HashSet<>();
        int numbered = 0;
        for (final Point marker : find(text, format)) {
            taken.add(marker.name);
            if (marker.name.matches("marker \\d+")) {
                numbered++;
            }
        }
        int n = numbered + 1;
        while (taken.contains("marker " + n)) {
            n++;
        }
        return "marker " + n;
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
        if (point.level > 0) { // After the header's line
            while (at < text.length() && text.charAt(at) != '\n') {
                at++;
            }
        }
        if (point.name != null && at < text.length() && text.charAt(at) == '\n') {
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
