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
        public final String[] images = {"", "", "", ""}; // In the order of ReMarkorBackgroundRules
        public final int[] dims = new int[4];
        public boolean turn = false;
        // Brightness of the header and toolbar over the picture, in the dark and light theme
        public int barsDark = 0;
        public int barsLight = 0;

        public boolean isImageMissing() {
            for (final String image : images) {
                if (!image.isEmpty() && !new File(image).isFile()) {
                    return true;
                }
            }
            return false;
        }

        /** The first picture there is, "" if none */
        public String firstImage() {
            for (final String image : images) {
                if (!image.isEmpty()) {
                    return image;
                }
            }
            return "";
        }
    }

    // Saved names of the four pictures; their brightness has "_dim" added
    private static final String[] KEYS = {"dark_portrait", "light_portrait", "dark_landscape", "light_landscape"};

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
                // Sets saved by the first test build had one main, dark and horizontal picture and one dim
                final String[] old = {json.optString("dark"), json.optString("main"), "", json.optString("wide")};
                for (int k = 0; k < KEYS.length; k++) {
                    set.images[k] = json.optString(KEYS[k], old[k]);
                    set.dims[k] = json.optInt(KEYS[k] + "_dim", json.optInt("dim"));
                }
                set.turn = json.optBoolean("turn");
                set.barsDark = json.optInt("bars_dark", json.optInt("bars"));
                set.barsLight = json.optInt("bars_light", json.optInt("bars"));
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
                final JSONObject json = new JSONObject()
                        .put("id", set.id).put("name", set.name).put("turn", set.turn)
                        .put("bars_dark", set.barsDark).put("bars_light", set.barsLight);
                for (int k = 0; k < KEYS.length; k++) {
                    json.put(KEYS[k], set.images[k]).put(KEYS[k] + "_dim", set.dims[k]);
                }
                array.put(json);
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
