// Added for ReMarkor
package net.gsantner.markor.util;

import android.app.Activity;
import android.os.Build;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import net.gsantner.markor.R;
import net.gsantner.markor.activity.DocumentActivity;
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
        final boolean on = zen && "ultra".equals(settings.getZenMode());
        final Window window = activity.getWindow();
        final View decor = window.getDecorView();
        final boolean applied = Boolean.TRUE.equals(decor.getTag(R.id.remarkor_ultra_zen_applied));
        if (!on && !applied) {
            return; // Leave the window alone
        }
        decor.setTag(R.id.remarkor_ultra_zen_applied, on);

        // Without this the window keeps the space of the hidden status bar free
        WindowCompat.setDecorFitsSystemWindows(window, !on);
        if (on) {
            window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        } else if (!settings.isHideSystemStatusbar()) {
            window.clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        }
        fill(activity, settings, on);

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

    // The layouts get no space for bars or the cutout. Only the keyboard still takes room at the bottom
    private static void fill(final Activity activity, final AppSettings settings, final boolean on) {
        final View content = activity.findViewById(android.R.id.content);
        // With the status bar hidden by its own setting, the editor already resizes itself for the keyboard
        final boolean padForKeyboard = !(settings.isHideSystemStatusbar() && activity instanceof DocumentActivity);
        ViewCompat.setOnApplyWindowInsetsListener(content, !on ? null : (view, insets) -> {
            view.setPadding(0, 0, 0, padForKeyboard ? insets.getInsets(WindowInsetsCompat.Type.ime()).bottom : 0);
            return new WindowInsetsCompat.Builder(insets)
                    .setInsets(WindowInsetsCompat.Type.systemBars(), Insets.NONE)
                    .setInsets(WindowInsetsCompat.Type.displayCutout(), Insets.NONE)
                    .build();
        });
        if (!on) {
            content.setPadding(0, 0, 0, 0);
        }
        ViewCompat.requestApplyInsets(activity.getWindow().getDecorView());
    }
}
