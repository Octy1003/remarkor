// Added for ReMarkor
package net.gsantner.markor.util;

import net.gsantner.markor.model.AppSettings;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/** The background sets and which one a file has. Pictures are read from where they are. */
public final class ReMarkorBackgrounds {
    /** A file's choice: the default set. Anything else is NONE or the id of a set */
    public static final String DEFAULT = "";
    public static final String NONE = "none";

    public static final class Set {
        public String id = String.valueOf(System.currentTimeMillis());
        public String name = "";
        public String main = "";
        public String dark = "";
        public String wide = "";
        public int dim = 0;
        public boolean turn = false;

        public boolean isImageMissing() {
            return !new File(main).isFile()
                    || (!dark.isEmpty() && !new File(dark).isFile())
                    || (!wide.isEmpty() && !new File(wide).isFile());
        }
    }

    private ReMarkorBackgrounds() {
    }

    public static List<Set> load(final AppSettings settings) {
        final List<Set> sets = new ArrayList<>();
        try {
            final JSONArray array = new JSONArray(settings.getBackgroundSets());
            for (int i = 0; i < array.length(); i++) {
                final JSONObject json = array.getJSONObject(i);
                final Set set = new Set();
                set.id = json.getString("id");
                set.name = json.optString("name");
                set.main = json.optString("main");
                set.dark = json.optString("dark");
                set.wide = json.optString("wide");
                set.dim = json.optInt("dim");
                set.turn = json.optBoolean("turn");
                sets.add(set);
            }
        } catch (JSONException ignored) {
            // Nothing saved yet, or unreadable: no sets
        }
        return sets;
    }

    public static void save(final AppSettings settings, final List<Set> sets) {
        final JSONArray array = new JSONArray();
        try {
            for (final Set set : sets) {
                array.put(new JSONObject()
                        .put("id", set.id).put("name", set.name).put("main", set.main)
                        .put("dark", set.dark).put("wide", set.wide)
                        .put("dim", set.dim).put("turn", set.turn));
            }
        } catch (JSONException e) {
            return; // Cannot happen with these values; keep what was saved
        }
        settings.setBackgroundSets(array.toString());
    }

    public static Set byId(final List<Set> sets, final String id) {
        for (final Set set : sets) {
            if (set.id.equals(id)) {
                return set;
            }
        }
        return null;
    }

    /** What a file shows, or null for the plain background */
    public static Set forFile(final AppSettings settings, final String path) {
        if (!settings.isBackgroundsEnabled()) {
            return null;
        }
        final String choice = settings.getDocumentBackground(path);
        if (NONE.equals(choice)) {
            return null;
        }
        final List<Set> sets = load(settings);
        final Set own = byId(sets, choice);
        // A set that was deleted falls back to the default
        return own != null ? own : byId(sets, settings.getDefaultBackground());
    }
}
