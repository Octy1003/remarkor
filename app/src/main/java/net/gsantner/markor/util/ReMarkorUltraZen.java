// Added for ReMarkor
package net.gsantner.markor.util;

import android.app.Activity;
import android.os.Build;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import net.gsantner.markor.R;
import net.gsantner.markor.model.AppSettings;

/**
 * Optional for Zen mode: also hides the status and navigation bars and uses the screen around the camera cutout.
 * A swipe from the edge shows the bars for a moment.
 */
public final class ReMarkorUltraZen {
    private ReMarkorUltraZen() {
    }

    /** Call when Zen mode changes, and when the window gets the focus again */
    public static void apply(final Activity activity, final boolean zen) {
        final AppSettings settings = AppSettings.get(activity);
        final boolean on = zen && settings.isZenModeOptionShown() && settings.getBool(R.string.pref_key__ultra_zen, false);
        final Window window = activity.getWindow();
        final View decor = window.getDecorView();
        final boolean applied = Boolean.TRUE.equals(decor.getTag(R.id.remarkor_ultra_zen_applied));
        if (!on && !applied) {
            return; // Leave the window alone
        }
        decor.setTag(R.id.remarkor_ultra_zen_applied, on);

        final WindowInsetsControllerCompat bars = new WindowInsetsControllerCompat(window, decor);
        if (on) {
            bars.setSystemBarsBehavior(WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            bars.hide(WindowInsetsCompat.Type.systemBars());
        } else {
            bars.show(settings.isHideSystemStatusbar() ? WindowInsetsCompat.Type.navigationBars() : WindowInsetsCompat.Type.systemBars());
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            final WindowManager.LayoutParams params = window.getAttributes();
            params.layoutInDisplayCutoutMode = on
                    ? WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                    : WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_DEFAULT;
            window.setAttributes(params);
        }
    }
}
