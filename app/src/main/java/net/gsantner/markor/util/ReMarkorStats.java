// Added for ReMarkor
package net.gsantner.markor.util;

import android.content.Context;
import android.os.SystemClock;
import android.util.Log;

import net.gsantner.opoc.util.GsFileUtils;
import net.gsantner.opoc.wrapper.GsCallback;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Keeps the statistics in a file only this app can read. Only file paths and numbers, no text.
 */
public final class ReMarkorStats {
    private static final String FILE = "remarkor-statistics.json";
    private static final ExecutorService SAVER = Executors.newSingleThreadExecutor();

    private static ReMarkorStats _instance;

    /** When the user last did something, in SystemClock.elapsedRealtime */
    private static volatile long _lastInput;

    private final File _file;
    private final ReMarkorStatsData _data = new ReMarkorStatsData();
    private boolean _changed;

    public static synchronized ReMarkorStats get(final Context context) {
        if (_instance == null) {
            _instance = new ReMarkorStats(new File(context.getApplicationContext().getFilesDir(), FILE));
        }
        return _instance;
    }

    public static void userDidSomething() {
        _lastInput = SystemClock.elapsedRealtime();
    }

    public static long lastInput() {
        return _lastInput;
    }

    private static String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(new Date());
    }

    private ReMarkorStats(final File file) {
        _file = file;
        load();
    }

    public synchronized void addTime(final String path, final boolean viewing, final long ms) {
        if (ms > 0) {
            _data.add(today(), path, viewing ? ReMarkorStatsData.VIEW_MS : ReMarkorStatsData.EDIT_MS, ms);
            _changed = true;
        }
    }

    public synchronized void addChange(final String path, final CharSequence before, final CharSequence after,
                                       final boolean tool, final boolean pasted) {
        if (tool) {
            _data.toolChange(today(), path, before, after);
        } else {
            _data.change(today(), path, before, after, pasted);
        }
        _changed = true;
    }

    public synchronized void moved(final File from, final File to) {
        if (_data.move(GsFileUtils.getPath(from), GsFileUtils.getPath(to))) {
            _changed = true;
            save();
        }
    }

    /** Every file with any numbers, a category or a color */
    public synchronized java.util.Set<String> paths() {
        final java.util.Set<String> paths = new java.util.LinkedHashSet<>();
        for (final Map<String, long[]> files : _data.days.values()) {
            paths.addAll(files.keySet());
        }
        paths.addAll(_data.categoryOf.keySet());
        paths.addAll(_data.colorOf.keySet());
        return paths;
    }

    /** A copy of everything, to show it without holding up the counting */
    public synchronized ReMarkorStatsData snapshot() {
        final ReMarkorStatsData copy = new ReMarkorStatsData();
        copy.restore(_data, true);
        return copy;
    }

    /** Categories or colors: change them in here */
    public synchronized void edit(final GsCallback.a1<ReMarkorStatsData> change) {
        change.callback(_data);
        _changed = true;
        save();
    }

    public synchronized long typedCharacters() {
        long typed = 0;
        for (final Map<String, long[]> files : _data.days.values()) {
            for (final long[] numbers : files.values()) {
                typed += numbers[ReMarkorStatsData.TYPED];
            }
        }
        return typed;
    }

    /** Kept with the day it happened first */
    public synchronized void unlock(final String achievement) {
        if (!_data.achievements.containsKey(achievement)) {
            _data.achievements.put(achievement, today());
            _changed = true;
            save();
        }
    }

    public synchronized void deleteAll() {
        _data.days.clear();
        // Earned ones stay. Those for trying things out can be tried again
        for (final Iterator<String> i = _data.achievements.keySet().iterator(); i.hasNext(); ) {
            if (i.next().startsWith("test_")) {
                i.remove();
            }
        }
        _changed = true;
        save();
    }

    /** Writes the file, off the main thread */
    public void save() {
        SAVER.execute(this::write);
    }

    /** A copy in a file of the user's choice */
    public boolean saveCopy(final File file) {
        try {
            final String json;
            synchronized (this) {
                json = toJson(_data);
            }
            writeFile(file, json);
            return true;
        } catch (IOException | JSONException e) {
            Log.w(ReMarkorStats.class.getName(), e);
            return false;
        }
    }

    /** The statistics in a saved copy, or null if the file is something else */
    public static ReMarkorStatsData readCopy(final File file) {
        try {
            final ReMarkorStatsData data = fromJson(readFile(file));
            for (final String day : data.days.keySet()) {
                if (!ReMarkorStatsData.isDay(day)) {
                    return null; // Changed by hand or damaged, the statistics screen could not show it
                }
            }
            return data;
        } catch (IOException | JSONException e) {
            Log.w(ReMarkorStats.class.getName(), e);
            return null;
        }
    }

    public synchronized void restore(final ReMarkorStatsData copy, final boolean replace) {
        _data.restore(copy, replace);
        _changed = true;
        save();
    }

    private void write() {
        final String json;
        synchronized (this) {
            if (!_changed) {
                return;
            }
            _changed = false;
            try {
                json = toJson(_data);
            } catch (JSONException e) {
                Log.w(ReMarkorStats.class.getName(), e);
                return;
            }
        }
        // Written beside it first, so a crash half way cannot damage the history
        final File part = new File(_file.getPath() + ".part");
        try {
            writeFile(part, json);
        } catch (IOException e) {
            Log.w(ReMarkorStats.class.getName(), e);
            return;
        }
        if (!part.renameTo(_file)) {
            Log.w(ReMarkorStats.class.getName(), "Could not save the statistics");
        }
    }

    private void load() {
        if (!_file.isFile()) {
            return;
        }
        try {
            _data.restore(fromJson(readFile(_file)), true);
        } catch (IOException | JSONException e) {
            Log.w(ReMarkorStats.class.getName(), e);
            // Kept aside instead of being written over
            _file.renameTo(new File(_file.getPath() + ".unreadable"));
        }
    }

    private static String toJson(final ReMarkorStatsData data) throws JSONException {
        final JSONObject days = new JSONObject();
        for (final Map.Entry<String, Map<String, long[]>> day : data.days.entrySet()) {
            final JSONObject files = new JSONObject();
            for (final Map.Entry<String, long[]> file : day.getValue().entrySet()) {
                final JSONObject numbers = new JSONObject();
                for (int i = 0; i < ReMarkorStatsData.NAMES.length; i++) {
                    if (file.getValue()[i] != 0) {
                        numbers.put(ReMarkorStatsData.NAMES[i], file.getValue()[i]);
                    }
                }
                files.put(file.getKey(), numbers);
            }
            days.put(day.getKey(), files);
        }
        final JSONObject categories = new JSONObject();
        final JSONArray order = new JSONArray(); // JSON objects do not keep their order
        for (final Map.Entry<String, Integer> category : data.categories.entrySet()) {
            categories.put(category.getKey(), category.getValue().intValue());
            order.put(category.getKey());
        }
        return new JSONObject().put("days", days)
                .put("categories", categories)
                .put("category_order", order)
                .put("category_of", new JSONObject(data.categoryOf))
                .put("color_of", new JSONObject(data.colorOf))
                .put("achievements", new JSONObject(data.achievements))
                .toString();
    }

    private static ReMarkorStatsData fromJson(final String json) throws JSONException {
        final ReMarkorStatsData data = new ReMarkorStatsData();
        final JSONObject root = new JSONObject(json);
        final JSONObject days = root.getJSONObject("days");
        final JSONObject categories = root.optJSONObject("categories");
        final JSONArray order = root.optJSONArray("category_order");
        for (int i = 0; categories != null && order != null && i < order.length(); i++) {
            data.categories.put(order.getString(i), categories.optInt(order.getString(i)));
        }
        final JSONObject categoryOf = root.optJSONObject("category_of");
        for (final Iterator<String> f = categoryOf == null ? null : categoryOf.keys(); f != null && f.hasNext(); ) {
            final String path = f.next();
            data.categoryOf.put(path, categoryOf.getString(path));
        }
        final JSONObject colorOf = root.optJSONObject("color_of");
        for (final Iterator<String> f = colorOf == null ? null : colorOf.keys(); f != null && f.hasNext(); ) {
            final String path = f.next();
            data.colorOf.put(path, colorOf.getInt(path));
        }
        final JSONObject achievements = root.optJSONObject("achievements");
        for (final Iterator<String> a = achievements == null ? null : achievements.keys(); a != null && a.hasNext(); ) {
            final String id = a.next();
            final String day = achievements.getString(id);
            if (ReMarkorStatsData.isDay(day)) {
                data.achievements.put(id, day);
            }
        }
        for (final Iterator<String> d = days.keys(); d.hasNext(); ) {
            final String day = d.next();
            final JSONObject files = days.getJSONObject(day);
            for (final Iterator<String> f = files.keys(); f.hasNext(); ) {
                final String path = f.next();
                final JSONObject numbers = files.getJSONObject(path);
                for (int i = 0; i < ReMarkorStatsData.NAMES.length; i++) {
                    data.add(day, path, i, numbers.optLong(ReMarkorStatsData.NAMES[i]));
                }
            }
        }
        return data;
    }

    private static void writeFile(final File file, final String text) throws IOException {
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(text.getBytes(StandardCharsets.UTF_8));
            out.getFD().sync();
        }
    }

    private static String readFile(final File file) throws IOException {
        // Also guards against picking some huge file by mistake
        if (file.length() > 20_000_000) {
            throw new IOException("Too large");
        }
        try (FileInputStream in = new FileInputStream(file)) {
            final byte[] bytes = new byte[(int) file.length()];
            int read = 0;
            while (read < bytes.length) {
                final int n = in.read(bytes, read, bytes.length - read);
                if (n < 0) {
                    break;
                }
                read += n;
            }
            return new String(bytes, 0, read, StandardCharsets.UTF_8);
        }
    }
}
