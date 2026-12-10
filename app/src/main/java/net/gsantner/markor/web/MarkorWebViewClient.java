/*#######################################################
 *
 *   Maintained 2017-2025 by Gregor Santner <gsantner AT mailbox DOT org>
 *   License of this file: Apache 2.0
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
#########################################################*/
package net.gsantner.markor.web;

import android.app.Activity;
import android.content.Context;
import android.net.Uri;
import android.webkit.WebView;

import net.gsantner.markor.activity.DocumentActivity;
import net.gsantner.markor.model.AppSettings;
import net.gsantner.markor.util.MarkorContextUtils;
import net.gsantner.opoc.web.GsWebViewClient;

public class MarkorWebViewClient extends GsWebViewClient {
    protected final Activity _activity;

    public MarkorWebViewClient(final WebView webView, final Activity activity) {
        super(webView);
        _activity = activity;
    }

    // ReMarkor: scroll to the same part of the page after the phone is rotated. A fraction, because the page gets another height
    private float _restoreFraction = -1f;

    public void setRestoreFraction(final float fraction) {
        _restoreFraction = fraction;
    }

    @Override
    public void onPageFinished(final WebView webView, final String url) {
        super.onPageFinished(webView, url);
        if (_restoreFraction >= 0) {
            final float fraction = _restoreFraction;
            _restoreFraction = -1f;
            for (final int delay : new int[]{100, 200, 300, 500, 800}) {
                webView.postDelayed(() -> webView.setScrollY((int) (fraction * scrollRange(webView))), delay);
            }
        }
    }

    public static int scrollRange(final WebView webView) {
        return Math.max(0, (int) (webView.getContentHeight() * webView.getResources().getDisplayMetrics().density) - webView.getHeight());
    }

    @Override
    public boolean shouldOverrideUrlLoading(WebView view, String url) {
        try {
            Context context = view.getContext();

            if (url.equals("about:blank")) {
                view.reload();
                return true;
            }
            if (url.startsWith("file:///android_asset/")) {
                return false;
            } else if (url.startsWith("file://")) {
                DocumentActivity.launch(_activity, Uri.parse(url));
            } else {
                MarkorContextUtils su = new MarkorContextUtils(_activity);
                AppSettings settings = AppSettings.get(_activity);
                if (!settings.isOpenLinksWithChromeCustomTabs() || (settings.isOpenLinksWithChromeCustomTabs() && !su.openWebpageInChromeCustomTab(context, url))) {
                    su.openWebpageInExternalBrowser(context, url);
                    return true;
                }
            }
        } catch (Exception ignored) {
        }
        return true;
    }
}
