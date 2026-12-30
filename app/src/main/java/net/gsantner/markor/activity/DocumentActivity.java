/*#######################################################
 *
 *   Maintained 2017-2025 by Gregor Santner <gsantner AT mailbox DOT org>
 *   License of this file: Apache 2.0
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
#########################################################*/
package net.gsantner.markor.activity;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.Intent;
import android.graphics.Rect;
import android.graphics.RectF;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.Html;
import android.util.Log;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.FragmentManager;

import net.gsantner.markor.R;
import net.gsantner.markor.format.FormatRegistry;
import net.gsantner.markor.frontend.textview.TextViewUtils;
import net.gsantner.markor.model.AppSettings;
import net.gsantner.markor.model.Document;
import net.gsantner.markor.util.MarkorContextUtils;
import net.gsantner.opoc.format.GsTextUtils;
import net.gsantner.opoc.frontend.base.GsFragmentBase;
import net.gsantner.opoc.util.GsContextUtils;
import net.gsantner.opoc.util.GsFileUtils;

import java.io.File;
import java.lang.ref.WeakReference; // ReMarkor
import java.util.HashMap; // ReMarkor
import java.util.Map; // ReMarkor

import other.so.AndroidBug5497Workaround;

public class DocumentActivity extends MarkorBaseActivity implements ZenModeHost {
    private Toolbar _toolbar;
    private FragmentManager _fragManager;

    // ReMarkor: one window per file, and read-only windows
    public static final String EXTRA_READ_ONLY = "REMARKOR_READ_ONLY"; // ReMarkor
    private static final Map<String, WeakReference<DocumentActivity>> OPEN_WINDOWS = new HashMap<>();
    private String _windowKey;
    private File _windowFile;
    private boolean _readOnly;

    private static String windowKey(final File file, final boolean readOnly) {
        return GsFileUtils.getPath(file) + (readOnly ? "|ro" : "|rw"); // ReMarkor: the same path as Document.path, also for /sdcard/... and other aliases
    }

    /**
     * ReMarkor: if this file is already open in a window (of the same kind), bring that window to the front
     * instead of opening another one. Returns false if there is none, and a new window is needed.
     */
    private static boolean focusOpenWindow(final Activity from, final File file, final boolean readOnly, final Integer lineNumber) {
        final DocumentActivity existing = findOpenWindow(file, readOnly);
        if (existing == null) {
            return false;
        }
        if (existing == from) {
            existing.showLine(lineNumber);
            return true;
        }
        final DocumentActivity partner = findOpenWindow(file, !readOnly);
        if (partner != null && partner != from) {
            // Both the normal and the read-only window of this file are open: leave them as they are, do not break up the pair
            Toast.makeText(from, R.string.file_is_open_in_pair, Toast.LENGTH_SHORT).show();
            existing.showLine(lineNumber);
            return true;
        }
        if (existing.isInSplitScreen()) {
            // In split screen: say so, do not move it
            Toast.makeText(from, R.string.file_is_open_in_split_screen, Toast.LENGTH_SHORT).show();
            existing.showLine(lineNumber);
            return true;
        }
        if (moveTaskToFront(from, existing)) {
            existing.showLine(lineNumber);
            return true;
        }
        return false;
    }

    public static boolean hasOpenWindow(final File file, final boolean readOnly) {
        return file != null && findOpenWindow(file, readOnly) != null;
    }

    // The "rw" marker of a window depends on whether the file has a read-only window, so it is updated when one comes or goes
    private void refreshPartnerTitle(final File file) {
        final DocumentActivity partner = findOpenWindow(file, !_readOnly);
        if (partner != null && partner != this) {
            final GsFragmentBase<?, ?> frag = partner.getCurrentVisibleFragment();
            if (frag instanceof DocumentEditAndViewFragment) {
                ((DocumentEditAndViewFragment) frag).updateWindowTitle();
            }
        }
    }

    private static DocumentActivity findOpenWindow(final File file, final boolean readOnly) {
        final DocumentActivity window;
        synchronized (OPEN_WINDOWS) {
            final WeakReference<DocumentActivity> ref = OPEN_WINDOWS.get(windowKey(file, readOnly));
            window = ref != null ? ref.get() : null;
        }
        return (window == null || window.isFinishing() || window.isDestroyed()) ? null : window;
    }

