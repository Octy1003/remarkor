// Added for ReMarkor
package net.gsantner.markor.util;

import android.content.Context;

import androidx.documentfile.provider.DocumentFile;

import net.gsantner.markor.model.AppSettings;
import net.gsantner.opoc.util.GsFileUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import other.writeily.model.WrMarkorSingleton;

/** The Trash. Files are renamed where they are, and their new paths are remembered. */
public final class ReMarkorTrash {
    private static final int MAX_DEPTH = 30;

    private ReMarkorTrash() {
    }

    /**
     * Delete from the file list: to the Trash while it is on, for good when it is off or the
     * file is in the Trash already.
     *
     * @return how many could not be moved to the Trash. Those are left as they were
     */
    public static synchronized int delete(final Context context, final Collection<File> files) {
        final boolean enabled = AppSettings.get(context).isTrashEnabled();
        final List<File> forGood = new ArrayList<>();
        final Set<String> paths = load(context);
        int failed = 0;
        for (final File file : files) {
            if (!enabled || ReMarkorTrashNames.isInTrash(file)) {
                forGood.add(file);
            } else {
                final File target = ReMarkorTrashNames.trashTarget(file);
                if (rename(context, file, target)) {
                    paths.add(target.getAbsolutePath());
                } else {
                    failed++;
                }
            }
        }
        save(context, paths);
        deleteForGood(context, forGood);
        return failed;
    }

    /** For "Overwrite": moves the file in the way to the Trash. @return where it is now, null if that failed */
    public static synchronized File setAside(final Context context, final File file) {
        final File target = ReMarkorTrashNames.trashTarget(file);
        if (!rename(context, file, target)) {
            return null;
        }
        final Set<String> paths = load(context);
        paths.add(target.getAbsolutePath());
        save(context, paths);
        return target;
    }

    public static synchronized void deleteForGood(final Context context, final Collection<File> files) {
        WrMarkorSingleton.getInstance().deleteSelectedItems(files, context);
        final Set<String> paths = load(context);
        for (final File file : files) {
            if (!file.exists()) {
                final String path = file.getAbsolutePath();
                for (final String stored : new ArrayList<>(paths)) {
                    if (stored.equals(path) || stored.startsWith(path + "/")) {
                        paths.remove(stored);
                    }
                }
            }
        }
        save(context, paths);
        // Deleted on purpose, so not "missing"
        final List<File> gone = new ArrayList<>();
        for (final File file : files) {
            if (!file.exists()) {
                gone.add(file);
            }
        }
        ReMarkorRemembered.ignore(context, gone);
    }

    /** Back under the old name, or a numbered one if that is taken. @return how many failed */
    public static synchronized int restore(final Context context, final Collection<File> files) {
        final Set<String> paths = load(context);
        final List<File> folders = new ArrayList<>();
        int failed = 0;
        for (final File file : files) {
            final File folder = file.getParentFile();
            final String name = ReMarkorTrashNames.originalName(file.getName());
            final File target = ReMarkorTrashNames.restoreTarget(folder, name, file.isDirectory());
            if (rename(context, file, target)) {
                paths.remove(file.getAbsolutePath());
                if (target.isDirectory()) {
                    folders.add(target);
                }
            } else {
                failed++;
            }
        }
        // What was trashed inside a restored folder is listed again, also if the folder got a new name
        for (final File folder : folders) {
            scan(folder, 0, paths);
        }
        save(context, paths);
        return failed;
    }

    /** What the Trash lists, newest last. Things inside a trashed folder come back with the folder */
    public static synchronized List<File> list(final Context context) {
        final List<File> files = new ArrayList<>();
        for (final String path : load(context)) {
            final File file = new File(path);
            if (file.exists() && ReMarkorTrashNames.isTrashed(file.getName()) && !ReMarkorTrashNames.hasTrashedParent(file)) {
                files.add(file);
            }
        }
        return files;
    }

    /**
     * Looks through a whole storage for trashed files the list does not know, e.g. after a
     * folder was moved. Takes a while, so not on the main thread.
     *
     * @return how many were added
     */
    public static int find(final Context context, final Collection<File> roots) {
        // The search runs unlocked, the list can be opened meanwhile
        final Set<String> found = new LinkedHashSet<>();
        for (final File root : roots) {
            scan(root, 0, found);
        }
        synchronized (ReMarkorTrash.class) {
            final Set<String> paths = load(context);
            final int before = paths.size();
            paths.addAll(found);
            save(context, paths);
            return paths.size() - before;
        }
    }

    private static void scan(final File dir, final int depth, final Set<String> found) {
        final File[] children = dir.listFiles();
        if (children == null) {
            return;
        }
        for (final File child : children) {
            if (ReMarkorTrashNames.isTrashed(child.getName())) {
                found.add(child.getAbsolutePath());
            } else if (depth < MAX_DEPTH && child.isDirectory() && !GsFileUtils.isSymbolicLink(child)) {
                scan(child, depth + 1, found);
            }
        }
    }

    // SD cards can only be written through Android's document provider
    private static boolean rename(final Context context, final File file, final File target) {
        if (target.exists()) {
            return false;
        }
        final MarkorContextUtils cu = new MarkorContextUtils(context);
        if (cu.isUnderStorageAccessFolder(context, file, file.isDirectory())) {
            final DocumentFile document = cu.getDocumentFile(context, file, file.isDirectory());
            return document != null && document.renameTo(target.getName());
        }
        return file.renameTo(target);
    }

    private static Set<String> load(final Context context) {
        return new LinkedHashSet<>(AppSettings.get(context).getTrashedPaths());
    }

    private static void save(final Context context, final Set<String> paths) {
        AppSettings.get(context).setTrashedPaths(Collections.unmodifiableSet(paths));
    }
}
