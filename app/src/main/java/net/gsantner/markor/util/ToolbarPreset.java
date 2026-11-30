// Added for ReMarkor
package net.gsantner.markor.util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * One named editor toolbar layout: which tools are on and in which order.
 * Tools are identified by their action key, like "abid_common_time". A preset can hold tools
 * of every file type, a file type only uses the ones it has.
 */
public final class ToolbarPreset {
    public final String id;
    public String name;
    public final List<String> order = new ArrayList<>();
    public final Set<String> disabled = new LinkedHashSet<>();

    public ToolbarPreset(final String id, final String name) {
        this.id = id;
        this.name = name;
    }

    /**
     * The tools to show for a file type, in order.
     * Tools the file type does not have are skipped. Tools the preset does not know about
     * (added to the app later) are shown at the end.
     */
    public List<String> keysFor(final Collection<String> available) {
        final List<String> keys = new ArrayList<>();
        for (final String key : order) {
            if (available.contains(key) && !disabled.contains(key) && !keys.contains(key)) {
                keys.add(key);
            }
        }
        for (final String key : new TreeSet<>(available)) {
            if (!order.contains(key) && !disabled.contains(key)) {
                keys.add(key);
            }
        }
        return keys;
    }
}
