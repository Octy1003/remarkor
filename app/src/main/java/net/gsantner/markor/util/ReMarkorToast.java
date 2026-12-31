// Added for ReMarkor
package net.gsantner.markor.util;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

/** A note for something which is quickly stepped through: only where one stops gets said */
public final class ReMarkorToast {
    private static final int WAIT_MS = 1000;
    private static final Handler HANDLER = new Handler(Looper.getMainLooper());

    private ReMarkorToast() {
    }

    /** Shown after a second, unless something newer comes first */
    public static void later(final Context context, final CharSequence text) {
        final Context app = context.getApplicationContext(); // The screen may be remade meanwhile
        cancel();
        HANDLER.postDelayed(() -> Toast.makeText(app, text, Toast.LENGTH_SHORT).show(), WAIT_MS);
    }

    public static void cancel() {
        HANDLER.removeCallbacksAndMessages(null);
    }
}
