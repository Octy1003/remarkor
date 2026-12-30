/*#######################################################
 *
 *
 *   Maintained 2017-2025 by Gregor Santner <gsantner AT mailbox DOT org>
 *   License of this file: Apache 2.0
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
#########################################################*/
package net.gsantner.markor.activity;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.ActivityManager;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationBarView;

import net.gsantner.markor.BuildConfig;
import net.gsantner.markor.R;
import net.gsantner.markor.format.FormatRegistry;
import net.gsantner.markor.frontend.BottomBarIndicator;
import net.gsantner.markor.frontend.NewFileDialog;
import net.gsantner.markor.frontend.QuickAccessDialog;
import net.gsantner.markor.frontend.filebrowser.MarkorFileBrowserFactory;
import net.gsantner.markor.model.Document;
import net.gsantner.markor.util.MarkorContextUtils;
import net.gsantner.markor.util.ReMarkorBookmarks;
import net.gsantner.markor.util.ReMarkorIcons;
import net.gsantner.markor.util.ReMarkorMenus; // ReMarkor
import net.gsantner.markor.widget.FileWidgetProvider;
import net.gsantner.markor.widget.TodoWidgetProvider;
import net.gsantner.opoc.format.GsSimpleMarkdownParser;
import net.gsantner.opoc.frontend.base.GsFragmentBase;
import net.gsantner.opoc.frontend.filebrowser.GsFileBrowserFragment;
import net.gsantner.opoc.frontend.filebrowser.GsFileBrowserListAdapter;
import net.gsantner.opoc.frontend.filebrowser.GsFileBrowserOptions;
import net.gsantner.opoc.util.GsContextUtils;
import net.gsantner.opoc.util.GsFileUtils;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.concurrent.TimeUnit;

import other.writeily.widget.WrMarkorWidgetProvider;

public class MainActivity extends MarkorBaseActivity implements GsFileBrowserFragment.FilesystemFragmentOptionsListener, ZenModeHost {

    public static boolean IS_DEBUG_ENABLED = false;

    private BottomNavigationView _bottomNav;
    private BottomBarIndicator _bottomIndicator; // ReMarkor
    private ViewPager2 _viewPager;
    private SectionsPagerAdapter _sectionsAdapter;
    private GsFileBrowserFragment _notebook;
    private DocumentEditAndViewFragment _quicknote, _todo;
    private MoreFragment _more;
    private FloatingActionButton _fab;
    private View _quickAccess; // ReMarkor

    private MarkorContextUtils _cu;
    private File _quickSwitchPrevFolder = null;
    private File _startFolder = null, _showFile = null;

    private static final String SAVESTATE_ZEN_TAB = "SAVESTATE_ZEN_TAB"; // ReMarkor
    private int _zenTab = -1; // ReMarkor: the tab in zen mode, or -1

