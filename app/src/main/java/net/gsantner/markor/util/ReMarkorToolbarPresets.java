// Added for ReMarkor
package net.gsantner.markor.util;

import android.app.Activity;
import android.content.Context;
import android.content.res.Resources;
import android.text.TextUtils;

import androidx.appcompat.app.AlertDialog;

import net.gsantner.markor.R;
import net.gsantner.markor.format.ActionButtonBase;
import net.gsantner.markor.model.AppSettings;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Saved editor toolbar presets, and which one a file type uses.
 * <p>
 * Everything is kept in the normal app settings (so it is part of a settings backup).
 * The toolbar settings of each file type are never touched: with the presets switched off
 * for a file type, or the preset "Off" chosen, a file type uses its own settings as before.
 */
public final class ReMarkorToolbarPresets {
    private static final String IDS = "toolbar_presets_ids";
    private static final String NAME = "toolbar_preset_name_";
    private static final String ORDER = "toolbar_preset_order_";
    private static final String DISABLED = "toolbar_preset_disabled_";
    private static final String OFF = "toolbar_preset_off_"; // The preset is switched off in the list of presets
    private static final String SELECTED = "toolbar_preset_selected";
    private static final String USE = "toolbar_presets_use_"; // + format key, also used in the settings XML

    private final AppSettings _settings;
    private final Context _context; // Has the language of the app, for the names of the default presets

    private ReMarkorToolbarPresets(final Context context) {
        _context = context;
        _settings = AppSettings.get(context);
    }

    public static ReMarkorToolbarPresets get(final Context context) {
        return new ReMarkorToolbarPresets(context);
    }

    /** The main switch. Off means the original toolbar behavior, with no presets anywhere. */
    public boolean isEnabled() {
        return _settings.getBool(R.string.pref_key__toolbar_presets_enabled, true);
    }

    private boolean isRemembered() {
        return _settings.getBool(R.string.pref_key__toolbar_presets_remember, false);
    }

    /** Whether the preset choice of this file type matters at all. */
    public boolean isAvailableFor(final String formatKey) {
        return isEnabled() && _settings.getBool(USE + formatKey, true);
    }

    public List<ToolbarPreset> all() {
        final List<ToolbarPreset> presets = new ArrayList<>();
        for (final String id : split(_settings.getString(IDS, ""))) {
            final ToolbarPreset preset = byId(id);
            if (preset != null) {
                presets.add(preset);
            }
        }
        return presets;
    }

    /** Only the presets that are switched on, the ones the toolbar picker offers. */
    public List<ToolbarPreset> allOn() {
        final List<ToolbarPreset> presets = new ArrayList<>();
        for (final ToolbarPreset preset : all()) {
            if (isOn(preset.id)) {
                presets.add(preset);
            }
        }
        return presets;
    }

    public boolean isOn(final String id) {
        return !_settings.getBool(OFF + id, false);
    }

    /** A preset that is switched off is hidden from the picker, never deleted. */
    public void setOn(final String id, final boolean on) {
        _settings.setBool(OFF + id, !on);
    }

    /** Saves the order of the presets in the list, by id. */
    public void setListOrder(final List<String> ids) {
        _settings.setString(IDS, TextUtils.join(",", ids));
    }

    public ToolbarPreset byId(final String id) {
        if (TextUtils.isEmpty(id)) {
            return null;
        }
        final String name = _settings.getString(NAME + id, null);
        if (name == null) {
            return null;
        }
        final ToolbarPreset preset = new ToolbarPreset(id, ReMarkorDefaultPresets.shownName(_context, name));
        preset.order.addAll(split(_settings.getString(ORDER + id, "")));
        preset.disabled.addAll(split(_settings.getString(DISABLED + id, "")));
        return preset;
    }

    public ToolbarPreset create(final String name, final Collection<String> order, final Collection<String> disabled) {
        final List<String> ids = split(_settings.getString(IDS, ""));
        String id;
        long n = System.currentTimeMillis();
        do {
            id = "p" + Long.toString(n++, 36);
        } while (ids.contains(id));
        ids.add(id);
        _settings.setString(IDS, TextUtils.join(",", ids));

        final ToolbarPreset preset = new ToolbarPreset(id, name);
        preset.order.addAll(order);
        preset.disabled.addAll(disabled);
        save(preset);
        return preset;
    }

    public void save(final ToolbarPreset preset) {
        _settings.setString(NAME + preset.id, ReMarkorDefaultPresets.savedName(_context, preset.name));
        _settings.setString(ORDER + preset.id, TextUtils.join(",", preset.order));
        _settings.setString(DISABLED + preset.id, TextUtils.join(",", preset.disabled));
    }

    public void delete(final String id) {
        final List<String> ids = split(_settings.getString(IDS, ""));
        ids.remove(id);
        _settings.setString(IDS, TextUtils.join(",", ids));
        _settings.setString(NAME + id, null);
        _settings.setString(ORDER + id, null);
        _settings.setString(DISABLED + id, null);
        _settings.getDefaultPreferences().edit().remove(OFF + id).apply();
        // Whoever used it is back on "Off"
        if (id.equals(_settings.getString(SELECTED, ""))) {
            _settings.setString(SELECTED, "");
        }
        // Every file type that remembers its own choice. Found by name, so a new file type needs nothing added here
        for (final String key : new ArrayList<>(_settings.getDefaultPreferences().getAll().keySet())) {
            if (key.startsWith(SELECTED + "_") && id.equals(_settings.getString(key, null))) {
                _settings.setString(key, "");
            }
        }
    }

