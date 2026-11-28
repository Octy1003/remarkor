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

        // Leaving without choosing a file cancels adding the widget
        setResult(RESULT_CANCELED, new Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, _appWidgetId));

        if (_appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish();
            return;
        }

        showSelectFileDialog();
    }

    private void showSelectFileDialog() {
        final Fragment dialog = MarkorFileBrowserFactory.showFileDialog(new GsFileBrowserOptions.SelectionListenerAdapter() {
            @Override
            public void onFsViewerSelected(String request, File file, final Integer lineNumber) {
                _isFileChosen = true;
                showOptionsDialog(file);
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

    private void showOptionsDialog(final File file) {
        final boolean[] showName = {FileWidgetProvider.isNameShown(this, _appWidgetId)};
        new AlertDialog.Builder(this, R.style.Theme_AppCompat_DayNight_Dialog_Rounded)
                .setTitle(file.getName())
                .setMultiChoiceItems(new String[]{getString(R.string.file_widget_show_name)}, showName,
                        (d, which, isChecked) -> showName[0] = isChecked)
                .setPositiveButton(android.R.string.ok, (d, which) -> {
                    FileWidgetProvider.configure(this, _appWidgetId, file, showName[0]);
                    FileWidgetProvider.updateFileWidgets();
                    setResult(RESULT_OK, new Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, _appWidgetId));
                })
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
