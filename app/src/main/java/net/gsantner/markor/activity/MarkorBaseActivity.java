package net.gsantner.markor.activity;

import android.annotation.SuppressLint;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.os.Build;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.WindowManager;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.drawable.DrawableCompat;

import net.gsantner.markor.util.ReMarkorStats; // ReMarkor
import net.gsantner.markor.util.ReMarkorShortcuts; // ReMarkor
import net.gsantner.markor.R;
import net.gsantner.markor.model.AppSettings;
import net.gsantner.markor.util.MarkorContextUtils;
import net.gsantner.markor.util.ReMarkorColors;
import net.gsantner.opoc.util.GsContextUtils;
import net.gsantner.opoc.frontend.base.GsActivityBase;
import net.gsantner.opoc.frontend.base.GsFragmentBase;

public abstract class MarkorBaseActivity extends GsActivityBase<AppSettings, MarkorContextUtils> {
    private int _themeChanges; // ReMarkor
    private boolean _rotatedByShortcut; // ReMarkor

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        _themeChanges = net.gsantner.markor.util.ReMarkorThemeButton.changes(); // ReMarkor

        _appSettings.applyAppTheme();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setEnterTransition(null);
            getWindow().setExitTransition(null);
        }
        _cu.setAppLanguage(this, _appSettings.getLanguage());
        if (_appSettings.isHideSystemStatusbar()) {
            getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        }
        ReMarkorColors.apply(this, _appSettings); // ReMarkor: before layouts are inflated
        if (GsContextUtils.instance.isDarkModeEnabled(this) && !_appSettings.isAmoledActive()) {
            getTheme().applyStyle(R.style.ReMarkorDimmedMenus, true); // ReMarkor: darker small menus
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (_themeChanges != net.gsantner.markor.util.ReMarkorThemeButton.changes()) { // ReMarkor: theme button used elsewhere
            recreate();
        }
        applyActivityBarBackgroundColors();
    }

    // ReMarkor: F11 switches zen mode, Esc leaves it. Here, before the editor sees the key
    @Override
    @SuppressLint("RestrictedApi")
    public boolean dispatchKeyEvent(final KeyEvent event) {
        if (this instanceof ZenModeHost && event.getAction() == KeyEvent.ACTION_DOWN && event.hasNoModifiers()) {
            final ZenModeHost zen = (ZenModeHost) this;
            final int key = event.getKeyCode();
            if (zen.isZenMode() && (key == KeyEvent.KEYCODE_ESCAPE || key == KeyEvent.KEYCODE_F11)) {
                if (event.getRepeatCount() == 0) {
                    zen.setZenMode(false);
                }
                return true;
            }
            if (key == KeyEvent.KEYCODE_F11 && event.getRepeatCount() == 0 && zen.canZenMode()) {
                zen.setZenMode(true);
                return true;
            }
        }
        if (event.getAction() == KeyEvent.ACTION_DOWN && runShortcut(event)) {
            return true;
        }
        return super.dispatchKeyEvent(event);
    }

    // ReMarkor: the added shortcuts with Ctrl
    private boolean runShortcut(final KeyEvent event) {
        final ReMarkorShortcuts.Action shortcut = ReMarkorShortcuts.of(event);
        if (shortcut == ReMarkorShortcuts.Action.NONE) {
            return false;
        }
        // Holding the keys down only goes on changing the text size
        if (event.getRepeatCount() > 0 && shortcut != ReMarkorShortcuts.Action.TEXT_BIGGER
                && shortcut != ReMarkorShortcuts.Action.TEXT_SMALLER) {
            return true;
        }
        final DocumentEditAndViewFragment editor = this instanceof ZenModeHost ? ((ZenModeHost) this).shownEditor() : null;
        if (shortcut == ReMarkorShortcuts.Action.THEME) { // Works on every screen
            if (editor != null) {
                editor.saveDocument(false);
            }
            net.gsantner.markor.util.ReMarkorThemeButton.next(this);
            return true;
        }
        if (editor == null) {
            return false;
        }
        if (shortcut == ReMarkorShortcuts.Action.ROTATE) { // The same as the toolbar tool
            net.gsantner.markor.util.ReMarkorRotation.next(this);
            _rotatedByShortcut = true;
            return true;
        }
        return editor.runShortcut(shortcut);
    }

    // ReMarkor: for the main screen, where leaving a file does not close the activity
    protected void endShortcutRotation() {
        if (_rotatedByShortcut) {
            _rotatedByShortcut = false;
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
        }
    }

    protected boolean onReceiveKeyPress(GsFragmentBase fragment, int keyCode, KeyEvent event) {
        return fragment.onReceiveKeyPress(keyCode, event);
    }

    @Override
    public Integer getNewNavigationBarColor() {
        return Color.BLACK;
    }

    @Override
    public Integer getNewActivityBackgroundColor() {
        return _appSettings.isAmoledActive() ? Color.BLACK : null;
    }

    public void applyActivityBarBackgroundColors() {
        final int backgroundColor = _appSettings.getConfiguredBarBackgroundColor();

        final Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.setBackgroundColor(backgroundColor);
            applyToolbarForeground(toolbar);
        }

        // ReMarkor: the shadows of the bars can be turned off
        View appBar = findViewById(R.id.appbar);
        if (appBar == null) {
            appBar = findViewById(R.id.document__appbar);
        }
        if (appBar != null && _appSettings.isHeaderShadowOff()) {
            appBar.setStateListAnimator(null);
            appBar.setElevation(0f);
        }

        _cu.setStatusbarColor(this, backgroundColor);
        // ReMarkor: dark status bar icons on a light bar, light icons on a dark bar
        new androidx.core.view.WindowInsetsControllerCompat(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(!_cu.shouldColorOnTopBeLight(backgroundColor));
    }

    // ReMarkor: text and icons follow the bar color, so they can be read in light mode too
    private void applyToolbarForeground(final Toolbar toolbar) {
        final int foreground = _appSettings.getBarForegroundColor();
        toolbar.setTitleTextColor(foreground);
        toolbar.setSubtitleTextColor(_appSettings.getBarSecondaryForegroundColor());
        final Drawable navigation = toolbar.getNavigationIcon();
        if (navigation != null) {
            toolbar.setNavigationIcon(tint(navigation, foreground));
        }
        final Drawable overflow = toolbar.getOverflowIcon();
        if (overflow != null) {
            toolbar.setOverflowIcon(tint(overflow, foreground));
        }
    }

    private static Drawable tint(final Drawable icon, final int color) {
        final Drawable tinted = DrawableCompat.wrap(icon.mutate());
        DrawableCompat.setTint(tinted, color);
        return tinted;
    }

    @Override
    protected AppSettings createAppSettingsInstance() {
        return new AppSettings(this);
    }

    @Override
    protected MarkorContextUtils createContextUtilsInstance() {
        return new MarkorContextUtils(this);
    }

    @Override
    public Boolean isFlagSecure() {
        return _appSettings.isDisallowScreenshots();
    }

    // ReMarkor: statistics stop counting time when nothing happens for a while
    @Override
    public void onUserInteraction() {
        super.onUserInteraction();
        ReMarkorStats.userDidSomething();
    }
}
