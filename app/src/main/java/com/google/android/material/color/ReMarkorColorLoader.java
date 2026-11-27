// Added for ReMarkor
package com.google.android.material.color;

import android.content.Context;
import android.os.Build;

import androidx.annotation.RequiresApi;

import java.util.Map;

/**
 * Replaces color resources while the app is running.
 * It lives in this package to use the Material library's package-private loader
 * without also applying the Material 3 theme overlay.
 */
public final class ReMarkorColorLoader {
    private ReMarkorColorLoader() {
    }

    @RequiresApi(api = Build.VERSION_CODES.R)
    public static boolean apply(final Context context, final Map<Integer, Integer> colors) {
        return ResourcesLoaderUtils.addResourcesLoaderToContext(context, colors);
    }
}
