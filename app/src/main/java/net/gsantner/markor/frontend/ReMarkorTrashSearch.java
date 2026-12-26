// Added for ReMarkor
package net.gsantner.markor.frontend;

import android.app.Activity;
import android.content.Context;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.util.Pair;
import android.widget.Toast;

import net.gsantner.markor.R;
import net.gsantner.markor.util.ReMarkorTrash;
import net.gsantner.opoc.util.GsContextUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/** The two buttons in settings that look for trashed files: internal storage and SD card. */
public final class ReMarkorTrashSearch {
    private static boolean _running; // Only touched on the main thread

    private ReMarkorTrashSearch() {
    }

    public static void start(final Activity activity, final boolean sdCard) {
        final Context context = activity.getApplicationContext();
        final List<File> roots = new ArrayList<>();
        if (sdCard) {
            for (final Pair<File, String> storage : GsContextUtils.instance.getStorages(context, false, true)) {
                roots.add(storage.first);
            }
        } else {
            roots.add(Environment.getExternalStorageDirectory());
        }
        if (roots.isEmpty()) {
            Toast.makeText(context, R.string.remarkor_trash_no_sd, Toast.LENGTH_LONG).show();
            return;
        }
        if (_running) {
            return;
        }
        _running = true;
        Toast.makeText(context, R.string.remarkor_trash_searching, Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            final int added = ReMarkorTrash.find(context, roots);
            new Handler(Looper.getMainLooper()).post(() -> {
                _running = false;
                Toast.makeText(context, context.getString(R.string.remarkor_trash_found, added), Toast.LENGTH_LONG).show();
            });
        }).start();
    }
}
