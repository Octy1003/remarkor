// Added for ReMarkor
package net.gsantner.markor.util;

import net.gsantner.markor.R;
import net.gsantner.markor.model.AppSettings;

/** The "Copy path" entry of the folder menu: whether it is on, and the path as a shell wants to read it. */
public final class ReMarkorFolderPath {
    private ReMarkorFolderPath() {
    }

    public static boolean isEnabled(final AppSettings settings) {
        return settings.getBool(R.string.pref_key__copy_folder_path, true);
    }

    // Everything a shell would read as more than a plain character
    private static final String SHELL_SPECIAL = " \t\\'\"`$&|;<>()[]{}*?!#~^";

    /** The path with a backslash before spaces and other special characters, ready to paste after "cd ". */
    public static String shellEscape(final String path) {
        final StringBuilder escaped = new StringBuilder();
        for (int i = 0; i < path.length(); i++) {
            final char c = path.charAt(i);
            if (SHELL_SPECIAL.indexOf(c) >= 0) {
                escaped.append('\\');
            }
            escaped.append(c);
        }
        return escaped.toString();
    }
}
