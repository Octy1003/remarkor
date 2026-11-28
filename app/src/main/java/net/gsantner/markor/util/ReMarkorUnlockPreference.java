// Added for ReMarkor
package net.gsantner.markor.util;

import android.annotation.SuppressLint;
import android.content.Context;
import android.util.AttributeSet;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

import androidx.annotation.NonNull;
import androidx.preference.Preference;
import androidx.preference.PreferenceViewHolder;

/** A preference that also reacts to being held for a while. A shorter press is a normal click. */
public class ReMarkorUnlockPreference extends Preference {
    private static final long HOLD_MILLIS = 3000;

    private Runnable _onHold;
    private View _pressed;
    private boolean _held;
    private float _downX, _downY;

    private final Runnable _hold = () -> {
        if (_onHold != null && _pressed != null) {
            _held = true;
            _pressed.setPressed(false); // so lifting the finger does not also click
            _pressed.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            _onHold.run();
        }
    };

    public ReMarkorUnlockPreference(final Context context, final AttributeSet attrs) {
        super(context, attrs);
    }

    public void setOnHold(final Runnable onHold) {
        _onHold = onHold;
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public void onBindViewHolder(@NonNull final PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);
        // Rows are only reused between preferences of the same class, so no other row gets this
        holder.itemView.setOnTouchListener((view, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    _held = false;
                    _pressed = view;
                    _downX = event.getX();
                    _downY = event.getY();
                    view.removeCallbacks(_hold);
                    view.postDelayed(_hold, HOLD_MILLIS);
                    break;
                case MotionEvent.ACTION_MOVE:
                    final int slop = ViewConfiguration.get(view.getContext()).getScaledTouchSlop();
                    if (Math.hypot(event.getX() - _downX, event.getY() - _downY) > slop) {
                        view.removeCallbacks(_hold);
                    }
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    view.removeCallbacks(_hold);
                    break;
                default:
                    break;
            }
            // Once the hold has fired, the rest of this touch is ignored
            return _held;
        });
    }
}
