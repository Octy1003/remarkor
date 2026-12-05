// Added for ReMarkor
package net.gsantner.markor.util;

import android.app.Activity;

import net.gsantner.markor.R;
import net.gsantner.markor.model.AppSettings;
import net.gsantner.opoc.util.GsContextUtils;

/** The optional menu entry which goes Light -> Dark -> AMOLED black -> Light */
public final class ReMarkorThemeButton {
    private static int _changes; // Counts uses, so screens in the background know to redraw

    private ReMarkorThemeButton() {
    }

    public static boolean isShown(final AppSettings settings) {
        return settings.getBool(R.string.pref_key__theme_button, false);
    }

    public static int changes() {
        return _changes;
    }

    /** Switches to the theme after the one on screen. "System" and the automatic themes are replaced. */
    public static void next(final Activity activity) {
        final AppSettings settings = AppSettings.get(activity);
        final boolean dark = GsContextUtils.instance.isDarkModeEnabled(activity);
        final boolean black = settings.isAmoledActive();
        final boolean toLight = dark && black;
        if (!toLight) {
            settings.setBool(R.string.pref_key__amoled_dark, dark); // Light -> dark, dark -> black
        }
        settings.setString(R.string.pref_key__app_theme, toLight ? "light" : "dark");
        _changes++;
        settings.applyAppTheme();
        activity.recreate();
    }
}
