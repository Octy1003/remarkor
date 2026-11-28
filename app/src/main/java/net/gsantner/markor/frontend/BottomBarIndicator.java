// Added for ReMarkor
package net.gsantner.markor.frontend;

import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Circle behind the selected bottom bar icon.
 * <p>
 * "open" uses the Material active indicator. The other modes draw the circle into the bar's
 * background, which lets it stay put (off), fade between icons (fade) or glide along (slide).
 */
public final class BottomBarIndicator {
    public static final String OFF = "off";
    public static final String FADE = "fade";
    public static final String OPEN = "open";
    public static final String SLIDE = "slide";

    private static final long DURATION_MS = 280;

    private final BottomNavigationView _bar;
    private final String _mode;
    private final boolean _custom;
    private final CircleBackground _background;
    private int _selectedId = View.NO_ID;
    private ValueAnimator _animator;

    public BottomBarIndicator(final BottomNavigationView bar, final int barColor, final int circleColor,
                              final float radiusPx, @Nullable final String mode) {
        _bar = bar;
        _mode = mode == null ? SLIDE : mode;
        _custom = !OPEN.equals(_mode);
        _background = new CircleBackground(barColor, circleColor, radiusPx);
        _bar.setBackground(_background);
        _bar.setItemActiveIndicatorEnabled(!_custom);
        // The circle must stay visible, so items may not paint over the bar background
        _bar.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> snap());
    }

    public void setBarColor(final int color) {
        _background.barColor = color;
        _background.invalidateSelf();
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
        final float[] origin = previousId == View.NO_ID ? null : locate(previousId);
        if (target == null || origin == null || OFF.equals(_mode)) {
            snap();
            return;
        }
        cancelAnimation();
        _background.fromX = origin[0];
        _background.fromY = origin[1];
        _background.toX = target[0];
        _background.toY = target[1];
        _background.fade = FADE.equals(_mode);
        _animator = ValueAnimator.ofFloat(0f, 1f);
        _animator.setDuration(DURATION_MS);
        _animator.setInterpolator(new DecelerateInterpolator());
        _animator.addUpdateListener(a -> {
            _background.progress = (float) a.getAnimatedValue();
            _background.invalidateSelf();
        });
        _animator.start();
    }

    // Puts the circle on the selected item without animation. Keeps a running animation's goal in sync.
    private void snap() {
        if (!_custom) {
            return;
        }
        if (_selectedId == View.NO_ID) {
            _selectedId = _bar.getSelectedItemId();
        }
        final float[] target = locate(_selectedId);
        if (target == null) {
            return;
        }
        _background.toX = target[0];
        _background.toY = target[1];
        if (_animator == null || !_animator.isRunning()) {
            _background.fromX = target[0];
            _background.fromY = target[1];
            _background.progress = 1f;
            _background.visible = true;
        }
        _background.invalidateSelf();
    }

    private void cancelAnimation() {
        if (_animator != null) {
            _animator.cancel();
            _animator = null;
        }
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
    private static ImageView findIcon(final View view) {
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

    private static final class CircleBackground extends Drawable {
        private final Paint _paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int _circleColor;
        private final float _radius;
        int barColor;
        float fromX, fromY, toX, toY;
        float progress = 1f;
        boolean fade;
        boolean visible; // Nothing is drawn until the first layout

        CircleBackground(final int barColor, final int circleColor, final float radius) {
            this.barColor = barColor;
            _circleColor = circleColor;
            _radius = radius;
        }

        @Override
        public void draw(@NonNull final Canvas canvas) {
            _paint.setColor(barColor);
            canvas.drawRect(getBounds(), _paint);
            if (!visible) {
                return;
            }
            if (fade && progress < 1f) {
                drawCircle(canvas, fromX, fromY, 1f - progress);
                drawCircle(canvas, toX, toY, progress);
            } else {
                final float x = fromX + (toX - fromX) * progress;
                final float y = fromY + (toY - fromY) * progress;
                drawCircle(canvas, x, y, 1f);
            }
        }

        private void drawCircle(final Canvas canvas, final float x, final float y, final float alpha) {
            _paint.setColor(_circleColor);
            _paint.setAlpha(Math.round(((_circleColor >>> 24) & 0xFF) * alpha));
            canvas.drawCircle(x, y, _radius, _paint);
        }

        @Override
        public void setAlpha(final int alpha) {
        }

        @Override
        public void setColorFilter(@Nullable final ColorFilter colorFilter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.OPAQUE;
        }
    }
}