    @SuppressLint("SdCardPath")
    @Override
    protected void onCreate(final Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        IS_DEBUG_ENABLED |= BuildConfig.IS_TEST_BUILD;

        // ReMarkor: the setup runs before any folder or file is created
        if (IntroActivity.isFirstStart(this)) {
            startActivity(new Intent(this, OnboardingActivity.class));
            finish();
            return;
        }

        try {
            //noinspection ResultOfMethodCallIgnored
            _appSettings.getNotebookDirectory().mkdirs();
        } catch (Exception ignored) {
        }

        _cu = new MarkorContextUtils(this);
        setContentView(R.layout.main__activity);
        _bottomNav = findViewById(R.id.bottom_navigation_bar);
        // ReMarkor: flat bars get the backdrop color. On colored bars the circle takes the other color,
        // which needs Android 11. Older versions have fixed colors, where the backdrop color stands out.
        final boolean otherColor = !_appSettings.isFlatTopBottomBarColorEnabled() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R;
        _bottomIndicator = new BottomBarIndicator(_bottomNav, _appSettings.getConfiguredBarBackgroundColor(),
                ContextCompat.getColor(this, otherColor ? R.color.accent : R.color.accent_backdrop),
                getResources().getDimension(R.dimen.main_bottom_bar_indicator_size) / 2f,
                _appSettings.getString(R.string.pref_key__bottom_bar_animation, BottomBarIndicator.OPEN),
                isBottomBarCircleShown(), _appSettings.isBottomBarPill());
        _viewPager = findViewById(R.id.main__view_pager_container);
        _fab = findViewById(R.id.fab_add_new_item);
        _fab.setOnClickListener(this::onClickFab);
        _fab.setOnLongClickListener(this::onLongClickFab);
        _quickAccess = findViewById(R.id.fab_quick_access); // ReMarkor
        _quickAccess.setOnClickListener(v -> showQuickAccess());
        _quickAccess.setOnLongClickListener(v -> onLongClickQuickAccess());
        _viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                onViewPagerPageSelected(position);
            }
        });

        setSupportActionBar(findViewById(R.id.toolbar));
        applyActivityBarBackgroundColors();
        applyMainBottomTabBarAppearance();
        // optShowRate(); // ReMarkor: no rating popup, ReMarkor is not on the Play Store

        // Setup viewpager
        _sectionsAdapter = new SectionsPagerAdapter(getSupportFragmentManager());
        _viewPager.setAdapter(_sectionsAdapter);
        // Keep created fragments alive, but only realize them once the user visits.
        _viewPager.setOffscreenPageLimit(_bottomNav.getMenu().size());
        _bottomNav.setOnItemSelectedListener((item) -> {
            final int itemId = item.getItemId();
            if (itemId == R.id.nav_quicknote) {
                showLargeFileOpenToastIfNeeded(_appSettings.getQuickNoteFile());
            } else if (itemId == R.id.nav_todo) {
                showLargeFileOpenToastIfNeeded(_appSettings.getTodoFile());
            }
            final int pos = tabIdToPos(item.getItemId());
            _sectionsAdapter.ensureRealized(pos);
            _viewPager.setCurrentItem(pos);
            return true;
        });

        reduceViewpagerSwipeSensitivity();

        // noinspection PointlessBooleanExpression - Send Test intent
        if (BuildConfig.IS_TEST_BUILD && false) {
            DocumentActivity.launch(this, new File("/sdcard/Documents/mordor/aa-beamer.md"), true, null);
        }

        _cu.applySpecialLaunchersVisibility(this, _appSettings.isSpecialFileLaunchersEnabled());
        ReMarkorIcons.apply(this, ReMarkorIcons.selected(_appSettings)); // ReMarkor: also after a settings import

        // Determine start folder
        final File fallback = _appSettings.getFolderToLoadByMenuId(_appSettings.getAppStartupFolderMenuId());
        final Intent intent = getIntent();
        _startFolder = MarkorContextUtils.getValidIntentFile(intent, fallback);
        if (!GsFileUtils.isDirectory(_startFolder)) {
            _showFile = _startFolder;
            _startFolder = _startFolder.getParentFile();
        }
        if (!GsFileUtils.isDirectory(_startFolder)) {
            _startFolder = _appSettings.getNotebookDirectory();
        }
    }

    @Override
    public void onActivityFirstTimeVisible() {
        super.onActivityFirstTimeVisible();
        // Switch to tab if specific folder _not_ requested, and not recreating from saved instance
        final int startTab = _appSettings.getAppStartupTab();
        if (startTab != R.id.nav_notebook && MarkorContextUtils.getValidIntentFile(getIntent(), null) == null) {
            _viewPager.postDelayed(() -> _viewPager.setCurrentItem(tabIdToPos(startTab)), 100);
        }
    }

    @Override
    public Integer getNewNavigationBarColor() {
        return _appSettings.getConfiguredBarBackgroundColor();
    }

    @Override
    public void onSaveInstanceState(@NonNull final Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(SAVESTATE_ZEN_TAB, _zenTab); // ReMarkor

        // Save references to fragments
        try {
            final FragmentManager manager = getSupportFragmentManager();
            // Put and get notebook first. Most important for correct operation.
            manager.putFragment(outState, Integer.toString(R.id.nav_notebook), _notebook);
            manager.putFragment(outState, Integer.toString(R.id.nav_quicknote), _quicknote);
            manager.putFragment(outState, Integer.toString(R.id.nav_todo), _todo);
            manager.putFragment(outState, Integer.toString(R.id.nav_more), _more);
        } catch (NullPointerException | IllegalStateException ignored) {
            Log.d(MainActivity.class.getName(), "Child fragments null in onSaveInstanceState()");
        }
    }

    @Override
    public void onRestoreInstanceState(final Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);

        if (savedInstanceState == null) {
            return;
        }

        _zenTab = savedInstanceState.getInt(SAVESTATE_ZEN_TAB, -1); // ReMarkor
        findViewById(R.id.appbar).setVisibility(_zenTab >= 0 ? View.GONE : View.VISIBLE); // ReMarkor

        // Get back references to fragments
        try {
            final FragmentManager manager = getSupportFragmentManager();
            _notebook = (GsFileBrowserFragment) manager.getFragment(savedInstanceState, Integer.toString(R.id.nav_notebook));
            _quicknote = (DocumentEditAndViewFragment) manager.getFragment(savedInstanceState, Integer.toString(R.id.nav_quicknote));
            _todo = (DocumentEditAndViewFragment) manager.getFragment(savedInstanceState, Integer.toString(R.id.nav_todo));
            _more = (MoreFragment) manager.getFragment(savedInstanceState, Integer.toString(R.id.nav_more));

            if (_sectionsAdapter != null) {
                _sectionsAdapter.restoreFragment(tabIdToPos(R.id.nav_notebook));
                _sectionsAdapter.restoreFragment(tabIdToPos(R.id.nav_quicknote));
                _sectionsAdapter.restoreFragment(tabIdToPos(R.id.nav_todo));
                _sectionsAdapter.restoreFragment(tabIdToPos(R.id.nav_more));
            }

            final NewFileDialog nf = (NewFileDialog) manager.findFragmentByTag(NewFileDialog.FRAGMENT_TAG);
            if (nf != null) {
                nf.setCallback(this::newItemCallback);
            }

        } catch (NullPointerException | IllegalStateException ignored) {
            Log.d(MainActivity.class.getName(), "Child fragment not found in onRestoreInstanceState()");
        }
    }

    // Reduces swipe sensitivity
    // Inspired by https://stackoverflow.com/a/72067439
    private void reduceViewpagerSwipeSensitivity() {
        final int SLOP_MULTIPLIER = 4;
        try {
            final Field ff = ViewPager2.class.getDeclaredField("mRecyclerView");
            ff.setAccessible(true);
            final RecyclerView recyclerView = (RecyclerView) ff.get(_viewPager);
            // Set a constant so we don't continuously reduce this value with every call
            recyclerView.setScrollingTouchSlop(RecyclerView.TOUCH_SLOP_PAGING);
            final Field touchSlopField = RecyclerView.class.getDeclaredField("mTouchSlop");
            touchSlopField.setAccessible(true);
            final int touchSlop = (int) touchSlopField.get(recyclerView);
            touchSlopField.set(recyclerView, touchSlop * SLOP_MULTIPLIER);
        } catch (Exception e) {
            Log.d(MainActivity.class.getName(), e.getMessage());
        }
    }

    @Override
    protected void onNewIntent(final Intent intent) {
        super.onNewIntent(intent);
        final File file = MarkorContextUtils.getValidIntentFile(intent, null);
        if (_notebook != null && file != null) {
            hideKeyboard();
            _viewPager.setCurrentItem(tabIdToPos(R.id.nav_notebook), false);
            if (GsFileUtils.isDirectory(file)) {
                _notebook.getAdapter().setCurrentFolder(file);
            } else {
                _notebook.getAdapter().showFile(file);
            }
            _notebook.setReloadRequiredOnResume(false);
        }
    }

    public static void launch(final Activity activity, final File file, final boolean finishfromActivity) {
        if (activity != null && file != null) {
            final Intent intent = new Intent(activity, MainActivity.class);
            intent.putExtra(Document.EXTRA_FILE, file);
            // intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            GsContextUtils.instance.animateToActivity(activity, intent, finishfromActivity, null);
        }
    }

    private void optShowRate() {
        try {
            new com.pixplicity.generate.Rate.Builder(this)
                    .setTriggerCount(4)
                    .setMinimumInstallTime((int) TimeUnit.MINUTES.toMillis(30))
                    .setFeedbackAction(() -> _cu.showGooglePlayEntryForThisApp(MainActivity.this))
                    .build().count().showRequest();
        } catch (Exception ignored) {
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        super.onOptionsItemSelected(item);
        if (item.getItemId() == R.id.action_settings) {
            _cu.animateToActivity(this, SettingsActivity.class, false, null);
            return true;
        }
        return false;
    }

    @Override
    public boolean onCreateOptionsMenu(final Menu menu) {
        getMenuInflater().inflate(R.menu.main__menu, menu);
        menu.findItem(R.id.action_settings).setVisible(_appSettings.isShowSettingsOptionInMainToolbar());

        _cu.tintMenuItems(menu, true, _appSettings.getBarForegroundColor());
        ReMarkorMenus.tintPopupIcons(this, menu); // ReMarkor
        _cu.setSubMenuIconsVisibility(menu, true);
        return true;
    }

    @Override
    protected void onResume() {
        super.onResume();
        StoragePermissionActivity.requestPermissions(this);

        if (_appSettings.isRecreateMainRequired()) {
            // recreate(); // does not remake fragments
            final Intent intent = getIntent();
            overridePendingTransition(0, 0);
            intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
            finish();
            overridePendingTransition(0, 0);
            startActivity(intent);
        }

        _cu.setKeepScreenOn(this, _appSettings.isKeepScreenOn());
        applyMainBottomTabBarAppearance();
        updateQuickAccessButton(_viewPager.getCurrentItem()); // ReMarkor: the setting may have changed
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP && _appSettings.isMultiWindowEnabled()) {
            setTaskDescription(new ActivityManager.TaskDescription(getString(R.string.app_name)));
        }

        // Show changelog etc.
        try {
            if (_appSettings.isAppCurrentVersionFirstStart(true)) {
                // ReMarkor: only the ReMarkor changelog. Licenses and the Markor changelog are in the Others tab
                final String html = GsSimpleMarkdownParser.get().parse(getResources().openRawResource(R.raw.remarkor_changelog),
                        "", GsSimpleMarkdownParser.FILTER_ANDROID_TEXTVIEW).getHtml();
                _cu.showDialogWithHtmlTextView(this, R.string.remarkor_changelog, html);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onPostResume() {
        super.onPostResume();
    }

    // ReMarkor: there is no circle behind the selected icon while the tab titles are shown
    private boolean isBottomBarCircleShown() {
        return !_appSettings.isMainBottomBarTabTitlesShown()
                && _appSettings.getBool(R.string.pref_key__accent_backdrop, true);
    }

    private void applyMainBottomTabBarAppearance() {
        if (_bottomNav == null) {
            return;
        }

        final boolean showTabTitles = _appSettings.isMainBottomBarTabTitlesShown();
        final int barColor = _appSettings.getConfiguredBarBackgroundColor();

        _bottomIndicator.setBarColor(barColor);
        if (_appSettings.isHeaderShadowOff()) { // ReMarkor: no shadow above the bottom bar either
            _bottomNav.setElevation(0f);
        }
        // ReMarkor: the selected icon takes the accent, the others are readable on the bar color.
        // On the circle of a colored bar, the selected icon takes the bar color instead.
        final boolean onColoredCircle = !_appSettings.isFlatTopBottomBarColorEnabled() && isBottomBarCircleShown();
        final int[][] states = {{android.R.attr.state_checked}, {}};
        final ColorStateList iconColors = new ColorStateList(states, new int[]{
                onColoredCircle ? barColor : ContextCompat.getColor(this, R.color.accent), _appSettings.getBarForegroundColor()});
        _bottomNav.setItemIconTintList(iconColors);
        _bottomNav.setItemTextColor(iconColors);
        // Items stay see-through, so the circle in the bar background shows
        _bottomNav.setItemBackground(new ColorDrawable(Color.TRANSPARENT));
        _bottomNav.setLabelVisibilityMode(showTabTitles
                ? NavigationBarView.LABEL_VISIBILITY_LABELED
                : NavigationBarView.LABEL_VISIBILITY_UNLABELED);
        applyMainBottomTabBarMinHeight(showTabTitles);
    }

    private void applyMainBottomTabBarMinHeight(final boolean showTabTitles) {
        final int minHeight = getResources().getDimensionPixelSize(showTabTitles
                ? R.dimen.main_bottom_bar_min_height_labeled
                : R.dimen.main_bottom_bar_min_height_unlabeled);
        if (_bottomNav.getMinimumHeight() != minHeight) {
            _bottomNav.setMinimumHeight(minHeight);
        }
    }

    // Cycle between recent, favourite, and current
    public boolean onLongClickFab(View view) {
        if (_notebook != null) {
            final File current = _notebook.getCurrentFolder();
            final File dest;
            if (GsFileBrowserListAdapter.VIRTUAL_STORAGE_RECENTS.equals(current)) {
                dest = GsFileBrowserListAdapter.VIRTUAL_STORAGE_ROOT;
            } else if (GsFileBrowserListAdapter.VIRTUAL_STORAGE_ROOT.equals(current)) {
                if (_quickSwitchPrevFolder != null) {
                    dest = _quickSwitchPrevFolder;
                } else {
                    dest = GsFileBrowserListAdapter.VIRTUAL_STORAGE_RECENTS;
                }
            } else {
                _quickSwitchPrevFolder = current;
                dest = GsFileBrowserListAdapter.VIRTUAL_STORAGE_ROOT;
            }
            _notebook.getAdapter().setCurrentFolder(dest);
        }
        return true;
    }

    public void onClickFab(final View view) {
        if (_notebook == null || _notebook.getAdapter() == null) {
            return;
        }

        if (!_notebook.getAdapter().isCurrentFolderWriteable()) {
            _notebook.getAdapter().setCurrentFolder(_appSettings.getNotebookDirectory());
            return;
        }

        if (view.getId() == R.id.fab_add_new_item) {
            if (_cu.isUnderStorageAccessFolder(this, _notebook.getCurrentFolder(), true) && _cu.getStorageAccessFrameworkTreeUri(this) == null) {
                _cu.showMountSdDialog(this);
                return;
            }

            NewFileDialog.newInstance(_notebook.getCurrentFolder(), true, this::newItemCallback)
                    .show(getSupportFragmentManager(), NewFileDialog.FRAGMENT_TAG);
        }
    }

    private void newItemCallback(final File file) {
        if (file.isFile()) {
            DocumentActivity.launch(MainActivity.this, file, false, null);
        }
        if (_notebook != null && _notebook.getAdapter() != null) {
            _notebook.getAdapter().showFile(file);
        }
    }

    private void showLargeFileOpenToastIfNeeded(final File file) {
        final long LARGE_FILE_TOAST_THRESHOLD_BYTES = 128L * 1024L;

        // Check if file is large and if true show a toast notification for user to wait
        if (file != null && file.isFile() && !FormatRegistry.CONVERTER_EMBEDBINARY.isFileOutOfThisFormat(file)) {
            final long fileBytes = file.length();
            if (fileBytes > LARGE_FILE_TOAST_THRESHOLD_BYTES) {
                final String readableSize = GsFileUtils.getReadableFileSize(fileBytes, true);
                Toast.makeText(this, getString(R.string.loading_large_file_may_take_a_moment_witharg, readableSize), Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    public void onBackPressed() {
        if (_zenTab >= 0) { // ReMarkor
            setZenMode(false);
            return;
        }

        // Check if fragment handled back press
        final GsFragmentBase<?, ?> frag = getPosFragment(getCurrentPos());
        if (frag == null || !frag.onBackPressed()) {
            super.onBackPressed();
        }
    }

    public String getFileBrowserTitle() {
        final File file = _notebook != null ? _notebook.getCurrentFolder() : null;
        if (file != null && !_appSettings.getNotebookDirectory().equals(file)) {
            return "> " + file.getName();
        } else {
            return getString(R.string.app_name);
        }
    }

    public int tabIdToPos(final int id) {
        if (id == R.id.nav_notebook) return 0;
        if (id == R.id.nav_todo) return 1;
        if (id == R.id.nav_quicknote) return 2;
        if (id == R.id.nav_more) return 3;
        return 0;
    }

    public int tabIdFromPos(final int pos) {
        return _bottomNav.getMenu().getItem(pos).getItemId();
    }

    public int getCurrentPos() {
        return _viewPager.getCurrentItem();
    }

    public String getPosTitle(final int pos) {
        if (pos == 0) return getFileBrowserTitle();
        if (pos == 1) return getString(R.string.todo);
        if (pos == 2) return getString(R.string.quicknote);
        if (pos == 3) return getString(R.string.more);
        return "";
    }

    public GsFragmentBase<?, ?> getPosFragment(final int pos) {
        if (pos == 0) return _notebook;
        if (pos == 1) return _todo;
        if (pos == 2) return _quicknote;
        if (pos == 3) return _more;
        return null;
    }

    /**
     * Restores the default toolbar. Used when changing the tab or moving to another activity
     * while {@link GsFileBrowserFragment} action mode is active (e.g. when renaming a file)
     */
    private void restoreDefaultToolbar() {
        GsFileBrowserFragment wrFragment = getNotebook();
        if (wrFragment != null) {
            wrFragment.clearSelection();
        }
    }

    public void hideKeyboard() {
        if (_quicknote != null) {
            _cu.showSoftKeyboard(this, false, _quicknote.getEditor());
        }
        if (_todo != null) {
            _cu.showSoftKeyboard(this, false, _todo.getEditor());
        }
    }

    @Override
    public boolean isZenMode() { // ReMarkor
        return _zenTab >= 0;
    }

    @Override
    public DocumentEditAndViewFragment shownEditor() { // ReMarkor
        final Object fragment = getPosFragment(getCurrentPos());
        return fragment instanceof DocumentEditAndViewFragment ? (DocumentEditAndViewFragment) fragment : null;
    }

    @Override
    public boolean canZenMode() { // ReMarkor
        return _appSettings.isZenModeOptionShown() && getPosFragment(getCurrentPos()) instanceof DocumentEditAndViewFragment;
    }

    @Override
    public void setZenMode(final boolean enabled) { // ReMarkor
        if (enabled) {
            Toast.makeText(this, R.string.zen_mode_hint, Toast.LENGTH_SHORT).show();
        }
        _zenTab = enabled ? getCurrentPos() : -1;
        findViewById(R.id.appbar).setVisibility(enabled ? View.GONE : View.VISIBLE);
        net.gsantner.markor.util.ReMarkorUltraZen.apply(this, enabled); // ReMarkor
    }

    @Override
    public void onWindowFocusChanged(final boolean hasFocus) { // ReMarkor: dialogs bring the system bars back
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            net.gsantner.markor.util.ReMarkorUltraZen.apply(this, _zenTab >= 0);
        }
    }

    public void onViewPagerPageSelected(final int pos) {
        endShortcutRotation(); // ReMarkor

        // Leaving the tab ends zen mode
        if (_zenTab >= 0 && _zenTab != pos) { // ReMarkor
            setZenMode(false);
        }
        _bottomNav.getMenu().getItem(pos).setChecked(true);
        _bottomIndicator.select(_bottomNav.getMenu().getItem(pos).getItemId());
        if (_sectionsAdapter != null) {
            _sectionsAdapter.ensureRealized(pos);
        }

        if (pos == tabIdToPos(R.id.nav_notebook)) {
            _fab.show();
            hideKeyboard();
        } else {
            _fab.hide();
        }
        updateQuickAccessButton(pos); // ReMarkor

        setTitle(getPosTitle(pos));
    }

    // ReMarkor: the Quick access button shows with the add button, and only while the feature is on
    private void updateQuickAccessButton(final int pos) {
        if (_quickAccess != null) {
            final boolean shown = pos == tabIdToPos(R.id.nav_notebook) && ReMarkorBookmarks.of(_appSettings).isEnabled();
            _quickAccess.setVisibility(shown ? View.VISIBLE : View.GONE);
        }
    }

    // ReMarkor: bookmarks and recently opened files. A file opens in the editor, a folder in the notebook.
    private void showQuickAccess() {
        QuickAccessDialog.show(this, target -> {
            if (target.isDirectory()) {
                if (_notebook != null && _notebook.getAdapter() != null) {
                    _notebook.getAdapter().setCurrentFolder(target);
                }
            } else {
                DocumentActivity.launch(MainActivity.this, target, null, null);
            }
        });
    }

    // ReMarkor: holding the button opens the file opened last, or the list if the setting is off or there is none
    private boolean onLongClickQuickAccess() {
        final ReMarkorBookmarks bookmarks = ReMarkorBookmarks.of(_appSettings);
        final File last = bookmarks.doesLongPressOpenLast() ? bookmarks.lastOpened() : null;
        if (last != null) {
            DocumentActivity.launch(this, last, null, null);
        } else {
            showQuickAccess();
        }
        return true;
    }

    private GsFileBrowserOptions.Options _filesystemDialogOptions = null;

    @Override
    public GsFileBrowserOptions.Options getFilesystemFragmentOptions(GsFileBrowserOptions.Options existingOptions) {
        if (_filesystemDialogOptions == null) {
            _filesystemDialogOptions = MarkorFileBrowserFactory.prepareFsViewerOpts(this, false, new GsFileBrowserOptions.SelectionListenerAdapter() {

                @Override
                public void onFsViewerConfig(GsFileBrowserOptions.Options dopt) {
                    dopt.descModtimeInsteadOfParent = true;
                    dopt.rootFolder = _appSettings.getNotebookDirectory();
                    dopt.startFolder = _startFolder;
                    dopt.doSelectMultiple = dopt.doSelectFolder = dopt.doSelectFile = true;
                    dopt.mountedStorageFolder = _cu.getStorageAccessFolder(MainActivity.this);
                }

                @Override
                public void onFsViewerDoUiUpdate(final GsFileBrowserListAdapter adapter) {
                    if (adapter != null && adapter.getCurrentFolder() != null && !TextUtils.isEmpty(adapter.getCurrentFolder().getName())) {
                        _appSettings.setFileBrowserLastBrowsedFolder(adapter.getCurrentFolder());
                        if (getCurrentPos() == tabIdToPos(R.id.nav_notebook)) {
                            setTitle(getFileBrowserTitle());
                        }
                    }

                    if (_showFile != null && adapter != null) {
                        adapter.showFile(_showFile);
                        _showFile = null;
                    }
                }

                @Override
                public void onFsViewerSelected(String request, File file, final Integer lineNumber) {
                    showLargeFileOpenToastIfNeeded(file);
                    DocumentActivity.launch(MainActivity.this, file, null, lineNumber);
                }
            });
        }
        return _filesystemDialogOptions;
    }

    class SectionsPagerAdapter extends FragmentStateAdapter {
        private final boolean[] _realized;

        SectionsPagerAdapter(FragmentManager fragMgr) {
            super(fragMgr, MainActivity.this.getLifecycle());
            final int count = _bottomNav.getMenu().size();
            _realized = new boolean[count];
            _realized[_viewPager.getCurrentItem()] = true; // only the visible page is real at start
        }

        @NonNull
        @Override
        public Fragment createFragment(final int pos) {
            if (!_realized[pos]) {
                return new Fragment(); // placeholder, replaced when realized
            }
            final GsFragmentBase<?, ?> frag;
            final int id = tabIdFromPos(pos);
            if (id == R.id.nav_quicknote) {
                frag = _quicknote = DocumentEditAndViewFragment.newInstance(new Document(_appSettings.getQuickNoteFile()), -1, false);
            } else if (id == R.id.nav_todo) {
                frag = _todo = DocumentEditAndViewFragment.newInstance(new Document(_appSettings.getTodoFile()), -1, false);
            } else if (id == R.id.nav_more) {
                frag = _more = MoreFragment.newInstance();
            } else {
                frag = _notebook = GsFileBrowserFragment.newInstance();
            }
            frag.setMenuVisibility(false);
            return frag;
        }

        @Override
        public int getItemCount() {
            return _bottomNav.getMenu().size();
        }

        @Override
        public long getItemId(final int position) {
            return position * 2L + (_realized[position] ? 1 : 0);
        }

        @Override
        public boolean containsItem(final long itemId) {
            final int pos = (int) (itemId / 2L);
            if (pos < 0 || pos >= _realized.length) {
                return false;
            }
            final boolean realId = (itemId % 2L) == 1L;
            return _realized[pos] == realId;
        }

        void ensureRealized(final int pos) {
            if (pos < 0 || pos >= _realized.length || _realized[pos]) {
                return;
            }
            _realized[pos] = true;
            notifyItemChanged(pos);
        }

        void restoreFragment(final int pos) {
            if (pos < 0 || pos >= _realized.length) {
                return;
            }
            _realized[pos] = true;
        }
    }

    public GsFileBrowserFragment getNotebook() {
        return _notebook;
    }

    @Override
    protected void onPause() {
        super.onPause();
        WrMarkorWidgetProvider.updateLauncherWidgets();
        TodoWidgetProvider.updateTodoWidgets();
        FileWidgetProvider.updateFileWidgets();

        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_UNCHANGED |
                WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
    }

    @Override
    protected void onStop() {
        super.onStop();
        restoreDefaultToolbar();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        _cu.extractResultFromActivityResult(this, requestCode, resultCode, data);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        return super.onReceiveKeyPress(getPosFragment(getCurrentPos()), keyCode, event) ? true : super.onKeyDown(keyCode, event);
    }
}
