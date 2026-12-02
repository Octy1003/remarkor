// Added for ReMarkor
package net.gsantner.markor.util;

import android.content.Context;
import android.graphics.Color;
import android.os.Build;
import android.util.Log;

import androidx.annotation.StringRes;
import androidx.core.graphics.ColorUtils;

import com.google.android.material.color.ReMarkorColorLoader;

import net.gsantner.markor.BuildConfig;
import net.gsantner.markor.R;
import net.gsantner.markor.model.AppSettings;
import net.gsantner.opoc.util.GsContextUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

    /**
     * A set of colors that can be picked in one go. A syntax color of 0 means the separate
     * syntax color is switched off.
     */
    public static final class Preset {
        private final @StringRes int nameRes; // 0 for a palette the user saved
        private final String customName;
        private final int accent;
        private final int secondary;
        private final int syntax;

        private Preset(final @StringRes int name, final int accent, final int secondary, final int syntax) {
            this(name, null, accent, secondary, syntax);
        }

        private Preset(final @StringRes int nameRes, final String customName, final int accent, final int secondary, final int syntax) {
            this.nameRes = nameRes;
            this.customName = customName;
            this.accent = accent;
            this.secondary = secondary;
            this.syntax = syntax;
        }

        public String label(final Context context) {
            return nameRes != 0 ? context.getString(nameRes) : customName;
        }

        /** Palettes the user saved can be deleted, the built-in ones cannot. */
        public boolean isCustom() {
            return nameRes == 0;
        }

        /** Saves the colors of this preset as the colors in use. */
        public void applyTo(final AppSettings settings) {
            settings.setInt(R.string.pref_key__accent_color_v2, accent);
            settings.setInt(R.string.pref_key__secondary_accent_color_v2, secondary);
            settings.setBool(R.string.pref_key__syntax_color_custom, syntax != 0);
            if (syntax != 0) {
                settings.setInt(R.string.pref_key__syntax_color, syntax);
            }
        }
    }

    private static final Preset GREEN = new Preset(R.string.color_preset_pastel_green, GREEN_ACCENT, GREEN_SECONDARY, 0);
    private static final Preset BLUEPRINT = new Preset(R.string.app_icon_blueprint, BLUEPRINT_ACCENT, BLUEPRINT_SECONDARY, 0);
    private static final Preset GRAYSCALE = new Preset(R.string.color_preset_grayscale, 0xFFE0E0E0, 0xFF474747, 0);
    /** Secret palette, listed once the hidden looks are unlocked. */
    private static final Preset CUTESY = new Preset(R.string.color_preset_cutesy, 0xFFFF1493, 0xFF390769, 0);
    private static final Preset MARKOR = new Preset(R.string.color_preset_markor, 0xFFF04B4B, 0xFF1F1F36, DEFAULT_SYNTAX);

    /** The presets to offer. The default of this build comes first. */
    public static List<Preset> presets(final AppSettings settings) {
        final List<Preset> presets = new ArrayList<>();
        if (BuildConfig.IS_TEST_BUILD) {
            // Dev builds: Blueprint, Pastel green
            presets.add(BLUEPRINT);
            presets.add(GREEN);
        } else {
            presets.add(GREEN);
        }
        presets.add(GRAYSCALE);
        presets.add(MARKOR);
        // Normal builds get Blueprint once hidden looks are unlocked
        if (!BuildConfig.IS_TEST_BUILD && ReMarkorIcons.isUnlocked(settings)) {
            presets.add(BLUEPRINT);
        }
        // More secret palettes: add them here, listed once the hidden looks are unlocked
        if (ReMarkorIcons.isUnlocked(settings)) {
            presets.add(CUTESY);
        }
        presets.addAll(customPresets(settings));
        return presets;
    }

    // Palettes the user saved: one per line, "name<TAB>accent<TAB>secondary<TAB>syntax" with the colors as numbers
    private static final String CUSTOM_PALETTES = "custom_color_palettes";

    private static List<Preset> customPresets(final AppSettings settings) {
        final List<Preset> presets = new ArrayList<>();
        for (final String line : settings.getString(CUSTOM_PALETTES, "").split("\n")) {
            final String[] parts = line.split("\t");
            if (parts.length != 4) {
                continue;
            }
            try {
                presets.add(new Preset(0, parts[0], Integer.parseInt(parts[1]), Integer.parseInt(parts[2]), Integer.parseInt(parts[3])));
            } catch (NumberFormatException ignored) {
            }
        }
        return presets;
    }

    private static void saveCustomPresets(final AppSettings settings, final List<Preset> presets) {
        final StringBuilder out = new StringBuilder();
        for (final Preset preset : presets) {
            if (preset.isCustom()) {
                out.append(preset.customName).append('\t').append(preset.accent).append('\t')
                        .append(preset.secondary).append('\t').append(preset.syntax).append('\n');
            }
        }
        settings.setString(CUSTOM_PALETTES, out.toString());
    }

    /** Saves the colors in use as a palette with this name. A palette with the same name is replaced. */
    public static void saveCurrentAs(final AppSettings settings, final String name) {
        final String clean = name.replaceAll("[\\t\\n]", " ").trim();
        final List<Preset> custom = customPresets(settings);
        for (int i = custom.size() - 1; i >= 0; i--) {
            if (custom.get(i).customName.equalsIgnoreCase(clean)) {
                custom.remove(i);
            }
        }
        custom.add(new Preset(0, clean, chosenAccent(settings), chosenSecondary(settings),
                settings.getBool(R.string.pref_key__syntax_color_custom, false) ? chosenSyntax(settings) : 0));
        saveCustomPresets(settings, custom);
    }

    public static void deleteCustom(final AppSettings settings, final Preset preset) {
        final List<Preset> custom = customPresets(settings);
        for (int i = custom.size() - 1; i >= 0; i--) {
            if (custom.get(i).customName.equals(preset.customName)) {
                custom.remove(i);
            }
        }
        saveCustomPresets(settings, custom);
    }

    private ReMarkorColors() {
    }

    /** The color chosen with a picker, or the fallback if none has been chosen yet. */
    private static int chosen(final AppSettings settings, final int key, final int fallback) {
        final int stored = settings.getInt(key, 0);
        return stored != 0 ? 0xFF000000 | stored : fallback;
    }

    public static int chosenAccent(final AppSettings settings) {
        return chosen(settings, R.string.pref_key__accent_color_v2, DEFAULT_ACCENT);
    }

    public static int chosenSecondary(final AppSettings settings) {
        return chosen(settings, R.string.pref_key__secondary_accent_color_v2, DEFAULT_SECONDARY);
    }

    public static int chosenSyntax(final AppSettings settings) {
        return chosen(settings, R.string.pref_key__syntax_color, DEFAULT_SYNTAX);
    }

    private static boolean isMaterialYou(final AppSettings settings) {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && settings.getBool(R.string.pref_key__material_you, false);
    }

    /** The two colors the app is showing right now. In light mode the chosen colors have traded places, see {@link #resolve}. */
    private static final class InUse {
        /** Highlights text and icons. */
        final int accent;
        /** Sits behind the accent (the "additional visibility" color). */
        final int secondary;

        InUse(final int accent, final int secondary) {
            this.accent = accent;
            this.secondary = secondary;
        }
    }

    /** The accent and secondary color currently in use. */
    private static InUse resolve(final Context context, final AppSettings settings) {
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
            return new InUse(secondary, accent);
        }
        return new InUse(accent, secondary);
    }

    /** The color of the top and bottom bars when they are not flat: the "additional visibility" color. */
    public static int barColor(final Context context, final AppSettings settings, final int fallback) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            return fallback;
        }
        return resolve(context, settings).secondary;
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
        final InUse colors = resolve(settings.getContext(), settings);
        final int background = 0xFF000000 | settings.getEditorBackgroundColor();
        final double accentContrast = ColorUtils.calculateContrast(colors.accent, background);
        final double secondaryContrast = ColorUtils.calculateContrast(colors.secondary, background);
        return accentContrast >= 2.5 || accentContrast >= secondaryContrast ? colors.accent : colors.secondary;
    }

    /** Background colors of search results: {the other matches, the active match}. */
    public static int[] searchColors(final AppSettings settings) {
        final boolean dark = GsContextUtils.instance.isDarkModeEnabled(settings.getContext());
        // The accent in dark mode, and the color that trades places with it in light mode
        final InUse colors = resolve(settings.getContext(), settings);
        final int color = dark ? colors.accent : colors.secondary;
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
            final InUse resolved = resolve(context, settings);
            final int accent = resolved.accent;
            final int secondary = resolved.secondary;
            final boolean backdrop = settings.getBool(R.string.pref_key__accent_backdrop, true);

            final Map<Integer, Integer> colors = new HashMap<>();
            colors.put(R.color.accent, accent);
            colors.put(R.color.accent_backdrop, backdrop ? secondary : Color.TRANSPARENT);
            colors.put(R.color.fab_background, backdrop ? secondary : accent);
            // Without a backdrop the add button is filled with the accent, so pick a readable icon
            colors.put(R.color.fab_icon, backdrop ? accent : readableOn(accent, Color.WHITE, Color.BLACK));
            // The main button of a dialog swaps the two colors
            colors.put(R.color.button_primary_background, backdrop ? accent : Color.TRANSPARENT);
            colors.put(R.color.button_primary_text, backdrop ? secondary : accent);
            ReMarkorColorLoader.apply(context, colors);
        } catch (Exception e) {
            Log.w("ReMarkorColors", "Could not apply custom colors", e);
        }
    }
}
