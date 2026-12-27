// Added for ReMarkor
package net.gsantner.markor.util;

import android.content.Context;
import android.os.SystemClock;
import android.util.Log;

import net.gsantner.opoc.util.GsFileUtils;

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

    public synchronized void addChange(final String path, final CharSequence before, final CharSequence after, final boolean pasted) {
        _data.change(today(), path, before, after, pasted);
        _changed = true;
    }

    public synchronized void moved(final File from, final File to) {
        if (_data.move(GsFileUtils.getPath(from), GsFileUtils.getPath(to))) {
            _changed = true;
            save();
        }
    }

    /** A copy of today's numbers: file path -> numbers */
    public synchronized Map<String, long[]> todaysNumbers() {
        final Map<String, long[]> copy = new java.util.LinkedHashMap<>();
        final Map<String, long[]> files = _data.days.get(today());
        if (files != null) {
            for (final Map.Entry<String, long[]> file : files.entrySet()) {
                copy.put(file.getKey(), file.getValue().clone());
            }
        }
        return copy;
    }

    public synchronized void deleteAll() {
        _data.days.clear();
        _changed = true;
        save();
    }

    /** Writes the file, off the main thread */
    public void save() {
        SAVER.execute(this::write);
    }

    private void write() {
        final String json;
        synchronized (this) {
            if (!_changed) {
                return;
            }
            _changed = false;
            try {
                final JSONObject days = new JSONObject();
                for (final Map.Entry<String, Map<String, long[]>> day : _data.days.entrySet()) {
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
                json = new JSONObject().put("days", days).toString();
            } catch (JSONException e) {
                Log.w(ReMarkorStats.class.getName(), e);
                return;
            }
        }
        // Written beside it first, so a crash half way cannot damage the history
        final File part = new File(_file.getPath() + ".part");
        try (FileOutputStream out = new FileOutputStream(part)) {
            out.write(json.getBytes(StandardCharsets.UTF_8));
            out.getFD().sync();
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
        try (FileInputStream in = new FileInputStream(_file)) {
            final byte[] bytes = new byte[(int) _file.length()];
            int read = 0;
            while (read < bytes.length) {
                final int n = in.read(bytes, read, bytes.length - read);
                if (n < 0) {
                    break;
                }
                read += n;
            }
            final JSONObject days = new JSONObject(new String(bytes, 0, read, StandardCharsets.UTF_8)).getJSONObject("days");
            for (final Iterator<String> d = days.keys(); d.hasNext(); ) {
                final String day = d.next();
                final JSONObject files = days.getJSONObject(day);
                for (final Iterator<String> f = files.keys(); f.hasNext(); ) {
                    final String path = f.next();
                    final JSONObject numbers = files.getJSONObject(path);
                    for (int i = 0; i < ReMarkorStatsData.NAMES.length; i++) {
                        _data.add(day, path, i, numbers.optLong(ReMarkorStatsData.NAMES[i]));
                    }
                }
            }
        } catch (IOException | JSONException e) {
            Log.w(ReMarkorStats.class.getName(), e);
            // Kept aside instead of being written over
            _file.renameTo(new File(_file.getPath() + ".unreadable"));
        }
    }
}
