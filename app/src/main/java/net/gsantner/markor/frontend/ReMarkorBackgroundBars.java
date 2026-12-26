// Added for ReMarkor
package net.gsantner.markor.frontend;

import android.animation.StateListAnimator;
import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;

import net.gsantner.markor.R;
import net.gsantner.markor.model.AppSettings;
import net.gsantner.markor.util.ReMarkorBackgroundRules;
import net.gsantner.markor.util.ReMarkorBackgrounds;

/**
 * The background behind the whole file window: one picture from the header down to the toolbar,
 * with see-through bars over it. The status bar above keeps its color.
 */
public final class ReMarkorBackgroundBars {
    private static final String TAG = "remarkor_window_background";

    // What the header looked like before
    private Drawable _appBarBackground;
    private float _appBarElevation;
    private StateListAnimator _appBarAnimator;
    private boolean _shown;

    private static final class Holder extends ReMarkorBackgroundView {
        final ReMarkorBackgroundBars bars = new ReMarkorBackgroundBars();

        Holder(final Activity activity) {
            super(activity);
        }
    }

    private ReMarkorBackgroundBars() {
    }

    public static void show(final Activity activity, final View fragment, final ReMarkorBackgrounds.Set set, final int color) {
        final View appBar = activity.findViewById(R.id.document__appbar);
        if (appBar == null || fragment == null) {
            return;
        }
        final ViewGroup content = activity.findViewById(android.R.id.content);
        Holder view = content.findViewWithTag(TAG);
        if (view == null) {
            view = new Holder(activity);
            view.setTag(TAG);
            // Drawn first although added last: the app expects its own layout to be the first child
            view.setTranslationZ(-1);
            content.addView(view, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
        view.show(set, color);

        final ReMarkorBackgroundBars bars = view.bars;
        if (!bars._shown) {
            bars._shown = true;
            bars._appBarBackground = appBar.getBackground();
            bars._appBarElevation = appBar.getElevation();
            bars._appBarAnimator = appBar.getStateListAnimator();
        }
        final int shade = ReMarkorBackgroundRules.dimColor(set.bars);
        appBar.setBackground(null);
        appBar.setStateListAnimator(null); // A shadow looks wrong under a see-through bar
        appBar.setElevation(0);
        activity.findViewById(R.id.toolbar).setBackground(new ColorDrawable(shade));
        final View toolbar = fragment.findViewById(R.id.document__fragment__edit__text_actions_bar__scrolling_parent);
        toolbar.setBackground(new ColorDrawable(shade));
        toolbar.setElevation(0);
        toolbar.setTranslationZ(0);
        fragment.findViewById(R.id.document__fragment__edit__text_actions_bar).setBackground(null);
        final View root = (View) appBar.getParent();
        root.setBackground(null);
        // Again a moment later: on first opening the window paints it after this
        root.post(() -> {
            if (bars._shown) {
                root.setBackground(null);
            }
        });
    }

    /** Back to plain bars. Does nothing if the picture was not behind them */
    public static void hide(final Activity activity, final View fragment) {
        final ViewGroup content = activity.findViewById(android.R.id.content);
        final Holder view = content.findViewWithTag(TAG);
        final View appBar = activity.findViewById(R.id.document__appbar);
        if (view == null || !view.bars._shown || appBar == null || fragment == null) {
            return;
        }
        final ReMarkorBackgroundBars bars = view.bars;
        bars._shown = false;
        view.setVisibility(View.GONE);

        final AppSettings settings = AppSettings.get(activity);
        final int barColor = settings.getConfiguredBarBackgroundColor();
        final float shadow = settings.isHeaderShadowOff() ? 0 : 4 * activity.getResources().getDisplayMetrics().density;
        appBar.setBackground(bars._appBarBackground);
        appBar.setStateListAnimator(bars._appBarAnimator);
        appBar.setElevation(bars._appBarElevation);
        // On first opening the saved shadow is from before the app removed it
        if (settings.isHeaderShadowOff()) {
            appBar.setStateListAnimator(null);
            appBar.setElevation(0);
        }
        activity.findViewById(R.id.toolbar).setBackgroundColor(barColor);
        final View toolbar = fragment.findViewById(R.id.document__fragment__edit__text_actions_bar__scrolling_parent);
        toolbar.setBackgroundColor(barColor);
        toolbar.setElevation(shadow);
        toolbar.setTranslationZ(shadow);
        fragment.findViewById(R.id.document__fragment__edit__text_actions_bar).setBackgroundColor(barColor);
        ((View) appBar.getParent()).setBackgroundColor(settings.isAmoledActive()
                ? Color.BLACK : activity.getResources().getColor(R.color.background));
    }
}
