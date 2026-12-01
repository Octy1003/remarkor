// Added for ReMarkor
package net.gsantner.markor.frontend;

import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Circle behind the selected bottom bar icon.
 * <p>
 * "open" uses the Material active indicator. The other modes use real circle views placed under the
 * icons, which lets the circle stay put (off), fade between icons (fade) or glide along (slide).
 * The circles are moved with view property animations. Those run on the render thread, so they stay
 * smooth even while the main thread is busy opening the page that was just selected.
 */
public final class BottomBarIndicator {
    public static final String OFF = "off";
    public static final String FADE = "fade";
    public static final String OPEN = "open";
    public static final String SLIDE = "slide";

    private static final long DURATION_MS = 260;
    private static final long FADE_DURATION_MS = 520; // The fade needs more time to be told apart from "off"

    private final BottomNavigationView _bar;
    private final String _mode;
    private final boolean _custom;
    private final float _radius;
    private final float _halfWidth; // Same as the radius for a circle, one and a half times for a pill
    private final boolean _pill;
    private final View _circle;
    private final View _ghost; // The circle that fades out in "fade" mode
    private int _selectedId = View.NO_ID;
    private boolean _placed;
    private long _animatingUntil;

    /**
     * @param showCircle whether there is a circle at all
     * @param pill       a pill (one and a half times as wide as high) instead of a circle
     */
    public BottomBarIndicator(final BottomNavigationView bar, final int barColor, final int circleColor,
                              final float radiusPx, @Nullable final String mode, final boolean showCircle,
                              final boolean pill) {
        _bar = bar;
        _mode = mode == null ? SLIDE : mode;
        _radius = radiusPx;
        _pill = pill;
        _halfWidth = pill ? radiusPx * 1.5f : radiusPx; // 3:2, wider than high
        _custom = showCircle && !OPEN.equals(_mode);
        _bar.setBackgroundColor(barColor);
        _bar.setItemActiveIndicatorEnabled(showCircle && !_custom);
        if (showCircle && !_custom) {
            _bar.setItemActiveIndicatorColor(ColorStateList.valueOf(circleColor));
            if (_pill) {
                _bar.setItemActiveIndicatorWidth(Math.round(_halfWidth * 2)); // The style rounds the corners fully
            }
        }
        if (_custom) {
            _circle = createCircle(circleColor);
            _ghost = createCircle(circleColor);
            // Index 0 puts them under the items, which are see-through
            _bar.addView(_ghost, 0);
            _bar.addView(_circle, 0);
            _bar.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> snap());
        } else {
            _circle = null;
            _ghost = null;
        }
    }

    private View createCircle(final int color) {
        final View view = new View(_bar.getContext());
        final int height = Math.round(_radius * 2);
        final int width = Math.round(_halfWidth * 2);
        final FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(width, height, Gravity.TOP | Gravity.START);
        view.setLayoutParams(params);
        final GradientDrawable shape = new GradientDrawable();
        if (_pill) {
            shape.setShape(GradientDrawable.RECTANGLE);
            shape.setCornerRadius(_radius);
        } else {
            shape.setShape(GradientDrawable.OVAL);
        }
        shape.setColor(color);
        view.setBackground(shape);
        view.setVisibility(View.INVISIBLE); // Nothing is shown until the first layout
        view.setClickable(false);
        view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return view;
    }

    public void setBarColor(final int color) {
        _bar.setBackgroundColor(color);
    }

    /** Moves the circle to the given item, animated according to the mode. */
    public void select(final int itemId) {
        if (itemId == _selectedId) {
            return;
        }
        final int previousId = _selectedId;
        _selectedId = itemId;
        if (!_custom) {
            return;
        }
        final float[] target = locate(itemId);
        if (target == null || previousId == View.NO_ID || !_placed || OFF.equals(_mode)) {
            snap();
            return;
        }
        cancelAnimations();
        final float x = target[0] - _halfWidth - _circle.getLeft();
        final float y = target[1] - _radius - _circle.getTop();
        final PathInterpolator interpolator = new PathInterpolator(0.2f, 0f, 0f, 1f);
        _animatingUntil = SystemClock.uptimeMillis() + (FADE.equals(_mode) ? FADE_DURATION_MS : DURATION_MS);
        if (FADE.equals(_mode)) {
            // The old circle stays where it is and fades out, the new one fades in at its place
            _ghost.setTranslationX(_circle.getTranslationX());
            _ghost.setTranslationY(_circle.getTranslationY());
            _ghost.setAlpha(1f);
            _ghost.setVisibility(View.VISIBLE);
            _circle.setTranslationX(x);
            _circle.setTranslationY(y);
            _circle.setAlpha(0f);
            _ghost.animate().alpha(0f).setDuration(FADE_DURATION_MS).setInterpolator(interpolator).start();
            _circle.animate().alpha(1f).setDuration(FADE_DURATION_MS).setInterpolator(interpolator).start();
        } else {
            _circle.animate().translationX(x).translationY(y)
                    .setDuration(DURATION_MS).setInterpolator(interpolator).start();
        }
    }

    // Puts the circle on the selected item without animation
    private void snap() {
        if (!_custom || SystemClock.uptimeMillis() < _animatingUntil) {
            return;
        }
        if (_selectedId == View.NO_ID) {
            _selectedId = _bar.getSelectedItemId();
        }
        final float[] target = locate(_selectedId);
        if (target == null) {
            return;
        }
        cancelAnimations();
        _circle.setTranslationX(target[0] - _halfWidth - _circle.getLeft());
        _circle.setTranslationY(target[1] - _radius - _circle.getTop());
        _circle.setAlpha(1f);
        _circle.setVisibility(View.VISIBLE);
        _ghost.setVisibility(View.INVISIBLE);
        _placed = true;
    }

    private void cancelAnimations() {
        _circle.animate().cancel();
        _ghost.animate().cancel();
        _animatingUntil = 0;
    }

    /** Center of the item's icon in the bar's coordinates, or null while not laid out. */
    @Nullable
    private float[] locate(final int itemId) {
        final View item = _bar.findViewById(itemId);
        if (item == null || item.getWidth() == 0) {
            return null;
        }
        final View icon = findIcon(item);
        View view = icon != null ? icon : item;
        float x = view.getWidth() / 2f;
        float y = view.getHeight() / 2f;
        while (view != _bar) {
            x += view.getLeft();
            y += view.getTop();
            final ViewParent parent = view.getParent();
            if (!(parent instanceof View)) {
                return null;
            }
            view = (View) parent;
        }
        return new float[]{x, y};
    }

    @Nullable
    private static ImageView findIcon(@NonNull final View view) {
        if (view instanceof ImageView) {
            return (ImageView) view;
        }
        if (view instanceof ViewGroup) {
            final ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                final ImageView found = findIcon(group.getChildAt(i));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
