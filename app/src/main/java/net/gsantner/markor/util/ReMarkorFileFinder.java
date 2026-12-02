// Added for ReMarkor
package net.gsantner.markor.util;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Looks for the new place of a file or folder that was renamed or moved. */
public final class ReMarkorFileFinder {
    private static final int MAX_DEPTH = 6;
    private static final int MAX_VISITED = 20000;
    private static final int MAX_RESULTS = 300;

    private ReMarkorFileFinder() {
    }

    /**
     * Files (or folders, if the missing entry has no extension) around the notebook folder and the old
     * parent folder, the most similar names first. Runs on the calling thread, so call it from a background one.
     */
    public static List<File> similarTo(final File missing, final File notebookRoot) {
        final String name = missing.getName().toLowerCase(Locale.ROOT);
        final boolean wantsFolder = !name.contains(".");
        final String extension = name.contains(".") ? name.substring(name.lastIndexOf('.')) : "";
        final String stem = name.contains(".") ? name.substring(0, name.lastIndexOf('.')) : name;

        final List<File> found = new ArrayList<>();
        final int[] visited = {0};
        final File parent = missing.getParentFile();
        if (parent != null && parent.isDirectory()) {
            walk(parent, 0, wantsFolder, extension, found, visited);
        }
        if (notebookRoot != null && notebookRoot.isDirectory()) {
            walk(notebookRoot, 0, wantsFolder, extension, found, visited);
        }

        // Best match first: shared start of the name, then the name containing the other, then newest
        final List<File> unique = new ArrayList<>();
        for (final File file : found) {
            if (!unique.contains(file) && !file.equals(missing)) {
                unique.add(file);
            }
        }
        Collections.sort(unique, (a, b) -> {
            final int byScore = Integer.compare(score(b, stem), score(a, stem));
            return byScore != 0 ? byScore : Long.compare(b.lastModified(), a.lastModified());
        });
        return unique.size() > MAX_RESULTS ? new ArrayList<>(unique.subList(0, MAX_RESULTS)) : unique;
    }

    private static int score(final File file, final String stem) {
        final String name = file.getName().toLowerCase(Locale.ROOT);
        final String other = name.contains(".") ? name.substring(0, name.lastIndexOf('.')) : name;
        int common = 0;
        while (common < stem.length() && common < other.length() && stem.charAt(common) == other.charAt(common)) {
            common++;
        }
        int score = common * 2;
        if (!stem.isEmpty() && (other.contains(stem) || stem.contains(other))) {
            score += 20;
        }
        return score;
    }

    private static void walk(final File dir, final int depth, final boolean wantsFolder, final String extension,
                             final List<File> out, final int[] visited) {
        final File[] children = dir.listFiles();
        if (children == null) {
            return;
        }
        for (final File child : children) {
            if (++visited[0] > MAX_VISITED) {
                return;
            }
            if (child.getName().startsWith(".")) {
                continue; // Hidden folders and files
            }
            if (child.isDirectory()) {
                if (wantsFolder) {
                    out.add(child);
                }
                if (depth < MAX_DEPTH) {
                    walk(child, depth + 1, wantsFolder, extension, out, visited);
                }
            } else if (!wantsFolder && child.getName().toLowerCase(Locale.ROOT).endsWith(extension)) {
                out.add(child);
            }
        }
    }
}
