// Added for ReMarkor
package net.gsantner.markor.util;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.util.Log;

import net.gsantner.markor.R;
import net.gsantner.markor.model.AppSettings;

import java.io.File;

/**
 * Opens a folder in Termux, with Termux's RUN_COMMAND intent.
 * It needs the RUN_COMMAND permission of Termux (asked for the first time it is used) and
 * allow-external-apps=true in ~/.termux/termux.properties.
 */
public final class ReMarkorTermux {
    public static final String PERMISSION = "com.termux.permission.RUN_COMMAND";
    private static final String PACKAGE = "com.termux";
    private static final String BASH = "/data/data/com.termux/files/usr/bin/bash";

    public static final String MODE_OFF = "off";
    public static final String MODE_TERMUX = "termux";
    public static final String MODE_COPY = "copy";

    private ReMarkorTermux() {
    }

    /** What the folder menu entry does: off, open in Termux, or copy the path. Takes the old on/off switch into account until the new setting is chosen. */
    public static String mode(final AppSettings settings) {
        final String mode = settings.getString(R.string.pref_key__termux_action, "");
        if (mode == null || mode.isEmpty()) {
            return settings.getBool(R.string.pref_key__termux_enabled, true) ? MODE_COPY : MODE_OFF;
        }
        return mode;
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

    public static boolean isInstalled(final Context context) {
        try {
            context.getPackageManager().getPackageInfo(PACKAGE, 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    public static boolean hasPermission(final Context context) {
        return context.checkSelfPermission(PERMISSION) == PackageManager.PERMISSION_GRANTED;
    }

    /** Starts a Termux session in the folder. Returns false if Termux refused or could not be reached. */
    public static boolean open(final Context context, final File folder) {
        final Intent intent = new Intent("com.termux.RUN_COMMAND");
        intent.setComponent(new ComponentName(PACKAGE, "com.termux.app.RunCommandService"));
        intent.putExtra("com.termux.RUN_COMMAND_PATH", BASH);
        intent.putExtra("com.termux.RUN_COMMAND_ARGUMENTS", new String[]{"-l"}); // A normal login shell
        intent.putExtra("com.termux.RUN_COMMAND_WORKDIR", folder.getAbsolutePath());
        intent.putExtra("com.termux.RUN_COMMAND_BACKGROUND", false);
        intent.putExtra("com.termux.RUN_COMMAND_SESSION_ACTION", "0"); // Switch to the new session and open Termux
        try {
            return context.startForegroundService(intent) != null;
        } catch (RuntimeException e) { // Not allowed (permission, allow-external-apps) or not running
            Log.w("ReMarkorTermux", "Could not open Termux", e);
            return false;
        }
    }
}
