// Added for ReMarkor
package net.gsantner.markor.util;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;
import android.util.Log;

import androidx.annotation.DrawableRes;
import androidx.annotation.StringRes;

import net.gsantner.markor.BuildConfig;
import net.gsantner.markor.R;
import net.gsantner.markor.model.AppSettings;

import java.util.ArrayList;
import java.util.List;

/**
 * The launcher icons to choose from. To add one: add its images, an activity-alias
 * in AndroidManifest.xml and a line in ALL. Hidden ones appear after holding the
 * App icon setting.
 */
public final class ReMarkorIcons {
    public static final class Icon {
        public final String key;
        private final String alias;
        public final @DrawableRes int drawable;
        public final @StringRes int name;

        private final boolean hidden;

        /** The key is what is saved in the settings. The manifest alias is "Launcher" plus the key with a capital first letter. */
        private Icon(final String key, final int drawable, final int name, final boolean hidden) {
            this.key = key;
            this.alias = "net.gsantner.markor.Launcher" + Character.toUpperCase(key.charAt(0)) + key.substring(1);
            this.drawable = drawable;
            this.name = name;
            this.hidden = hidden;
        }
    }

    private static final Icon DARK = new Icon("dark", R.drawable.ic_launcher, R.string.app_icon_dark_paper, false);
    private static final Icon LIGHT = new Icon("light", R.drawable.ic_launcher_light, R.string.app_icon_light_paper, false);
    private static final Icon MONO_DARK = new Icon("monoDark", R.drawable.ic_launcher_mono_dark, R.string.app_icon_mono_dark, false);
    private static final Icon MONO_LIGHT = new Icon("monoLight", R.drawable.ic_launcher_mono_light, R.string.app_icon_mono_light, false);
    // Dev builds show Blueprint right away
    private static final Icon BLUEPRINT = new Icon("blueprint", R.drawable.ic_launcher_blueprint, R.string.app_icon_blueprint, !BuildConfig.IS_TEST_BUILD);

    /** The default. Its alias is the only one enabled in the manifest, see remarkor-flavor.xml */
    private static final Icon DEFAULT = BuildConfig.IS_TEST_BUILD ? BLUEPRINT : DARK;

    /** Every icon, in the order they are listed. The default is always first. */
    private static final Icon[] ALL = createAll();

    private static Icon[] createAll() {
        final List<Icon> icons = new ArrayList<>();
        if (BuildConfig.IS_TEST_BUILD) {
            // Dev builds: Blueprint, Light, Dark, the monochrome ones
            icons.add(BLUEPRINT);
            icons.add(LIGHT);
            icons.add(DARK);
            icons.add(MONO_DARK);
            icons.add(MONO_LIGHT);
        } else {
            // Normal builds: Dark, Light, the monochrome ones, and Blueprint once it is unlocked
            icons.add(DARK);
            icons.add(LIGHT);
            icons.add(MONO_DARK);
            icons.add(MONO_LIGHT);
            icons.add(BLUEPRINT);
        }
        // The animals are always hidden until unlocked
        icons.add(new Icon("chipmunk", R.drawable.ic_launcher_chipmunk, R.string.app_icon_chipmunk, true));
        icons.add(new Icon("octopus", R.drawable.ic_launcher_octopus, R.string.app_icon_octopus, true));
        icons.add(new Icon("crocodile", R.drawable.ic_launcher_crocodile, R.string.app_icon_crocodile, true));
        icons.add(new Icon("ribbon", R.drawable.ic_launcher_ribbon, R.string.app_icon_ribbon, true));
        icons.add(new Icon("parrot", R.drawable.ic_launcher_parrot, R.string.app_icon_parrot, true));
        return icons.toArray(new Icon[0]);
    }

    private ReMarkorIcons() {
    }

    public static Icon selected(final AppSettings settings) {
        final String key = settings.getString(R.string.pref_key__app_icon, DEFAULT.key);
        for (final Icon icon : ALL) {
            if (icon.key.equals(key)) {
                return icon;
            }
        }
        return DEFAULT;
    }

    /** Whether the hidden icons and color set have been found. */
    public static boolean isUnlocked(final AppSettings settings) {
        return settings.getBool(R.string.pref_key__icons_unlocked, false);
    }

    public static void unlock(final AppSettings settings) {
        settings.setBool(R.string.pref_key__icons_unlocked, true);
    }

    /** The icons to offer. The one in use is always listed. */
    public static List<Icon> available(final AppSettings settings) {
        final Icon selected = selected(settings);
        final boolean unlocked = isUnlocked(settings);
        final List<Icon> icons = new ArrayList<>();
        for (final Icon icon : ALL) {
            if (unlocked || !icon.hidden || icon == selected) {
                icons.add(icon);
            }
        }
        return icons;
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
                    ? icon == DEFAULT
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
