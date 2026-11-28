// Added for ReMarkor
package net.gsantner.markor.util;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;
import android.util.Log;

import androidx.annotation.DrawableRes;
import androidx.annotation.StringRes;

import net.gsantner.markor.R;
import net.gsantner.markor.model.AppSettings;

/**
 * The launcher icons to choose from. To add one: add its images, an activity-alias
 * in AndroidManifest.xml and a line in ALL.
 */
public final class ReMarkorIcons {
    public static final class Icon {
        public final String key;
        private final String alias;
        public final @DrawableRes int drawable;
        public final @StringRes int name;

        private Icon(final String key, final String alias, final int drawable, final int name) {
            this.key = key;
            this.alias = alias;
            this.drawable = drawable;
            this.name = name;
        }
    }

    /** The first one is the default, the only alias that is enabled in the manifest. */
    public static final Icon[] ALL = {
            new Icon("dark", "net.gsantner.markor.LauncherDark", R.drawable.ic_launcher, R.string.app_icon_dark_paper),
            new Icon("light", "net.gsantner.markor.LauncherLight", R.drawable.ic_launcher_light, R.string.app_icon_light_paper),
    };

    private ReMarkorIcons() {
    }

    public static Icon selected(final AppSettings settings) {
        final String key = settings.getString(R.string.pref_key__app_icon, ALL[0].key);
        for (final Icon icon : ALL) {
            if (icon.key.equals(key)) {
                return icon;
            }
        }
        return ALL[0];
    }

    /** Show the launcher entry of the given icon and hide the others. */
    public static void apply(final Context context, final Icon selected) {
        // Enable the new entry before disabling the old one, so there is always one
        setEnabled(context, selected, true);
        for (final Icon icon : ALL) {
            if (icon != selected) {
                setEnabled(context, icon, false);
            }
        }
    }

    private static void setEnabled(final Context context, final Icon icon, final boolean enable) {
        try {
            final PackageManager manager = context.getPackageManager();
            final ComponentName component = new ComponentName(context.getPackageName(), icon.alias);
            final int state = manager.getComponentEnabledSetting(component);
            final boolean enabled = state == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT
                    ? icon == ALL[0]
                    : state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED;
            if (enabled != enable) {
                manager.setComponentEnabledSetting(component, enable
                        ? PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                        : PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP);
            }
        } catch (Exception e) {
            Log.w("ReMarkorIcons", "Could not change the app icon", e);
        }
    }
}
