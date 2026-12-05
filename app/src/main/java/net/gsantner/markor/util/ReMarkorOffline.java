// Added for ReMarkor
package net.gsantner.markor.util;

import android.content.Context;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;

import net.gsantner.markor.model.AppSettings;

import java.io.ByteArrayInputStream;

/** "Fully offline": the preview loads nothing from the internet, also nothing it has cached earlier */
public final class ReMarkorOffline {
    private ReMarkorOffline() {
    }

    /** Called before every render, so switching the setting also counts for pages which are already open */
    public static void apply(final WebView webView, final AppSettings settings) {
        final boolean offline = settings.isFullyOffline();
        webView.getSettings().setBlockNetworkLoads(offline);
        webView.getSettings().setCacheMode(offline ? WebSettings.LOAD_NO_CACHE : WebSettings.LOAD_CACHE_ELSE_NETWORK);
        if (offline) {
            webView.clearCache(true);
        }
    }

    /** An empty answer for web addresses, null (load as usual) for everything else */
    public static WebResourceResponse block(final Context context, final WebResourceRequest request) {
        final String scheme = request.getUrl().getScheme();
        if (scheme == null || !scheme.toLowerCase(java.util.Locale.ROOT).matches("https?|ftp|wss?")
                || !AppSettings.get(context).isFullyOffline()) {
            return null;
        }
        return new WebResourceResponse("text/plain", "utf-8", new ByteArrayInputStream(new byte[0]));
    }
}
