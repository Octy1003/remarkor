package net.gsantner.markor.activity;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.fragment.app.Fragment;
import androidx.preference.PreferenceManager;

import com.github.appintro.AppIntro;
import com.github.appintro.AppIntroFragment;

import net.gsantner.markor.R;
import net.gsantner.markor.model.AppSettings;
import net.gsantner.opoc.util.GsContextUtils;

public class IntroActivity extends AppIntro {
    private static final String PREF_KEY_WAS_SHOWN = IntroActivity.class.getCanonicalName() + "was_shown";

    public static boolean isFirstStart(final Context context) {
        final SharedPreferences getPrefs = PreferenceManager.getDefaultSharedPreferences(context.getApplicationContext());
        return !getPrefs.getBoolean(PREF_KEY_WAS_SHOWN, false);
    }

    public static void markShown(final Context context) {
        PreferenceManager.getDefaultSharedPreferences(context.getApplicationContext()).edit().putBoolean(PREF_KEY_WAS_SHOWN, true).apply();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        AppSettings.get(this).applyAppTheme(); // ReMarkor: light or dark as chosen in the app, not as the phone is
        super.onCreate(savedInstanceState);
        GsContextUtils.instance.setAppLanguage(this, AppSettings.get(this).getLanguage());
        final int backgroundRes = AppSettings.get(this).isAmoledActive() ? android.R.color.black : R.color.background; // ReMarkor

        // Instead of fragments, you can also use our default slide
        // Just set a title, description, background and image. AppIntro will do the rest
        addSlide(AppIntroFragment.createInstance(getString(R.string.main_view), getString(R.string.notebook_is_the_home_of_your_files), R.drawable.screen1_main_view, backgroundRes, R.color.primary_text, R.color.secondary_text));
        addSlide(AppIntroFragment.createInstance(getString(R.string.view), "", R.drawable.screen3_view, backgroundRes, R.color.primary_text, R.color.secondary_text));
        addSlide(AppIntroFragment.createInstance(getString(R.string.share) + " -> " + getString(R.string.app_name), "", R.drawable.screen4_share_into, backgroundRes, R.color.primary_text, R.color.secondary_text));
        addSlide(AppIntroFragment.createInstance(getString(R.string.todo), getString(R.string.todo_is_the_easiest_way_), R.drawable.ic_launcher_todo, backgroundRes, R.color.primary_text, R.color.secondary_text));
        addSlide(AppIntroFragment.createInstance(getString(R.string.quicknote), getString(R.string.quicknote_is_the_fastest_option_to_write_down_notes), R.drawable.ic_launcher_quicknote, backgroundRes, R.color.primary_text, R.color.secondary_text));

        // Permissions -- takes a permission and slide number
        setSkipButtonEnabled(false);
        setSwipeLock(false);
        // ReMarkor: the tour follows the theme (light, dark) instead of a fixed dark background
        final int background = AppSettings.get(this).getUiBackgroundColor(); // Pure black with AMOLED black
        final int text = GsContextUtils.instance.rcolor(this, R.color.primary_text);
        final int textSecondary = GsContextUtils.instance.rcolor(this, R.color.secondary_text);
        setBarColor(background);
        setSeparatorColor(textSecondary);
        setNextArrowColor(text);
        setBackArrowColor(text);
        setColorDoneText(text);
        setColorSkipButton(text);
        setStatusBarColor(background);
        setNavBarColor(background);
        final boolean light = !GsContextUtils.instance.isDarkModeEnabled(this);
        final WindowInsetsControllerCompat bars = new WindowInsetsControllerCompat(getWindow(), getWindow().getDecorView());
        bars.setAppearanceLightStatusBars(light);
        bars.setAppearanceLightNavigationBars(light);
        setIndicatorColor(GsContextUtils.instance.rcolor(this, R.color.accent), textSecondary);
    }

    @Override
    protected void onSkipPressed(@Nullable Fragment currentFragment) {
        super.onSkipPressed(currentFragment);
        finish();
    }

    @Override
    protected void onNextPressed(@Nullable Fragment currentFragment) {
        super.onNextPressed(currentFragment);
    }

    @Override
    protected void onDonePressed(@Nullable Fragment currentFragment) {
        super.onDonePressed(currentFragment);
        finish();
    }

    @Override
    protected void onSlideChanged(@Nullable Fragment oldFragment, @Nullable Fragment newFragment) {
        super.onSlideChanged(oldFragment, newFragment);
    }
}
