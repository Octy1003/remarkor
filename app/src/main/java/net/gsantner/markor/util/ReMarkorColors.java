// Added for ReMarkor
package net.gsantner.markor.util;

import android.content.Context;
import android.graphics.Color;
import android.os.Build;
import android.util.Log;

import androidx.core.graphics.ColorUtils;

import com.google.android.material.color.ReMarkorColorLoader;

import net.gsantner.markor.BuildConfig;
import net.gsantner.markor.R;
import net.gsantner.markor.model.AppSettings;
import net.gsantner.opoc.util.GsContextUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

/** Applies the user's accent colors. Custom colors need Android 11 or newer. */
public final class ReMarkorColors {
    // The color sets. Dev builds default to Blueprint, see also flavorAtest/res/values/colors.xml
    public static final int GREEN_ACCENT = 0xFFC1F7C1;
    public static final int GREEN_SECONDARY = 0xFF263126;
    public static final int BLUEPRINT_ACCENT = 0xFFBDE6FA;
    public static final int BLUEPRINT_SECONDARY = 0xFF0A3A55;
    public static final int DEFAULT_ACCENT = BuildConfig.IS_TEST_BUILD ? BLUEPRINT_ACCENT : GREEN_ACCENT;
    public static final int DEFAULT_SECONDARY = BuildConfig.IS_TEST_BUILD ? BLUEPRINT_SECONDARY : GREEN_SECONDARY;
    public static final int DEFAULT_SYNTAX = 0xFFEF6D01;

    private static final Pattern HEX = Pattern.compile("#?[0-9a-fA-F]{6}");

    private ReMarkorColors() {
    }

    /** Parse RRGGBB, with or without #. Returns the fallback for anything else. */
    static int parse(final String value, final int fallback) {
        final String text = value == null ? "" : value.trim();
        if (!HEX.matcher(text).matches()) {
            return fallback;
        }
        return 0xFF000000 | Integer.parseInt(text.substring(text.length() - 6), 16);
    }

    /**
     * The color chosen with a picker. Older versions stored hex text under another key,
     * which is still read until a color is picked.
     */
    private static int chosen(final AppSettings settings, final int key, final int oldKey, final int fallback) {
        final int stored = settings.getInt(key, 0);
        if (stored != 0) {
            return 0xFF000000 | stored;
        }
        return oldKey == 0 ? fallback : parse(settings.getString(oldKey, ""), fallback);
    }

    public static int chosenAccent(final AppSettings settings) {
        return chosen(settings, R.string.pref_key__accent_color_v2, R.string.pref_key__accent_color, DEFAULT_ACCENT);
    }

    public static int chosenSecondary(final AppSettings settings) {
        return chosen(settings, R.string.pref_key__secondary_accent_color_v2, R.string.pref_key__secondary_accent_color, DEFAULT_SECONDARY);
    }

    public static int chosenSyntax(final AppSettings settings) {
        return chosen(settings, R.string.pref_key__syntax_color, 0, DEFAULT_SYNTAX);
    }

    /** Whether the old hex text is still in use, so the pickers can be brought up to date. */
    public static boolean hasLegacyColors(final AppSettings settings) {
        return settings.getInt(R.string.pref_key__accent_color_v2, 0) == 0
                && (!settings.getString(R.string.pref_key__accent_color, "").isEmpty()
                || !settings.getString(R.string.pref_key__secondary_accent_color, "").isEmpty());
    }

    private static boolean isMaterialYou(final AppSettings settings) {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && settings.getBool(R.string.pref_key__material_you, false);
    }

