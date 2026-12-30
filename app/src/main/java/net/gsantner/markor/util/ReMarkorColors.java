// Added for ReMarkor
package net.gsantner.markor.util;

import android.content.Context;
import android.graphics.Color;
import android.os.Build;
import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.StringRes;
import androidx.core.graphics.ColorUtils;

import com.google.android.material.color.ReMarkorColorLoader;

import net.gsantner.markor.BuildConfig;
import net.gsantner.markor.R;
import net.gsantner.markor.model.AppSettings;
import net.gsantner.opoc.util.GsContextUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Applies the user's accent colors. Custom colors need Android 11 or newer. */
public final class ReMarkorColors {
    // The color sets. Dev builds default to Blueprint, see also flavorAtest/res/values/colors.xml
    public static final int GREEN_ACCENT = 0xFFC1F7C1;
    public static final int GREEN_SECONDARY = 0xFF263126;
    public static final int BLUEPRINT_ACCENT = 0xFF64F0E2;
    public static final int BLUEPRINT_SECONDARY = 0xFF2C4A5C;
    public static final int BLUEPRINT_SYNTAX = 0xFF06AC7C;
    public static final int DEFAULT_SYNTAX = 0xFFEF6D01;

    /**
     * A set of colors that can be picked in one go. The first syntax color is for the dark theme,
     * the secondary one for the light theme. 0 for both means the separate syntax color is switched off.
     */
    public static final class Preset {
        private final @StringRes int nameRes; // 0 for a palette the user saved
        private final String customName;
        private final int accent;
        private final int secondary;
        private final int syntax;
        private final int syntaxLight;
        private String key; // Names a built-in palette, to remember that it was removed

        private Preset(final String key, final @StringRes int name, final int accent, final int secondary, final int syntax, final int syntaxLight) {
            this(name, null, accent, secondary, syntax, syntaxLight);
            this.key = key;
        }

        private Preset(final @StringRes int nameRes, final String customName, final int accent, final int secondary, final int syntax, final int syntaxLight) {
            this.nameRes = nameRes;
            this.customName = customName;
            this.accent = accent;
            this.secondary = secondary;
            this.syntax = syntax;
            this.syntaxLight = syntaxLight;
        }

        public String label(final Context context) {
            return nameRes != 0 ? context.getString(nameRes) : customName;
        }

        /** A palette the user saved. */
        public boolean isCustom() {
            return nameRes == 0;
        }

        /** Saves the colors of this preset as the colors in use. */
        public void applyTo(final AppSettings settings) {
            settings.setInt(R.string.pref_key__accent_color_v2, accent);
            settings.setInt(R.string.pref_key__secondary_accent_color_v2, secondary);
            settings.setBool(R.string.pref_key__syntax_color_custom, syntax != 0 || syntaxLight != 0);
            // A missing color must not keep the one of the previous palette around
            setOrRemove(settings, R.string.pref_key__syntax_color, syntax);
            setOrRemove(settings, R.string.pref_key__syntax_color_light, syntaxLight);
        }
    }

    private static void setOrRemove(final AppSettings settings, final int key, final int color) {
        if (color != 0) {
            settings.setInt(key, color);
        } else {
            settings.remove(key);
        }
    }

