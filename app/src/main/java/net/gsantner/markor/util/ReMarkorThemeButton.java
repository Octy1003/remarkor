// Added for ReMarkor
package net.gsantner.markor.util;

import android.app.Activity;
import android.widget.Toast;

import net.gsantner.markor.R;
import net.gsantner.markor.model.AppSettings;

/** The optional menu entry which goes through the themes */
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

    /** Light -> Dark -> AMOLED black -> System. The automatic themes count as System. */
    public static void next(final Activity activity) {
        final AppSettings settings = AppSettings.get(activity);
        final String theme = settings.getString(R.string.pref_key__app_theme, "system");
        if ("light".equals(theme)) {
            settings.setBool(R.string.pref_key__amoled_dark, false);
            settings.setString(R.string.pref_key__app_theme, "dark");
        } else if ("dark".equals(theme) && !settings.getBool(R.string.pref_key__amoled_dark, true)) {
            settings.setBool(R.string.pref_key__amoled_dark, true);
        } else if (theme.startsWith("dark")) {
            settings.setString(R.string.pref_key__app_theme, "system");
            Toast.makeText(activity.getApplicationContext(), R.string.remarkor_theme_system, Toast.LENGTH_SHORT).show();
        } else {
            settings.setString(R.string.pref_key__app_theme, "light");
        }
        _changes++;
        settings.applyAppTheme();
        activity.recreate();
    }
}
