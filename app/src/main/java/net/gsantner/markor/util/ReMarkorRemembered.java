// Added for ReMarkor
package net.gsantner.markor.util;

import android.content.Context;

import net.gsantner.markor.model.AppSettings;
import net.gsantner.opoc.util.GsFileUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * What the app remembers about files by their path: statistics, favorites, bookmarks and settings
 * of one file. Keeps it with a file that moves, and knows which files have gone missing.
 */
public final class ReMarkorRemembered {
    private ReMarkorRemembered() {
    }

    /** A file or folder now has another path. Everything remembered goes with it */
    public static synchronized void moved(final Context context, final File from, final File to) {
        final String oldPath = GsFileUtils.getPath(from);
        final String newPath = GsFileUtils.getPath(to);
        if (oldPath.isEmpty() || newPath.isEmpty() || oldPath.equals(newPath)) {
            return;
        }
        ReMarkorStats.get(context).moved(from, to);
        moveBackgroundImages(AppSettings.get(context), oldPath, newPath);
        final AppSettings settings = AppSettings.get(context);
        settings.moveRememberedSettings(oldPath, newPath);
        ReMarkorBookmarks.of(settings).moved(oldPath, newPath);

        // What is in the Trash, or not to be asked about, inside a moved folder
        final List<String> trashed = settings.getTrashedPaths();
        if (movePaths(trashed, oldPath, newPath)) {
            settings.setTrashedPaths(trashed);
        }
        final List<String> ignored = settings.getIgnoredMissingPaths();
        // Something is there now, or the file itself was moved: ask again if it goes missing
        boolean changed = ignored.remove(oldPath);
        changed |= ignored.remove(newPath);
        changed |= movePaths(ignored, oldPath, newPath);
        if (changed) {
            settings.setIgnoredMissingPaths(ignored);
        }
    }

    private static void moveBackgroundImages(final AppSettings settings, final String from, final String to) {
        final List<ReMarkorBackgrounds.Set> sets = ReMarkorBackgrounds.load(settings);
        boolean changed = false;
        for (final ReMarkorBackgrounds.Set set : sets) {
            for (int i = 0; i < set.images.length; i++) {
                if (set.images[i].isEmpty()) {
                    continue;
                }
                final String target = ReMarkorPaths.moved(GsFileUtils.getPath(new File(set.images[i])), from, to);
                if (target != null) {
                    set.images[i] = target;
                    changed = true;
                }
            }
        }
        if (changed) {
            ReMarkorBackgrounds.save(settings, sets);
        }
    }

    private static boolean movePaths(final List<String> paths, final String from, final String to) {
        boolean changed = false;
        for (int i = 0; i < paths.size(); i++) {
            final String target = ReMarkorPaths.moved(paths.get(i), from, to);
            if (target != null) {
                paths.set(i, target);
                changed = true;
            }
        }
        return changed;
    }

    /**
     * Files which something is remembered about, but which are not where they were. Without what is
     * in the Trash, and what the user deleted here or does not want to be asked about.
     */
    public static synchronized List<String> missing(final Context context) {
        final AppSettings settings = AppSettings.get(context);
        final Set<String> ignored = new LinkedHashSet<>(settings.getIgnoredMissingPaths());
        // A file which is back is asked about again if it goes missing later
        boolean changed = false;
        for (final String path : new ArrayList<>(ignored)) {
            if (new File(path).exists()) {
                changed |= ignored.remove(path);
            }
        }
        if (changed) {
            settings.setIgnoredMissingPaths(ignored);
        }

        final List<String> trashed = new ArrayList<>();
        for (final String path : settings.getTrashedPaths()) {
            final File file = new File(path);
            if (file.exists()) {
                trashed.add(originalPath(file));
            }
        }

        final List<String> missing = new ArrayList<>();
        for (final String path : known(context)) {
            final File file = new File(path);
            if (file.isAbsolute() && !file.exists() && !ReMarkorTrashNames.isInTrash(file)
                    && !ignored.contains(path) && !ReMarkorPaths.isWithinAny(path, trashed)) {
                missing.add(path);
            }
        }
        Collections.sort(missing, String.CASE_INSENSITIVE_ORDER);
        return missing;
    }

    private static Set<String> known(final Context context) {
        final Set<String> known = new LinkedHashSet<>(ReMarkorStats.get(context).paths());
        known.addAll(AppSettings.get(context).getPathsWithOwnSettings());
        for (final ReMarkorBackgrounds.Set set : ReMarkorBackgrounds.load(AppSettings.get(context))) {
            for (final String image : set.images) {
                if (!image.isEmpty()) {
                    known.add(GsFileUtils.getPath(new File(image)));
                }
            }
        }
        return known;
    }

    /**
     * Stop listing these files, and those which were in these folders. Nothing remembered is
     * deleted. Where there is a file at the path again, nothing is done.
     */
    public static synchronized void ignore(final Context context, final Collection<File> files) {
        final List<String> gone = new ArrayList<>();
        for (final File file : files) {
            gone.add(originalPath(file));
        }
        final AppSettings settings = AppSettings.get(context);
        final Set<String> ignored = new LinkedHashSet<>(settings.getIgnoredMissingPaths());
        for (final String path : known(context)) {
            if (ReMarkorPaths.isWithinAny(path, gone) && !new File(path).exists()) {
                ignored.add(path);
            }
        }
        settings.setIgnoredMissingPaths(ignored);
    }

    // The path a trashed file had before
    private static String originalPath(final File file) {
        final File original = new File(file.getParentFile(), ReMarkorTrashNames.originalName(file.getName()));
        return GsFileUtils.getPath(original);
    }
}
