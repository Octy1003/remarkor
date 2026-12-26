// Added for ReMarkor
package net.gsantner.markor.util;

import java.io.File;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * How trashed files are named: they stay in their folder as ".trashbin-name", and as
 * ".trashbin~2-name" and so on when that is taken. Plain Java, so it can be tested.
 */
public final class ReMarkorTrashNames {
    private static final Pattern TRASHED = Pattern.compile("\\.trashbin(~\\d+)?-(.+)", Pattern.DOTALL);

    private ReMarkorTrashNames() {
    }

    public static boolean isTrashed(final String name) {
        return TRASHED.matcher(name).matches();
    }

    /** The name it had before; other names are returned as they are */
    public static String originalName(final String name) {
        final Matcher matcher = TRASHED.matcher(name);
        return matcher.matches() ? matcher.group(2) : name;
    }

    /** A trash name for this file that nothing in its folder has yet */
    public static File trashTarget(final File file) {
        File target = new File(file.getParentFile(), ".trashbin-" + file.getName());
        for (int n = 2; target.exists(); n++) {
            target = new File(file.getParentFile(), ".trashbin~" + n + "-" + file.getName());
        }
        return target;
    }

    /** The old name, or "name (2).md" and so on if that is in use again */
    public static File restoreTarget(final File folder, final String name, final boolean isFolder) {
        // Folders have no extension, and the dot of a hidden file does not start one
        final int dot = isFolder || name.lastIndexOf('.') <= 0 ? name.length() : name.lastIndexOf('.');
        File target = new File(folder, name);
        for (int n = 2; target.exists(); n++) {
            target = new File(folder, name.substring(0, dot) + " (" + n + ")" + name.substring(dot));
        }
        return target;
    }

    /** Is one of the folders above this file in the Trash? */
    public static boolean hasTrashedParent(final File file) {
        for (File parent = file.getParentFile(); parent != null; parent = parent.getParentFile()) {
            if (isTrashed(parent.getName())) {
                return true;
            }
        }
        return false;
    }

    /** Trashed itself or somewhere inside a trashed folder */
    public static boolean isInTrash(final File file) {
        return isTrashed(file.getName()) || hasTrashedParent(file);
    }
}
