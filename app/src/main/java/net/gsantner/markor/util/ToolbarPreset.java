// Added for ReMarkor
package net.gsantner.markor.util;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * One named editor toolbar layout: which tools are on and in which order.
 * Tools are identified by a signature (the icon and name of the tool), see {@link #keysFor(Map)}.
 * A preset can hold tools of every file type, a file type only uses the ones it has.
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
     * <p>
     * A preset lists tools by their signature (icon and name), because the same tool, like Bold, has a
     * different action key in each file type. Tools the file type does not have are skipped.
     * Tools the preset does not know about (added to the app later) are shown at the end.
     *
     * @param signatureByKey the tools of the file type: action key to signature
     * @return the action keys to show
     */
    public List<String> keysFor(final Map<String, String> signatureByKey) {
        final List<String> keys = new ArrayList<>();
        final Set<String> done = new HashSet<>();
        final Set<String> sortedKeys = new TreeSet<>(signatureByKey.keySet());
        for (final String signature : order) {
            if (disabled.contains(signature) || !done.add(signature)) {
                continue;
            }
            for (final String key : sortedKeys) {
                if (signature.equals(signatureByKey.get(key))) {
                    keys.add(key);
                }
            }
        }
        for (final String key : sortedKeys) {
            final String signature = signatureByKey.get(key);
            if (!order.contains(signature) && !disabled.contains(signature)) {
                keys.add(key);
            }
        }
        return keys;
    }
}
