// Added for ReMarkor
package net.gsantner.markor.frontend;

import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;

import net.gsantner.markor.frontend.textview.HighlightingEditor;
import net.gsantner.markor.model.AppSettings;
import net.gsantner.markor.util.ReMarkorStats;
import net.gsantner.markor.util.ReMarkorStatsData;

/** Counts for one open file: time while it is in front, and what the user types into it. */
public class ReMarkorStatsTracker implements Runnable, TextWatcher {
    private static final int TICK = 1000;
    private static final int TICKS_PER_SAVE = 30;

    /** What the screen is showing right now */
    public interface Screen {
        View view();

        String path();

        boolean isViewing();
    }

    private final Handler _handler = new Handler(Looper.getMainLooper());
    private final HighlightingEditor _editor;
    private final Screen _screen;
    private final AppSettings _settings;
    private final ReMarkorStats _stats;
    private boolean _running;
    private boolean _enabled;
    private long _lastTick;
    private int _ticks;
    private String _before; // Set only during a change which counts

    public ReMarkorStatsTracker(final HighlightingEditor editor, final Screen screen) {
        _editor = editor;
        _screen = screen;
        _settings = AppSettings.get(editor.getContext());
        _stats = ReMarkorStats.get(editor.getContext());
        editor.addTextChangedListener(this);
    }

    public void start() {
        stop();
        _enabled = _settings.isStatisticsEnabled();
        if (_enabled) {
            _running = true;
            _lastTick = SystemClock.elapsedRealtime();
            ReMarkorStats.userDidSomething(); // Opening it counts
            _handler.postDelayed(this, TICK);
        }
    }

    public void stop() {
        _handler.removeCallbacks(this);
        if (_running) {
            _running = false;
            _stats.save();
        }
    }

    @Override
    public void run() {
        final long now = SystemClock.elapsedRealtime();
        final View view = _screen.view();
        // Only the window being used: not one beside it in split screen, nor a tab that is swiped away
        if (_settings.isStatisticsEnabled() && view != null && view.isShown() && view.hasWindowFocus() && view.getGlobalVisibleRect(new Rect())) {
            final boolean viewing = _screen.isViewing();
            final long limit = 1000L * _settings.getStatisticsIdleSeconds(viewing);
            _stats.addTime(_screen.path(), viewing, ReMarkorStatsData.activeTime(now, _lastTick, ReMarkorStats.lastInput(), limit));
        }
        _lastTick = now;
        if (++_ticks % TICKS_PER_SAVE == 0) {
            _stats.save();
        }
        _handler.postDelayed(this, TICK);
    }

    @Override
    public void beforeTextChanged(final CharSequence s, final int start, final int count, final int after) {
        // Loading, undo and the list formatting are not writing
        _before = _enabled && !_editor.isNotCounted() && _settings.isStatisticsEnabled() ? s.subSequence(start, start + count).toString() : null;
    }

    @Override
    public void onTextChanged(final CharSequence s, final int start, final int before, final int count) {
        if (_before != null) {
            ReMarkorStats.userDidSomething();
            // Not from the keyboard or "Paste": a toolbar button or one of its dialogs
            _stats.addChange(_screen.path(), _before, s.subSequence(start, start + count), !_editor.isUserChanging(), _editor.isUserPasting());
            _before = null;
        }
    }

    @Override
    public void afterTextChanged(final Editable s) {
    }
}
