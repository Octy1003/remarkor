// Added for ReMarkor
package net.gsantner.markor.util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Working with the paths of files which were moved. Plain Java, so it can be tested. */
public final class ReMarkorPaths {
    private ReMarkorPaths() {
    }

    /** Is this the path itself, or something inside it? */
    public static boolean isWithin(final String path, final String folder) {
        return path.equals(folder) || path.startsWith(folder + "/");
    }

    public static boolean isWithinAny(final String path, final Collection<String> folders) {
        for (final String folder : folders) {
            if (isWithin(path, folder)) {
                return true;
            }
        }
        return false;
    }

    /** Where this path is after "from" became "to", or null if that does not touch it */
    public static String moved(final String path, final String from, final String to) {
        return isWithin(path, from) ? to + path.substring(from.length()) : null;
    }

    private static String parent(final String path) {
        return path.substring(0, Math.max(0, path.lastIndexOf('/')));
    }

    /**
     * One file was found again in another folder. Where the other missing files of its old folder
     * would be, if they went the same way. Which of those exist still has to be checked.
     */
    public static Map<String, String> alongside(final String from, final String to, final Collection<String> missing) {
        final Map<String, String> guesses = new LinkedHashMap<>();
        final String oldFolder = parent(from);
        final String newFolder = parent(to);
        if (!oldFolder.isEmpty() && !oldFolder.equals(newFolder)) {
            final List<String> others = new ArrayList<>(missing);
            others.remove(from);
            for (final String path : others) {
                if (isWithin(path, oldFolder)) {
                    guesses.put(path, moved(path, oldFolder, newFolder));
                }
            }
        }
        return guesses;
    }
}