    private static boolean moveTaskToFront(final Activity from, final DocumentActivity window) {
        try {
            final ActivityManager manager = (ActivityManager) from.getSystemService(ACTIVITY_SERVICE);
            for (final ActivityManager.AppTask task : manager.getAppTasks()) {
                final ActivityManager.RecentTaskInfo info = task.getTaskInfo();
                final int id = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q ? info.taskId : info.id;
                if (id == window.getTaskId()) {
                    task.moveToFront();
                    return true;
                }
            }
        } catch (Exception e) {
            Log.w(DocumentActivity.class.getName(), "Could not switch to the open window", e);
        }
        return false;
    }

    // ReMarkor: this window is in split screen (or another multi-window mode). It is not moved then, because Android
    // could break up the split screen. Whether it is visible at the moment does not matter
    private boolean isInSplitScreen() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && isInMultiWindowMode();
    }

    private void showLine(final Integer lineNumber) {
        final GsFragmentBase<?, ?> frag = getCurrentVisibleFragment();
        if (lineNumber != null && frag instanceof DocumentEditAndViewFragment) {
            TextViewUtils.selectLines(((DocumentEditAndViewFragment) frag).getEditor(), lineNumber);
        }
    }

    private void registerWindow(final File file) {
        final String oldKey = _windowKey;
        _windowKey = windowKey(file, _readOnly);
        synchronized (OPEN_WINDOWS) {
            if (oldKey != null && !oldKey.equals(_windowKey)) { // This window now shows another file
                final WeakReference<DocumentActivity> ref = OPEN_WINDOWS.get(oldKey);
                if (ref != null && ref.get() == this) {
                    OPEN_WINDOWS.remove(oldKey);
                }
            }
            OPEN_WINDOWS.put(_windowKey, new WeakReference<>(this));
        }
        _windowFile = file;
        refreshPartnerTitle(file);
    }

    /** ReMarkor: opens the file in a separate window that starts in the raw text view and cannot be edited. */
    public static void launchReadOnly(final Activity activity, final File file, final Integer lineNumber) {
        if (activity == null || file == null || !file.isFile()) {
            return;
        }
        if (focusOpenWindow(activity, file, true, lineNumber)) {
            return;
        }
        final Intent intent = new Intent(activity, DocumentActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_DOCUMENT | Intent.FLAG_ACTIVITY_MULTIPLE_TASK);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            intent.addFlags(Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT); // Next to this one in split screen
        }
        intent.putExtra(Document.EXTRA_FILE, file);
        intent.putExtra(EXTRA_READ_ONLY, true);
        if (lineNumber != null) {
            intent.putExtra(Document.EXTRA_FILE_LINE_NUMBER, lineNumber);
        }
        activity.startActivity(intent);
    }

    private static final String SAVESTATE_ZEN_MODE = "SAVESTATE_ZEN_MODE"; // ReMarkor
    private boolean _isZenMode; // ReMarkor

    public static void launch(final Activity activity, final Intent rawIntent) {
        if (activity == null || rawIntent == null) {
            return;
        }

        final Intent intent = DocumentActivity.normalizeIntent(rawIntent, activity);
        final File file = (File) intent.getSerializableExtra(Document.EXTRA_FILE);
        final Integer lineNumber = intent.hasExtra(Document.EXTRA_FILE_LINE_NUMBER) ? intent.getIntExtra(Document.EXTRA_FILE_LINE_NUMBER, -1) : null;
        final Boolean doPreview = intent.hasExtra(Document.EXTRA_DO_PREVIEW) ? intent.getBooleanExtra(Document.EXTRA_DO_PREVIEW, false) : null;
        launch(activity, file, doPreview, lineNumber);
    }

    public static void launch(final Activity activity, final Uri uri) {
        if (activity == null || uri == null) {
            return;
        }

        launch(activity, new Intent(Intent.ACTION_VIEW, uri));
    }

    public static void launch(
            final Activity activity,
            final File file,
            final Boolean doPreview,
            final Integer lineNumber
    ) {
        launch(activity, file, doPreview, lineNumber, false);
    }

    private static void launch(
            final Activity activity,
            final File file,
            final Boolean doPreview,
            final Integer lineNumber,
            final boolean forceOpenInThisApp
    ) {
        if (activity == null || file == null) {
            return;
        }

        if (GsFileUtils.getFilenameExtension(file).equals(".apk")) {
            GsContextUtils.instance.requestApkInstallation(activity, file);
            return;
        }

        if (!forceOpenInThisApp && file.isFile() && !FormatRegistry.isFileSupported(file)) {
            askUserIfWantsToOpenFileInThisApp(activity, file);
            return;
        }

        final AppSettings as = AppSettings.get(activity);

        final Intent intent;
        if (GsFileUtils.isDirectory(file)) {
            intent = new Intent(activity, MainActivity.class);
        } else {
            // ReMarkor: a file that is already open in a window is not opened again, that window comes forward
            if (as.isMultiWindowEnabled() && focusOpenWindow(activity, file, false, lineNumber)) {
                return;
            }
            intent = new Intent(activity, DocumentActivity.class);

            final boolean lollipop = Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP;
            final boolean fromDocumentActivity = activity instanceof DocumentActivity;
            final boolean isMultiWindow = as.isMultiWindowEnabled();
            if (lollipop && isMultiWindow) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_DOCUMENT | Intent.FLAG_ACTIVITY_MULTIPLE_TASK);
            } else if (isMultiWindow) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_MULTIPLE_TASK);
            } else if (lollipop && !fromDocumentActivity) {
                // So we can potentially not open duplicate documents
                intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
            }

            if (lineNumber != null) {
                intent.putExtra(Document.EXTRA_FILE_LINE_NUMBER, lineNumber);
            }

            if (doPreview != null) {
                intent.putExtra(Document.EXTRA_DO_PREVIEW, doPreview);
            }
        }

        intent.putExtra(Document.EXTRA_FILE, file);

        activity.startActivity(intent);
    }

    public static void askUserIfWantsToOpenFileInThisApp(final Activity activity, final File file) {
        if (!FormatRegistry.isExternalFile(file) && GsFileUtils.isContentsPlainText(file)) {
            new AlertDialog.Builder(activity, R.style.Theme_AppCompat_DayNight_Dialog_Rounded)
                    .setTitle(R.string.open_with)
                    .setMessage(R.string.selected_file_may_be_a_textfile_want_to_open_in_editor)
                    .setIcon(R.drawable.ic_open_in_browser_black_24dp)
                    .setPositiveButton(R.string.app_name, (dialog1, which) -> DocumentActivity.launch(activity, file, null, null, true))
                    .setNegativeButton(R.string.other, (dialog1, which) -> new MarkorContextUtils(activity).viewFileInOtherApp(activity, file, null))
                    .create()
                    .show();
        } else {
            new MarkorContextUtils(activity).viewFileInOtherApp(activity, file, null);
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        StoragePermissionActivity.requestPermissions(this);
        AppSettings.clearDebugLog();
        setContentView(R.layout.document__activity);
        _toolbar = findViewById(R.id.toolbar);

        if (_appSettings.isHideSystemStatusbar()) {
            AndroidBug5497Workaround.assistActivity(this);
        }

        setSupportActionBar(findViewById(R.id.toolbar));
        _fragManager = getSupportFragmentManager();
        _isZenMode = savedInstanceState != null && savedInstanceState.getBoolean(SAVESTATE_ZEN_MODE, false); // ReMarkor
        setZenMode(_isZenMode); // ReMarkor

        handleLaunchingIntent(getIntent());
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putBoolean(SAVESTATE_ZEN_MODE, _isZenMode); // ReMarkor
        super.onSaveInstanceState(outState);
    }

    @Override
    public boolean isZenMode() { // ReMarkor
        return _isZenMode;
    }

    @Override
    public DocumentEditAndViewFragment shownEditor() { // ReMarkor
        final Object fragment = getCurrentVisibleFragment();
        return fragment instanceof DocumentEditAndViewFragment ? (DocumentEditAndViewFragment) fragment : null;
    }

    @Override
    public boolean canZenMode() { // ReMarkor
        return _appSettings.isZenModeOptionShown() && getCurrentVisibleFragment() instanceof DocumentEditAndViewFragment;
    }

    @Override
    public void setZenMode(final boolean enabled) { // ReMarkor
        if (enabled && !_isZenMode) {
            Toast.makeText(this, R.string.zen_mode_hint, Toast.LENGTH_SHORT).show();
        }
        _isZenMode = enabled;
        findViewById(R.id.document__appbar).setVisibility(enabled ? View.GONE : View.VISIBLE);
        net.gsantner.markor.util.ReMarkorUltraZen.apply(this, enabled); // ReMarkor
    }

    @Override
    public void onWindowFocusChanged(final boolean hasFocus) { // ReMarkor: dialogs bring the system bars back
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            net.gsantner.markor.util.ReMarkorUltraZen.apply(this, _isZenMode);
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        handleLaunchingIntent(intent);
    }

    private void handleLaunchingIntent(final Intent rawIntent) {
        if (rawIntent == null) return;

        final Intent intent = normalizeIntent(rawIntent, this);
        final String intentAction = intent.getAction();

        // Pull the file from the intent
        // -----------------------------------------------------------------------
        final File file = (File) intent.getSerializableExtra(Document.EXTRA_FILE);

        final boolean intentIsSend = Intent.ACTION_SEND.equals(intentAction) || Intent.ACTION_SEND_MULTIPLE.equals(intentAction);

        if (intentIsSend) {
            showShareInto(intent);
            return;
        } else if (Intent.ACTION_PROCESS_TEXT.equals(intentAction) && intent.hasExtra(Intent.EXTRA_PROCESS_TEXT)) {
            intent.putExtra(Intent.EXTRA_TEXT, intent.getStringExtra("android.intent.extra.PROCESS_TEXT"));
            showShareInto(intent);
            return;
        }

        // Decide what to do with the file
        // -----------------------------------------------------------------------
        if (file == null || !_cu.canWriteFile(this, file, false, true)) {
            showNotSupportedMessage();
        } else {
            // Open in editor/viewer
            final Document doc = new Document(file);
            _readOnly = intent.getBooleanExtra(EXTRA_READ_ONLY, false); // ReMarkor
            final Integer startLine;
            if (intent.hasExtra(Document.EXTRA_FILE_LINE_NUMBER)) {
                startLine = intent.getIntExtra(Document.EXTRA_FILE_LINE_NUMBER, -1);
            } else {
                startLine = null;
            }

            // Start in a specific mode if required. Otherwise let the fragment decide
            final Boolean startInPreview;
            if (intent.hasExtra(Document.EXTRA_DO_PREVIEW)) {
                startInPreview = intent.getBooleanExtra(Document.EXTRA_DO_PREVIEW, false);
            } else if (file.getName().startsWith("index.")) {
                startInPreview = true;
            } else {
                startInPreview = null;
            }

            // Three cases
            // 1. We have an editor open and it is the same document - show the requested line
            // 2. We have an editor open and it is a different document - open the new document
            // 3. We do not have a current fragment - open the document here
            final GsFragmentBase<?, ?> frag = getCurrentVisibleFragment();
            if (frag != null) {
                if (frag instanceof DocumentEditAndViewFragment) {
                    final DocumentEditAndViewFragment editFrag = (DocumentEditAndViewFragment) frag;
                    if (editFrag.getDocument().path.equals(doc.path)) {
                        registerWindow(file); // ReMarkor
                        if (startLine != null) {
                            // Same document requested, show the requested line
                            TextViewUtils.selectLines(editFrag.getEditor(), startLine);
                        }
                    } else {
                        // Current document is different - launch the new document
                        launch(this, file, startInPreview, startLine);
                    }
                } else {
                    // Current fragment is not an editor - launch the new document
                    launch(this, file, startInPreview, startLine);
                }
            } else {
                // No fragment open - open the document
                registerWindow(file); // ReMarkor
                showFragment(DocumentEditAndViewFragment.newInstance(doc, startLine, startInPreview, _readOnly));
            }
        }
    }

    private static Intent normalizeIntent(final Intent rawIntent, final Activity activity) {
        final Intent intent = new Intent(rawIntent);
        final Uri uri = intent.getData();

        if (!intent.hasExtra(Document.EXTRA_FILE)) {
            final File file = MarkorContextUtils.getIntentFile(intent, activity);
            if (file != null) {
                intent.putExtra(Document.EXTRA_FILE, file.getAbsoluteFile());
            }
        }

        if (!intent.hasExtra(Document.EXTRA_FILE_LINE_NUMBER) && uri != null) {
            final Integer lineNumber = parseNormalizedLine(uri);
            if (lineNumber != null) {
                intent.putExtra(Document.EXTRA_FILE_LINE_NUMBER, lineNumber);
            }
        }

        if (!intent.hasExtra(Document.EXTRA_DO_PREVIEW) && uri != null) {
            final String view = uri.getQueryParameter("view");
            if (view != null) {
                final Boolean doPreview = GsTextUtils.tryParseBool(view);
                if (doPreview != null) {
                    intent.putExtra(Document.EXTRA_DO_PREVIEW, doPreview);
                }
            }
        }

        return intent;
    }

    private static Integer parseNormalizedLine(final Uri uri) {
        final String line = uri != null ? uri.getQueryParameter("line") : null;
        if (line == null) {
            return null;
        }

        final int lineNumber = GsTextUtils.tryParseInt(line, -1);
        return lineNumber >= -1 ? lineNumber : null;
    }

    private void showNotSupportedMessage() {
        final String notSupportedMessage = (getString(R.string.filemanager_doesnot_supply_required_data__appspecific) + "\n\n" + getString(R.string.sync_to_local_folder_notice)).replace("\n", "<br/>");
        new AlertDialog.Builder(this, R.style.Theme_AppCompat_DayNight_Dialog_Rounded)
                .setMessage(Html.fromHtml(notSupportedMessage))
                .setNegativeButton(R.string.more_info, (di, i) -> _cu.openWebpageInExternalBrowser(this, getString(R.string.sync_client_support_issue_url)))
                .setPositiveButton(android.R.string.ok, null)
                .setOnDismissListener((dialogInterface) -> finish())
                .create().show();
    }

    private final RectF point = new RectF(0, 0, 0, 0);
    private static final int SWIPE_MIN_DX = 150;
    private static final int SWIPE_MAX_DY = 90;

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        if (_appSettings.isSwipeToChangeMode() && _appSettings.isEditorLineBreakingEnabled() && getCurrentVisibleFragment() instanceof DocumentEditAndViewFragment) {
            try {
                Rect activityVisibleSize = new Rect();
                getWindow().getDecorView().getWindowVisibleDisplayFrame(activityVisibleSize);

                final int headerBottom = _isZenMode ? 0 : _toolbar.getBottom(); // ReMarkor
                if (event.getAction() == MotionEvent.ACTION_DOWN && event.getY() > (headerBottom + _cu.convertDpToPx(this, 8)) & event.getY() < (activityVisibleSize.bottom - _cu.convertDpToPx(this, 52))) {
                    point.set(event.getX(), event.getY(), 0, 0);
                } else if (event.getAction() == MotionEvent.ACTION_UP) {
                    point.set(point.left, point.top, event.getX(), event.getY());
                    if (Math.abs(point.width()) > SWIPE_MIN_DX && Math.abs(point.height()) < SWIPE_MAX_DY) {
                        getCurrentVisibleFragment().getFragmentMenu().performIdentifierAction(R.id.action_preview_edit_toggle, 0);
                    }
                }
            } catch (Exception ignored) {
                // No fancy exception handling :P. Nothing to see here.
            }
        }
        try {
            return super.dispatchTouchEvent(event);
        } catch (Exception e) {
            Log.e(getClass().getName(), "Error in super.dispatchTouchEvent: " + e);
            return false;
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        _cu.extractResultFromActivityResult(this, requestCode, resultCode, data);
    }

    public void setTitle(final CharSequence title) {
        final ActionBar bar = getSupportActionBar();
        if (bar != null) {
            bar.setTitle(title);
        }
    }

    // ReMarkor: the name of this window in the recent apps, the file name
    private String _taskLabel;

    public void setDocumentTitle(final String title) {
        setDocumentTitle(title, title, 0, 0);
    }

    /**
     * ReMarkor: @param title what the header shows, @param taskLabel the name in the recent apps,
     * @param markerIcon icon shown before the title (the marker of a normal / read-only window), 0 for none
     */
    public void setDocumentTitle(final CharSequence title, final String taskLabel, @androidx.annotation.DrawableRes final int markerIcon, final int markerColor) {
        setTitle(title);
        if (_toolbar != null) {
            if (markerIcon == 0) {
                _toolbar.setLogo(null);
            } else {
                final android.graphics.drawable.Drawable icon = androidx.core.graphics.drawable.DrawableCompat.wrap(
                        androidx.core.content.ContextCompat.getDrawable(this, markerIcon).mutate());
                androidx.core.graphics.drawable.DrawableCompat.setTint(icon, markerColor);
                final int gap = (int) (8 * getResources().getDisplayMetrics().density);
                _toolbar.setLogo(new android.graphics.drawable.InsetDrawable(icon, 0, 0, gap, 0));
            }
        }
        _taskLabel = taskLabel;
        applyTaskLabel();
    }

    // Set again when the window comes and goes, so the recents always show the file name
    private void applyTaskLabel() {
        if (_taskLabel == null || (!_appSettings.isMultiWindowEnabled() && !_readOnly)) {
            return;
        }
        final int color = 0xFF000000 | _appSettings.getConfiguredBarBackgroundColor();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            setTaskDescription(new ActivityManager.TaskDescription.Builder().setLabel(_taskLabel).setPrimaryColor(color).build());
        } else {
            setTaskDescription(new ActivityManager.TaskDescription(_taskLabel, null, color));
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        applyTaskLabel();
    }

    // ReMarkor: this window is no longer there to switch to
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (_windowKey != null) {
            synchronized (OPEN_WINDOWS) {
                final WeakReference<DocumentActivity> ref = OPEN_WINDOWS.get(_windowKey);
                if (ref != null && ref.get() == this) {
                    OPEN_WINDOWS.remove(_windowKey);
                }
            }
            if (isFinishing() && _windowFile != null) {
                refreshPartnerTitle(_windowFile);
            }
        }
    }

    public void showShareInto(Intent intent) {
        setTitle(getString(R.string.share_into));
        showFragment(DocumentShareIntoFragment.newInstance(intent, this));
    }

    @Override
    protected void onResume() {
        super.onResume();
        _cu.setKeepScreenOn(this, _appSettings.isKeepScreenOn());
        applyTaskLabel(); // ReMarkor
    }

    @Override
    @SuppressWarnings("StatementWithEmptyBody")
    public void onBackPressed() {
        if (_isZenMode) { // ReMarkor
            setZenMode(false);
            return;
        }

        final int entryCount = _fragManager.getBackStackEntryCount();
        final GsFragmentBase<?, ?> top = getCurrentVisibleFragment();

        // We pop the stack to go back to the previous fragment
        // if the top fragment does not handle the back press
        // Doesn't actually get called as we have 1 fragment in the stack
        if (top != null && !top.onBackPressed() && entryCount > 1) {
            _fragManager.popBackStack();
            return;
        }

        // Handle in this activity
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            finishAndRemoveTask();
        } else {
            finish();
        }
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        return super.onReceiveKeyPress(getCurrentVisibleFragment(), keyCode, event) || super.onKeyDown(keyCode, event);
    }

    public GsFragmentBase<?, ?> showFragment(GsFragmentBase<?, ?> fragment) {
        if (fragment != getCurrentVisibleFragment()) {
            _fragManager.beginTransaction()
                    .replace(R.id.document__placeholder_fragment, fragment, fragment.getFragmentTag())
                    .commit();

            supportInvalidateOptionsMenu();
        }
        return fragment;
    }

    public synchronized GsFragmentBase<?, ?> getExistingFragment(final String fragmentTag) {
        return (GsFragmentBase<?, ?>) getSupportFragmentManager().findFragmentByTag(fragmentTag);
    }

    private GsFragmentBase<?, ?> getCurrentVisibleFragment() {
        return (GsFragmentBase<?, ?>) getSupportFragmentManager().findFragmentById(R.id.document__placeholder_fragment);
    }
}
