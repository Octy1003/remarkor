package net.gsantner.markor.widget;

import android.appwidget.AppWidgetManager;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import net.gsantner.markor.R;
import net.gsantner.markor.activity.MarkorBaseActivity;
import net.gsantner.markor.format.FormatRegistry;
import net.gsantner.markor.frontend.filebrowser.MarkorFileBrowserFactory;
import net.gsantner.markor.model.Document;
import net.gsantner.opoc.frontend.filebrowser.GsFileBrowserListAdapter;
import net.gsantner.opoc.frontend.filebrowser.GsFileBrowserOptions;

import java.io.File;

/**
 * Asks which file a single file widget should show.
 */
public class FileWidgetConfigure extends MarkorBaseActivity {
    private int _appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID;
    private boolean _isFileChosen;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        final Bundle extras = getIntent().getExtras();
        if (extras != null) {
            _appWidgetId = extras.getInt(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID);
        }

        if (_appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            setResult(RESULT_CANCELED);
            finish();
            return;
        }

        // Leaving without choosing a file keeps the widget, as if its file was gone: it shows
        // "choose a file" and tapping it opens this screen again. Reporting a cancel instead
        // would leave some launchers with a widget that never gets drawn and cannot be tapped.
        setResult(RESULT_OK, new Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, _appWidgetId));
        FileWidgetProvider.render(this, _appWidgetId);

        // A widget which already shows a file is being edited
        final File current = FileWidgetProvider.getFile(this, _appWidgetId);
        if (FileWidgetProvider.isReadable(current)) {
            showEditDialog(current);
        } else {
            showSelectFileDialog(FileWidgetProvider.isNameShown(this, _appWidgetId));
        }
    }

    private void showEditDialog(final File file) {
        final boolean[] showName = {FileWidgetProvider.isNameShown(this, _appWidgetId)};
        final boolean[] picking = {false};
        new AlertDialog.Builder(this, R.style.Theme_AppCompat_DayNight_Dialog_Rounded)
                .setTitle(R.string.file_widget_edit)
                .setMultiChoiceItems(new String[]{getString(R.string.file_widget_show_name)}, showName,
                        (d, which, isChecked) -> showName[0] = isChecked)
                .setPositiveButton(android.R.string.ok, (d, which) -> save(file, showName[0]))
                .setNegativeButton(android.R.string.cancel, null)
                .setNeutralButton(R.string.file_widget_pick_new, (d, which) -> {
                    picking[0] = true;
                    showSelectFileDialog(showName[0]);
                })
                .setOnDismissListener(d -> {
                    if (!picking[0]) {
                        finish();
                    }
                })
                .show();
    }

    private void save(final File file, final boolean showName) {
        FileWidgetProvider.configure(this, _appWidgetId, file, showName);
        FileWidgetProvider.render(this, _appWidgetId);
        FileWidgetProvider.updateFileWidgets();
    }

    private void showSelectFileDialog(final boolean showName) {
        final Fragment dialog = MarkorFileBrowserFactory.showFileDialog(new GsFileBrowserOptions.SelectionListenerAdapter() {
            @Override
            public void onFsViewerSelected(String request, File file, final Integer lineNumber) {
                _isFileChosen = true;
                showOptionsDialog(file, showName);
            }

            @Override
            public void onFsViewerConfig(GsFileBrowserOptions.Options dopt) {
                dopt.titleText = R.string.select;
                dopt.rootFolder = GsFileBrowserListAdapter.VIRTUAL_STORAGE_ROOT;
            }

            @Override
            public void onFsViewerCancel(final String request) {
                finish();
            }

        }, getSupportFragmentManager(), this, (context, file) -> FormatRegistry.isFileSupported(file, true) && !Document.isEncrypted(file));

        // Closing the dialog with the back button does not call onFsViewerCancel
        getSupportFragmentManager().registerFragmentLifecycleCallbacks(new FragmentManager.FragmentLifecycleCallbacks() {
            @Override
            public void onFragmentDetached(@NonNull FragmentManager fm, @NonNull Fragment fragment) {
                if (fragment == dialog && !_isFileChosen && !isChangingConfigurations()) {
                    finish();
                }
            }
        }, false);
    }

    private void showOptionsDialog(final File file, final boolean nameShown) {
        final boolean[] showName = {nameShown};
        new AlertDialog.Builder(this, R.style.Theme_AppCompat_DayNight_Dialog_Rounded)
                .setTitle(file.getName())
                .setMultiChoiceItems(new String[]{getString(R.string.file_widget_show_name)}, showName,
                        (d, which, isChecked) -> showName[0] = isChecked)
                .setPositiveButton(android.R.string.ok, (d, which) -> save(file, showName[0]))
                .setNegativeButton(android.R.string.cancel, null)
                .setOnDismissListener(d -> finish())
                .show();
    }

    @Override
    protected void onStop() {
        // Update again, as the launcher may only now have added the widget
        FileWidgetProvider.updateFileWidgets();
        super.onStop();
    }
}