    // Built-in palettes: accent, secondary, syntax (dark theme), secondary syntax (light theme)
    private static final Preset GREEN = new Preset("green", R.string.color_preset_pastel_green, GREEN_ACCENT, GREEN_SECONDARY, 0, 0);
    private static final Preset BLUEPRINT = new Preset("blueprint", R.string.app_icon_blueprint, BLUEPRINT_ACCENT, BLUEPRINT_SECONDARY, BLUEPRINT_SYNTAX, BLUEPRINT_SYNTAX);
    private static final Preset GRAYSCALE = new Preset("grayscale", R.string.color_preset_grayscale, 0xFFE0E0E0, 0xFF474747, 0, 0);
    private static final Preset ONE_BIT = new Preset("one_bit", R.string.color_preset_one_bit, 0xFFFFFFFF, 0xFF000000, 0, 0);
    private static final Preset VIVID_BLUE = new Preset("vivid_blue", R.string.color_preset_vivid_blue, 0xFF09A0E0, 0xFF133F57, 0xFF286DE0, 0xFF286DE0);
    private static final Preset CHERRY = new Preset("cherry", R.string.color_preset_cherry, 0xFFE00060, 0xFF421A1A, 0xFF249938, 0xFF249938);
    /** Secret palette, listed once the hidden looks are unlocked. */
    private static final Preset CUTESY = new Preset("cutesy", R.string.color_preset_cutesy, 0xFFFF1493, 0xFF390769, 0, 0);
    private static final Preset MARKOR = new Preset("markor", R.string.color_preset_markor, 0xFFF04B4B, 0xFF1F1F36, DEFAULT_SYNTAX, DEFAULT_SYNTAX);
    /** The palette a fresh install starts with. */
    private static final Preset DEFAULT_PRESET = BuildConfig.IS_TEST_BUILD ? BLUEPRINT : GREEN;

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
        presets.add(ONE_BIT);
        presets.add(VIVID_BLUE);
        presets.add(CHERRY);
        presets.add(MARKOR);
        // Normal builds get Blueprint once hidden looks are unlocked
        if (!BuildConfig.IS_TEST_BUILD && ReMarkorIcons.isUnlocked(settings)) {
            presets.add(BLUEPRINT);
        }
        // More secret palettes: add them here, listed once the hidden looks are unlocked
        if (ReMarkorIcons.isUnlocked(settings)) {
            presets.add(CUTESY);
        }
        final List<String> removed = removedBuiltIns(settings);
        for (int i = presets.size() - 1; i >= 0; i--) {
            if (removed.contains(presets.get(i).key)) {
                presets.remove(i);
            }
        }
        presets.addAll(customPresets(settings));
        return presets;
    }

    // Built-in palettes the user removed, comma separated keys
    private static final String REMOVED_PALETTES = "removed_color_palettes";

    private static List<String> removedBuiltIns(final AppSettings settings) {
        return new ArrayList<>(Arrays.asList(settings.getString(REMOVED_PALETTES, "").split(",")));
    }

    public static boolean hasRemovedBuiltIns(final AppSettings settings) {
        return !settings.getString(REMOVED_PALETTES, "").isEmpty();
    }

    public static void restoreBuiltIns(final AppSettings settings) {
        settings.setString(REMOVED_PALETTES, "");
    }

    /** Removes a palette from the list. Built-in ones can be brought back with {@link #restoreBuiltIns}. */
    public static void remove(final AppSettings settings, final Preset preset) {
        if (preset.isCustom()) {
            deleteCustom(settings, preset);
            return;
        }
        final List<String> removed = removedBuiltIns(settings);
        removed.remove("");
        removed.add(preset.key);
        settings.setString(REMOVED_PALETTES, TextUtils.join(",", removed));
    }

    // Palettes the user saved: one per line, "name<TAB>accent<TAB>secondary<TAB>syntax<TAB>secondary syntax" with the colors as
    // numbers. Palettes saved by R1.0 have no secondary syntax color and get a copy of the first one
    private static final String CUSTOM_PALETTES = "custom_color_palettes";

    private static List<Preset> customPresets(final AppSettings settings) {
        final List<Preset> presets = new ArrayList<>();
        for (final String line : settings.getString(CUSTOM_PALETTES, "").split("\n")) {
            final String[] parts = line.split("\t");
            if (parts.length != 4 && parts.length != 5) {
                continue;
            }
            try {
                final int syntax = Integer.parseInt(parts[3]);
                presets.add(new Preset(0, parts[0], Integer.parseInt(parts[1]), Integer.parseInt(parts[2]), syntax,
                        parts.length == 5 ? Integer.parseInt(parts[4]) : syntax));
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
                        .append(preset.secondary).append('\t').append(preset.syntax).append('\t')
                        .append(preset.syntaxLight).append('\n');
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
        final boolean own = settings.getBool(R.string.pref_key__syntax_color_custom, false);
        custom.add(new Preset(0, clean, chosenAccent(settings), chosenSecondary(settings),
                own ? syntaxFor(settings, false) : 0, own ? syntaxFor(settings, true) : 0));
        saveCustomPresets(settings, custom);
    }

    private static void deleteCustom(final AppSettings settings, final Preset preset) {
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
        return chosen(settings, R.string.pref_key__accent_color_v2, DEFAULT_PRESET.accent);
    }

    public static int chosenSecondary(final AppSettings settings) {
        return chosen(settings, R.string.pref_key__secondary_accent_color_v2, DEFAULT_PRESET.secondary);
    }

    /**
     * The separate syntax color picked for the dark or the light theme, 0 if none. The light theme
     * uses the first one as long as no secondary syntax color has been picked.
     */
    private static int syntaxFor(final AppSettings settings, final boolean light) {
        final int first = chosen(settings, R.string.pref_key__syntax_color, 0);
        return light ? chosen(settings, R.string.pref_key__syntax_color_light, first) : first;
    }

    /** The separate syntax color to use right now, 0 if it is off or none has been picked. */
    private static int ownSyntaxColor(final AppSettings settings) {
        if (!settings.getBool(R.string.pref_key__syntax_color_custom, false)) {
            return 0;
        }
        return syntaxFor(settings, !GsContextUtils.instance.isDarkModeEnabled(settings.getContext()));
    }

    /** What a syntax color picker shows before a color has been picked in it. */
    public static int shownSyntaxColor(final AppSettings settings, final boolean light) {
        final int picked = syntaxFor(settings, light);
        return picked != 0 ? picked : highlightColor(settings);
    }

    private static final String DEFAULTS_APPLIED = "remarkor_default_colors_applied";

    /** Runs on every start. The first time, if no colors have been chosen yet, it saves the default palette. */
    public static void applyDefaultsOnFirstRun(final AppSettings settings) {
        if (settings.getBool(DEFAULTS_APPLIED, false)) {
            return;
        }
        settings.setBool(DEFAULTS_APPLIED, true);
        if (settings.getInt(R.string.pref_key__accent_color_v2, 0) == 0) {
            DEFAULT_PRESET.applyTo(settings);
        }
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
        final int own = isMaterialYou(settings) ? 0 : ownSyntaxColor(settings);
        if (own != 0) {
            return own;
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
        // A highlight which is nearly the color of the page would not be seen (white in One Bit)
        final int background = 0xFF000000 | settings.getEditorBackgroundColor();
        final int shown = ColorUtils.calculateContrast(color, background) < 1.1
                ? ColorUtils.blendARGB(background, Color.BLACK, 0.2f) : color;
        return new int[]{shown, ColorUtils.blendARGB(shown, Color.BLACK, 0.2f)};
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
