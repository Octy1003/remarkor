package net.gsantner.markor.activity;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.StyleSpan;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.StringRes;

import net.gsantner.markor.R;
import net.gsantner.markor.frontend.filebrowser.MarkorFileBrowserFactory;
import net.gsantner.markor.util.BackupUtils;
import net.gsantner.opoc.frontend.filebrowser.GsFileBrowserListAdapter;
import net.gsantner.opoc.frontend.filebrowser.GsFileBrowserOptions;
import net.gsantner.opoc.model.GsSharedPreferencesPropertyBackend;
import net.gsantner.opoc.util.GsFileUtils;

import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.util.Iterator;

/**
 * First start of ReMarkor: features, settings import, notes folder, optional tour.
 * Nothing is imported or created before the last button is pressed.
 */
public class OnboardingActivity extends MarkorBaseActivity {
    private static final String STATE_STEP = "step";
    private static final String STATE_IMPORT = "import";
    private static final String STATE_FOLDER = "folder";

    private static final int STEP_FEATURES = 0;
    private static final int STEP_IMPORT = 1;
    private static final int STEP_FOLDER = 2;
    private static final int STEP_DONE = 3;

    private int _step = STEP_FEATURES;
    private File _importFile;
    private File _chosenFolder;

    @Override
    protected void onCreate(final Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.onboarding__activity);

        if (savedInstanceState != null) {
            _step = savedInstanceState.getInt(STATE_STEP, STEP_FEATURES);
            _importFile = (File) savedInstanceState.getSerializable(STATE_IMPORT);
            _chosenFolder = (File) savedInstanceState.getSerializable(STATE_FOLDER);
        }

        findViewById(R.id.onboarding__back).setOnClickListener(v -> onBackPressed());
        findViewById(R.id.onboarding__next).setOnClickListener(v -> {
            if (_step < STEP_DONE) {
                _step++;
                showStep();
            } else {
                complete();
            }
        });
        findViewById(R.id.onboarding__action).setOnClickListener(v -> {
            if (_step == STEP_IMPORT) {
                chooseSettingsFile();
            } else if (_step == STEP_FOLDER) {
                chooseFolder();
            } else if (_step == STEP_DONE) {
                startActivity(new Intent(this, ReMarkorTourActivity.class));
            }
        });