    /** The accent and secondary color currently in use. */
    private static int[] resolve(final Context context, final AppSettings settings) {
        int accent = chosenAccent(settings);
        int secondary = chosenSecondary(settings);
        // Material You replaces both colors with the system palette
        if (isMaterialYou(settings)) {
            final boolean dark = GsContextUtils.instance.isDarkModeEnabled(context);
            accent = context.getColor(dark ? android.R.color.system_accent1_200 : android.R.color.system_accent1_600);
            secondary = context.getColor(dark ? android.R.color.system_accent2_800 : android.R.color.system_accent2_100);
        } else if (!GsContextUtils.instance.isDarkModeEnabled(context)) {
            // Light mode: the colors trade places. The chosen secondary color highlights text and icons,
            // and the chosen accent color becomes the one behind them (the additional visibility color).
            return new int[]{secondary, accent};
        }
        return new int[]{accent, secondary};
    }

    /** The color of the top and bottom bars when they are not flat: the "additional visibility" color. */
    public static int barColor(final Context context, final AppSettings settings, final int fallback) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            return fallback;
        }
        return resolve(context, settings)[1];
    }

    /** Text and icon color that can be read on the given bar color. */
    public static int readableOn(final int background, final int light, final int dark) {
        return ColorUtils.calculateContrast(Color.WHITE, background) >= ColorUtils.calculateContrast(Color.BLACK, background)
                ? light : dark;
    }

    /**
     * Color for syntax highlighting. The separate syntax color if one is chosen. Otherwise the accent
     * if it is readable on the editor background, or whichever of the two colors stands out more.
     */
    public static int highlightColor(final AppSettings settings) {
        if (!isMaterialYou(settings) && settings.getBool(R.string.pref_key__syntax_color_custom, false)) {
            return chosenSyntax(settings);
        }
        final int[] colors = resolve(settings.getContext(), settings);
        final int background = 0xFF000000 | settings.getEditorBackgroundColor();
        final double accent = ColorUtils.calculateContrast(colors[0], background);
        final double secondary = ColorUtils.calculateContrast(colors[1], background);
        return accent >= 2.5 || accent >= secondary ? colors[0] : colors[1];
    }

    /** Background colors of search results: {the other matches, the active match}. */
    public static int[] searchColors(final AppSettings settings) {
        final boolean dark = GsContextUtils.instance.isDarkModeEnabled(settings.getContext());
        // The accent in dark mode, and the color that trades places with it in light mode
        final int color = resolve(settings.getContext(), settings)[dark ? 0 : 1];
        if (dark) {
            return new int[]{ColorUtils.setAlphaComponent(color, 0x40), ColorUtils.setAlphaComponent(color, 0x80)};
        }
        return new int[]{color, ColorUtils.blendARGB(color, Color.BLACK, 0.2f)};
    }

    /** A quieter version of the highlight color, for list markers and quotes. */
    public static int mutedHighlightColor(final AppSettings settings) {
        return ColorUtils.blendARGB(0xFF000000 | settings.getEditorBackgroundColor(), highlightColor(settings), 0.65f);
    }

    public static void apply(final Context context, final AppSettings settings) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            return;
        }
        try {
            final int[] resolved = resolve(context, settings);
            final int accent = resolved[0];
            final int secondary = resolved[1];
            final boolean backdrop = settings.getBool(R.string.pref_key__accent_backdrop, true);
            // Without a backdrop the add button is filled with the accent, so pick a readable icon
            final double luminance = 0.299 * Color.red(accent) + 0.587 * Color.green(accent) + 0.114 * Color.blue(accent);

            final Map<Integer, Integer> colors = new HashMap<>();
            colors.put(R.color.accent, accent);
            colors.put(R.color.accent_backdrop, backdrop ? secondary : Color.TRANSPARENT);
            colors.put(R.color.fab_background, backdrop ? secondary : accent);
            colors.put(R.color.fab_icon, backdrop ? accent : (luminance > 150 ? Color.BLACK : Color.WHITE));
            // The main button of a dialog swaps the two colors
            colors.put(R.color.button_primary_background, backdrop ? accent : Color.TRANSPARENT);
            colors.put(R.color.button_primary_text, backdrop ? secondary : accent);
            ReMarkorColorLoader.apply(context, colors);
        } catch (Exception e) {
            Log.w("ReMarkorColors", "Could not apply custom colors", e);
        }
    }
}
