// Added for ReMarkor
package net.gsantner.markor.util;

import android.content.Context;
import android.text.TextUtils;

import net.gsantner.markor.R;
import net.gsantner.markor.model.AppSettings;
import net.gsantner.opoc.util.GsFileUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * The bookmarks of Quick access: files and folders saved in an order the user chooses, next to the
 * recently opened files the app already keeps.
 * <p>
 * Bookmarks are kept in the normal app settings (so they are part of a settings backup). They are
 * separate from the favourites. Turning Quick access off only hides it, the bookmarks stay.
 */
public final class ReMarkorBookmarks {
    private static final String LIST = "quick_access_bookmarks";
    private static final int DEFAULT_RECENT_COUNT = 3;

    private final AppSettings _settings;

    private ReMarkorBookmarks(final AppSettings settings) {
        _settings = settings;
    }

    public static ReMarkorBookmarks get(final Context context) {
        return new ReMarkorBookmarks(AppSettings.get(context));
    }

    public static ReMarkorBookmarks of(final AppSettings settings) {
        return new ReMarkorBookmarks(settings);
    }

    /** The main switch. Off hides the button and every bookmark menu entry, nothing is deleted. */
    public boolean isEnabled() {
        return _settings.getBool(R.string.pref_key__quick_access_enabled, true);
    }

    /** Whether holding the button opens the last opened file right away. */
    public boolean doesLongPressOpenLast() {
        return _settings.getBool(R.string.pref_key__quick_access_long_press, true);
    }

    /** How many recently opened files the list shows. 0 means none. */
    public int recentCount() {
        try {
            final String stored = _settings.getString(R.string.pref_key__quick_access_recent_count, String.valueOf(DEFAULT_RECENT_COUNT));
            return Math.max(0, Integer.parseInt(stored));
        } catch (NumberFormatException e) {
            return DEFAULT_RECENT_COUNT;
        }
    }

    /** The bookmarks in the saved order. Files that are gone stay listed, so the person can see and remove them. */
    public List<File> all() {
        final List<File> files = new ArrayList<>();
        for (final String path : _settings.getStringList(LIST)) {
            if (!TextUtils.isEmpty(path)) {
                files.add(new File(path));
            }
        }
        return files;
    }

    public boolean contains(final File file) {
        return file != null && _settings.getStringList(LIST).contains(GsFileUtils.getPath(file));
    }

    /** Adds to the end of the list. What is already bookmarked is skipped. */
    public void add(final Collection<File> files) {
        final List<String> paths = _settings.getStringList(LIST);
        for (final File file : files) {
            final String path = GsFileUtils.getPath(file);
            if (!paths.contains(path)) {
                paths.add(path);
            }
        }
        _settings.setStringList(LIST, paths);
    }

    public void remove(final Collection<File> files) {
        final List<String> paths = _settings.getStringList(LIST);
        for (final File file : files) {
            paths.remove(GsFileUtils.getPath(file));
        }
        _settings.setStringList(LIST, paths);
    }

    /** Swaps a bookmark for another file or folder (one that was renamed or moved) and keeps its place in the list. */
    public void replace(final File oldFile, final File newFile) {
        final List<String> paths = _settings.getStringList(LIST);
        final String oldPath = GsFileUtils.getPath(oldFile);
        final String newPath = GsFileUtils.getPath(newFile);
        final int index = paths.indexOf(oldPath);
        if (index < 0) {
            return;
        }
        if (paths.contains(newPath)) {
            paths.remove(index); // Already bookmarked, so just drop the old entry
        } else {
            paths.set(index, newPath);
        }
        _settings.setStringList(LIST, paths);
    }

    /** A file or folder was renamed or moved: bookmarks of it, and of what is inside, go with it */
    public void moved(final String from, final String to) {
        final List<String> paths = new ArrayList<>();
        boolean changed = false;
        for (final String path : _settings.getStringList(LIST)) {
            final String target = ReMarkorPaths.moved(path, from, to);
            changed |= target != null;
            final String now = target != null ? target : path;
            if (!paths.contains(now)) {
                paths.add(now);
            }
        }
        if (changed) {
            _settings.setStringList(LIST, paths);
        }
    }

    /** Saves the bookmarks in the given order, after they were reordered. */
    public void setOrder(final List<File> files) {
        final List<String> paths = new ArrayList<>();
        for (final File file : files) {
            paths.add(GsFileUtils.getPath(file));
        }
        _settings.setStringList(LIST, paths);
    }

    /** The most recently opened files, newest first, as many as the settings ask for. */
    public List<File> recent() {
        final List<File> files = new ArrayList<>();
        final int count = recentCount();
        for (final String path : _settings.getRecentDocuments()) {
            if (files.size() >= count) {
                break;
            }
            files.add(new File(path));
        }
        return files;
    }

    /** The file opened last, or null if there is none. */
    public File lastOpened() {
        final List<String> recent = _settings.getRecentDocuments();
        return recent.isEmpty() ? null : new File(recent.get(0));
    }
}
