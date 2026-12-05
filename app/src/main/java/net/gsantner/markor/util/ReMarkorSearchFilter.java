// Added for ReMarkor
package net.gsantner.markor.util;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * Limits a file search by file name and size.
 * <p>
 * The name filter is a comma separated list, a file needs to match one entry of it. An entry like ".md"
 * is a file extension. Anything else is a regex searched anywhere in the name (an invalid one is taken
 * as plain text). Upper and lower case do not matter.
 */
public final class ReMarkorSearchFilter {
    private static final Pattern EXTENSION = Pattern.compile("(\\.[A-Za-z0-9_-]+)+");

    private final List<Pattern> _patterns = new ArrayList<>();

    public ReMarkorSearchFilter(final String commaSeparated) {
        if (commaSeparated == null) {
            return;
        }
        for (String entry : commaSeparated.split(",")) {
            entry = entry.trim();
            if (entry.isEmpty()) {
                continue;
            }
            final int flags = Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE;
            if (EXTENSION.matcher(entry).matches()) {
                _patterns.add(Pattern.compile(Pattern.quote(entry) + "$", flags));
            } else {
                try {
                    _patterns.add(Pattern.compile(entry, flags));
                } catch (PatternSyntaxException e) {
                    _patterns.add(Pattern.compile(Pattern.quote(entry), flags));
                }
            }
        }
    }

    public boolean isEmpty() {
        return _patterns.isEmpty();
    }

    public boolean matches(String fileName) {
        if (_patterns.isEmpty()) {
            return true;
        }
        fileName = fileName.replaceFirst("\\.jenc$", ""); // An encrypted note counts as what is inside
        for (final Pattern pattern : _patterns) {
            if (pattern.matcher(fileName).find()) {
                return true;
            }
        }
        return false;
    }

    /** The size limit in bytes for a number of megabytes as typed. 0 means no limit. */
    public static long bytes(final String megabytes) {
        try {
            final double value = Double.parseDouble(megabytes.trim().replace(',', '.'));
            return value > 0 ? (long) (value * 1024 * 1024) : 0;
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
