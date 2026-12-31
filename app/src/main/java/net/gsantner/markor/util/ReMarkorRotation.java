// Added for ReMarkor
package net.gsantner.markor.util;

import android.app.Activity;
import android.content.pm.ActivityInfo;

import net.gsantner.markor.R;

/** The steps of the Rotate tool: landscape, portrait, follows the phone's setting */
public final class ReMarkorRotation {
    private ReMarkorRotation() {
    }

    public static void next(final Activity activity) {
        switch (activity.getRequestedOrientation()) {
            case ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE:
                ReMarkorToast.cancel(); // Seen on the screen, nothing to say
                activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
                break;
            case ActivityInfo.SCREEN_ORIENTATION_PORTRAIT:
                ReMarkorToast.later(activity, activity.getString(R.string.remarkor_rotation_default));
                activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
                break;
            default:
                ReMarkorToast.cancel();
                activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        }
    }
}
