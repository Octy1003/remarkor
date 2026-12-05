// Added for ReMarkor
package net.gsantner.markor.util;

import android.app.Activity;
import android.app.Application;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import net.gsantner.markor.BuildConfig;
import net.gsantner.markor.R;
import net.gsantner.markor.activity.MarkorBaseActivity;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Saves a report when the app crashes and offers it on the next start.
 * Nothing is sent anywhere, the report stays on the device until the user copies or shares it.
 * Only Java crashes are caught, not freezes or crashes in native code.
 */
public class ReMarkorCrashReporter {
    private static final String REPORT_FILE = "remarkor-crash.txt";
    private static final String PENDING_FILE = "remarkor-crash.pending"; // Exists until the report was offered
    private static final int MAX_LENGTH = 60000; // Android limits how much text can be shared or copied

    public static void install(final Application app) {
        final Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
            try {
                save(app, thread, error);
            } catch (Throwable e) {
                Log.e(ReMarkorCrashReporter.class.getName(), "Could not save the crash report", e);
            }
            if (previous != null) {
                previous.uncaughtException(thread, error); // The app closes as usual
            }
        });

        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityResumed(@NonNull Activity activity) {
                final File pending = new File(activity.getFilesDir(), PENDING_FILE);
                // Other activities (e.g. widget setup) may not have a theme which suits the dialog
                if (activity instanceof MarkorBaseActivity && pending.exists() && pending.delete()) {
                    showReport(activity, R.string.remarkor_crash_title);
                }
            }

            @Override
            public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {
            }

            @Override
            public void onActivityStarted(@NonNull Activity activity) {
            }

            @Override
            public void onActivityPaused(@NonNull Activity activity) {
            }

            @Override
            public void onActivityStopped(@NonNull Activity activity) {
            }

            @Override
            public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle outState) {
            }

            @Override
            public void onActivityDestroyed(@NonNull Activity activity) {
            }
        });
    }

    /** The last report, or a note that there is none, with a way to try the reporter out */
    public static void showLastReport(final Activity activity) {
        if (new File(activity.getFilesDir(), REPORT_FILE).exists()) {
            showReport(activity, R.string.remarkor_crash_last);
        } else {
            widen(new AlertDialog.Builder(activity)
                    .setTitle(R.string.remarkor_crash_last)
                    .setMessage(R.string.remarkor_crash_none)
                    .setPositiveButton(android.R.string.ok, null)
                    .setNeutralButton(R.string.remarkor_crash_test, (dialog, which) -> {
                        throw new RuntimeException("ReMarkor test crash");
                    })
                    .show());
        }
    }

    private static void save(final Context context, final Thread thread, final Throwable error) throws IOException {
        final StringWriter trace = new StringWriter();
        error.printStackTrace(new PrintWriter(trace));

        String report = "ReMarkor crash report\n"
                + "Time: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss Z", Locale.US).format(new Date()) + "\n"
                + "Package: " + context.getPackageName() + "\n"
                + "Version: " + BuildConfig.VERSION_NAME + " (" + BuildConfig.VERSION_CODE + ")\n"
                + "Commit: " + BuildConfig.GITHASH + "\n"
                + "Commit message: " + BuildConfig.GITMSG + "\n"
                + "Android: " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")\n"
                + "Device: " + Build.MANUFACTURER + " " + Build.MODEL + "\n"
                + "Thread: " + thread.getName() + "\n\n"
                + trace;
        if (report.length() > MAX_LENGTH) {
            report = report.substring(0, MAX_LENGTH) + "\n[shortened]";
        }

        try (FileOutputStream out = new FileOutputStream(new File(context.getFilesDir(), REPORT_FILE))) {
            out.write(report.getBytes(StandardCharsets.UTF_8));
        }
        new FileOutputStream(new File(context.getFilesDir(), PENDING_FILE)).close();
    }

    private static String read(final Context context) {
        try (InputStream in = new FileInputStream(new File(context.getFilesDir(), REPORT_FILE))) {
            final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            final byte[] buffer = new byte[4096];
            for (int n; (n = in.read(buffer)) > 0; ) {
                bytes.write(buffer, 0, n);
            }
            return new String(bytes.toByteArray(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            return e.toString();
        }
    }

    private static void showReport(final Activity activity, final int title) {
        final String report = read(activity);
        // Shown left to right: Cancel (negative), Share (neutral), Copy (positive)
        final AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(title)
                .setMessage(report)
                .setNegativeButton(android.R.string.cancel, null)
                .setNeutralButton(R.string.remarkor_crash_share, (d, which) -> {
                    final Intent send = new Intent(Intent.ACTION_SEND)
                            .setType("text/plain")
                            .putExtra(Intent.EXTRA_TEXT, report);
                    activity.startActivity(Intent.createChooser(send, null));
                })
                .setPositiveButton(R.string.remarkor_crash_copy, (d, which) -> {
                    final ClipboardManager clipboard = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                    clipboard.setPrimaryClip(ClipData.newPlainText("ReMarkor crash report", report));
                    Toast.makeText(activity, R.string.remarkor_crash_copied, Toast.LENGTH_SHORT).show();
                })
                .show();
        widen(dialog);
        alignShareWithCopy(dialog);
    }

    // The neutral button sits on the far left by default. Move it next to Copy and give it the same look
    private static void alignShareWithCopy(final AlertDialog dialog) {
        final Button share = dialog.getButton(AlertDialog.BUTTON_NEUTRAL);
        final Button copy = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        if (share == null || copy == null || share.getParent() != copy.getParent() || !(share.getParent() instanceof ViewGroup)) {
            return;
        }
        final ViewGroup bar = (ViewGroup) share.getParent();
        bar.removeView(share);
        bar.addView(share, bar.indexOfChild(copy));

        if (copy.getBackground() != null && copy.getBackground().getConstantState() != null) {
            final int left = share.getPaddingLeft(), top = share.getPaddingTop(), right = share.getPaddingRight(), bottom = share.getPaddingBottom();
            share.setBackground(copy.getBackground().getConstantState().newDrawable().mutate());
            share.setPadding(left, top, right, bottom);
            share.setTextColor(copy.getTextColors());
        }
    }

    // As wide as the new file dialog, so the buttons fit
    private static void widen(final AlertDialog dialog) {
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        }
    }
}