    /** Id of the preset a file type uses, empty for Off. */
    public String selectedId(final String formatKey) {
        if (isRemembered()) {
            final String own = _settings.getString(SELECTED + "_" + formatKey, null);
            if (own != null) {
                return own;
            }
        }
        return _settings.getString(SELECTED, "");
    }

    public void select(final String formatKey, final String idOrEmpty) {
        if (isRemembered()) {
            _settings.setString(SELECTED + "_" + formatKey, idOrEmpty);
        } else {
            _settings.setString(SELECTED, idOrEmpty);
        }
    }

    /** The preset to use for a file type, or null to use the settings of that file type. */
    public ToolbarPreset active(final String formatKey) {
        if (!isAvailableFor(formatKey)) {
            return null;
        }
        final String id = selectedId(formatKey);
        return !TextUtils.isEmpty(id) && isOn(id) ? byId(id) : null; // A preset switched off counts as Off
    }

    /**
     * Asks what the toolbar of a file type should be: off, the own toolbar of the file type,
     * or one of the presets.
     *
     * @param onChanged called after a choice was made
     */
    public static void showPicker(final Activity activity, final String formatKey, final Runnable onChanged) {
        final AppSettings settings = AppSettings.get(activity);
        final ReMarkorToolbarPresets presets = get(activity);
        if (presets.all().isEmpty()) {
            // Nobody opened the preset editor yet, which would have added them
            ReMarkorDefaultPresets.addMissing(activity, presets);
        }
        final List<ToolbarPreset> all = presets.allOn();
        final String selected = presets.selectedId(formatKey);
        final String[] names = new String[all.size() + 2];
        names[0] = activity.getString(R.string.toolbar_off);
        names[1] = activity.getString(R.string.toolbar_preset_off);
        int checked = settings.isToolbarHidden() ? 0 : 1;
        for (int i = 0; i < all.size(); i++) {
            names[i + 2] = all.get(i).name;
            if (!settings.isToolbarHidden() && all.get(i).id.equals(selected)) {
                checked = i + 2;
            }
        }
        new AlertDialog.Builder(activity)
                .setTitle(R.string.toolbar)
                .setSingleChoiceItems(names, checked, (dialog, which) -> {
                    settings.setToolbarHidden(which == 0);
                    if (which > 0) {
                        presets.select(formatKey, which == 1 ? "" : all.get(which - 2).id);
                    }
                    dialog.dismiss();
                    activity.invalidateOptionsMenu();
                    onChanged.run();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    /** For the shortcut: hidden, own toolbar, each preset, hidden again. @return what it is now */
    public static String next(final Context context, final String formatKey) {
        final AppSettings settings = AppSettings.get(context);
        final ReMarkorToolbarPresets presets = get(context);
        if (presets.all().isEmpty()) {
            ReMarkorDefaultPresets.addMissing(context, presets);
        }
        final List<ToolbarPreset> all = presets.allOn();
        final String selected = presets.selectedId(formatKey);
        int current = settings.isToolbarHidden() ? 0 : 1;
        for (int i = 0; i < all.size() && current == 1; i++) {
            if (all.get(i).id.equals(selected)) {
                current = i + 2;
            }
        }
        final int next = (current + 1) % (all.size() + 2);
        settings.setToolbarHidden(next == 0);
        if (next > 0) {
            presets.select(formatKey, next == 1 ? "" : all.get(next - 2).id);
        }
        return next == 0 ? context.getString(R.string.toolbar_off)
                : next == 1 ? context.getString(R.string.toolbar_preset_off) : all.get(next - 2).name;
    }

    /**
     * What makes a tool the same tool in every file type: its icon and its name. The action key is no help,
     * Bold has one in Markdown, another in Org-mode and so on. Names (not numbers) are used, they stay the same between versions.
     */
    public static String signature(final Context context, final ActionButtonBase.ActionItem item) {
        return entryName(context, item.iconId) + "|" + entryName(context, item.stringId);
    }

    /** Action key to signature, for the tools of one file type. */
    public static Map<String, String> signatures(final Context context, final Map<String, ActionButtonBase.ActionItem> tools) {
        final Map<String, String> signatures = new LinkedHashMap<>();
        for (final Map.Entry<String, ActionButtonBase.ActionItem> tool : tools.entrySet()) {
            signatures.put(tool.getKey(), signature(context, tool.getValue()));
        }
        return signatures;
    }

    private static String entryName(final Context context, final int resId) {
        try {
            return context.getResources().getResourceEntryName(resId);
        } catch (Resources.NotFoundException e) {
            return String.valueOf(resId);
        }
    }

    private static List<String> split(final String joined) {
        final List<String> parts = new ArrayList<>();
        if (joined != null) {
            for (final String part : joined.split(",")) {
                if (!part.isEmpty()) {
                    parts.add(part);
                }
            }
        }
        return parts;
    }
}