        showStep();
    }

    @Override
    protected void onSaveInstanceState(final Bundle outState) {
        outState.putInt(STATE_STEP, _step);
        outState.putSerializable(STATE_IMPORT, _importFile);
        outState.putSerializable(STATE_FOLDER, _chosenFolder);
        super.onSaveInstanceState(outState);
    }

    @Override
    public void onBackPressed() {
        if (_step > STEP_FEATURES) {
            _step--;
            showStep();
        } else {
            finish();
        }
    }

    private void showStep() {
        switch (_step) {
            case STEP_IMPORT: {
                show(R.string.onboarding_import_title, getString(R.string.onboarding_import_text),
                        _importFile != null ? _importFile.getAbsolutePath() : null,
                        R.string.onboarding_choose_file, _importFile != null ? R.string.onboarding_next : R.string.onboarding_skip);
                break;
            }
            case STEP_FOLDER: {
                show(R.string.onboarding_folder_title, getString(R.string.onboarding_folder_text),
                        getFolder().getAbsolutePath(), R.string.onboarding_choose_folder, R.string.onboarding_next);
                break;
            }
            case STEP_DONE: {
                show(R.string.onboarding_done_title, getString(R.string.onboarding_done_text),
                        null, R.string.onboarding_tour, R.string.onboarding_start);
                break;
            }
            default: {
                show(R.string.app_name, getFeatureText(), null, 0, R.string.onboarding_next);
                break;
            }
        }
    }

    private CharSequence getFeatureText() {
        final SpannableStringBuilder text = new SpannableStringBuilder(getString(R.string.onboarding_intro));
        appendSection(text, R.string.onboarding_new_title, R.string.onboarding_new);
        appendSection(text, R.string.onboarding_qol_title, R.string.onboarding_qol);
        return text;
    }

    private void appendSection(final SpannableStringBuilder text, final @StringRes int title, final @StringRes int list) {
        text.append("\n\n");
        final int start = text.length();
        text.append(getString(title));
        text.setSpan(new StyleSpan(Typeface.BOLD), start, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        text.append("\n").append(getString(list));
    }

    private void show(final @StringRes int title, final CharSequence text, final String detail,
                      final int action, final @StringRes int next) {
        // The logo and a centered title greet on the first page
        final boolean isFirst = _step == STEP_FEATURES;
        findViewById(R.id.onboarding__logo).setVisibility(isFirst ? View.VISIBLE : View.GONE);
        findViewById(R.id.onboarding__notice).setVisibility(isFirst ? View.VISIBLE : View.GONE);
        final TextView titleView = findViewById(R.id.onboarding__title);
        titleView.setGravity(isFirst ? Gravity.CENTER_HORIZONTAL : Gravity.START);
        titleView.setText(title);
        ((TextView) findViewById(R.id.onboarding__text)).setText(text);

        final TextView detailView = findViewById(R.id.onboarding__detail);
        detailView.setText(detail);
        detailView.setVisibility(detail != null ? View.VISIBLE : View.GONE);

        final Button actionButton = findViewById(R.id.onboarding__action);
        if (action != 0) {
            actionButton.setText(action);
        }
        actionButton.setVisibility(action != 0 ? View.VISIBLE : View.GONE);

        ((Button) findViewById(R.id.onboarding__next)).setText(next);
        findViewById(R.id.onboarding__back).setVisibility(_step > STEP_FEATURES ? View.VISIBLE : View.INVISIBLE);
    }

    // Asks for storage access if it is missing. The button has to be pressed again afterwards.
    private boolean hasStorageAccess() {
        if (_cu.checkExternalStoragePermission(this)) {
            return true;
        }
        Toast.makeText(this, R.string.storage_permission_required, Toast.LENGTH_LONG).show();
        _cu.requestExternalStoragePermission(this);
        return false;
    }

    private void chooseSettingsFile() {
        if (!hasStorageAccess()) {
            return;
        }
        MarkorFileBrowserFactory.showFileDialog(new GsFileBrowserOptions.SelectionListenerAdapter() {
            @Override
            public void onFsViewerSelected(String request, File file, final Integer lineNumber) {
                _importFile = file;
                _chosenFolder = null;
                showStep();
            }

            @Override
            public void onFsViewerConfig(GsFileBrowserOptions.Options dopt) {
                dopt.titleText = R.string.select;
                dopt.rootFolder = GsFileBrowserListAdapter.VIRTUAL_STORAGE_ROOT;
            }
        }, getSupportFragmentManager(), this, (context, file) -> file != null && file.getName().toLowerCase().endsWith(".json"));
    }

    private void chooseFolder() {
        if (!hasStorageAccess()) {
            return;
        }
        MarkorFileBrowserFactory.showFolderDialog(new GsFileBrowserOptions.SelectionListenerAdapter() {
            @Override
            public void onFsViewerSelected(String request, File file, final Integer lineNumber) {
                _chosenFolder = file;
                showStep();
            }

            @Override
            public void onFsViewerConfig(GsFileBrowserOptions.Options dopt) {
                dopt.titleText = R.string.select_storage_folder;
                dopt.rootFolder = GsFileBrowserListAdapter.VIRTUAL_STORAGE_ROOT;
            }
        }, getSupportFragmentManager(), this);
    }

    // The chosen folder, else the one in the settings file, else the current one
    private File getFolder() {
        if (_chosenFolder != null) {
            return _chosenFolder;
        }
        final String imported = readFromSettingsFile(getString(R.string.pref_key__notebook_directory));
        return imported != null ? new File(imported) : _appSettings.getNotebookDirectory();
    }

    private String readFromSettingsFile(final String key) {
        if (_importFile == null) {
            return null;
        }
        try {
            final JSONObject root = new JSONObject(GsFileUtils.readTextFileFast(_importFile).first);
            for (final Iterator<String> it = root.keys(); it.hasNext(); ) {
                final JSONObject prefs = root.optJSONObject(it.next());
                if (prefs != null && prefs.has(key)) {
                    return prefs.getString(key);
                }
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private void complete() {
        if (!hasStorageAccess()) {
            return;
        }
        final File folder = getFolder();
        if (!folder.isDirectory() && !folder.mkdirs()) {
            Toast.makeText(this, R.string.onboarding_folder_failed, Toast.LENGTH_LONG).show();
            return;
        }
        if (_importFile != null && !BackupUtils.applyBackup(this, _importFile)) {
            return;
        }

        final File oldFolder = _appSettings.getNotebookDirectory();
        final File quickNote = placeFile(R.string.pref_key__quicknote_filepath, _appSettings.getQuickNoteFile(), oldFolder, folder);
        final File todo = placeFile(R.string.pref_key__todo_filepath, _appSettings.getTodoFile(), oldFolder, folder);
        _appSettings.setNotebookDirectory(folder);
        _appSettings.setQuickNoteFile(quickNote);
        _appSettings.setTodoFile(todo);
        createIfMissing(quickNote);
        createIfMissing(todo);

        _appSettings.isAppCurrentVersionFirstStart(true); // No changelog popup right after this
        IntroActivity.markShown(this);
        startActivity(new Intent(this, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        finish();
    }

    // Files that lived in the old notebook move along. Unset ones go into the chosen folder.
    private File placeFile(final @StringRes int key, final File file, final File oldFolder, final File folder) {
        final boolean isSet = getSharedPreferences(GsSharedPreferencesPropertyBackend.SHARED_PREF_APP, MODE_PRIVATE)
                .contains(getString(key));
        final String base = (isSet ? oldFolder : _appSettings.getDefaultNotebookFile()).getAbsolutePath() + "/";
        final String path = file.getAbsolutePath();
        return path.startsWith(base) ? new File(folder, path.substring(base.length())) : file;
    }

    private void createIfMissing(final File file) {
        final File parent = file.getParentFile();
        if (file.exists() || parent == null || (!parent.isDirectory() && !parent.mkdirs())) {
            return;
        }
        try {
            //noinspection ResultOfMethodCallIgnored
            file.createNewFile();
        } catch (IOException ignored) {
        }
    }
}
