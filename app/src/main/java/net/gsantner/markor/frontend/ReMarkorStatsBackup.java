// Added for ReMarkor
package net.gsantner.markor.frontend;

import android.app.Activity;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.FragmentManager;

import net.gsantner.markor.R;
import net.gsantner.markor.frontend.filebrowser.MarkorFileBrowserFactory;
import net.gsantner.markor.model.AppSettings;
import net.gsantner.markor.util.ReMarkorStats;
import net.gsantner.markor.util.ReMarkorStatsData;
import net.gsantner.opoc.frontend.filebrowser.GsFileBrowserOptions;
import net.gsantner.opoc.util.GsFileUtils;

import java.io.File;

/** Saving the statistics to a file and reading them back. Separate from the settings backup. */
public final class ReMarkorStatsBackup {

    public static void save(final Activity activity, final FragmentManager manager) {
        MarkorFileBrowserFactory.showFolderDialog(
                new GsFileBrowserOptions.SelectionListenerAdapter() {
                    @Override
                    public void onFsViewerConfig(GsFileBrowserOptions.Options dopt) {
                        dopt.rootFolder = AppSettings.get(activity).getNotebookDirectory();
                        dopt.titleText = R.string.select_folder;
                    }

                    @Override
                    public void onFsViewerSelected(String request, File dir, final Integer lineNumber) {
                        final File file = new File(dir, GsFileUtils.getFilenameWithTimestamp("STATISTICS_remarkor", null, ".json"));
                        final boolean saved = ReMarkorStats.get(activity).saveCopy(file);
                        toast(activity, saved ? activity.getString(R.string.remarkor_statistics_saved, file.getName())
                                : activity.getString(R.string.remarkor_statistics_not_saved));
                    }
                }, manager, activity
        );
    }

    public static void restore(final Activity activity, final FragmentManager manager) {
        MarkorFileBrowserFactory.showFileDialog(
                new GsFileBrowserOptions.SelectionListenerAdapter() {
                    @Override
                    public void onFsViewerConfig(GsFileBrowserOptions.Options dopt) {
                        dopt.rootFolder = AppSettings.get(activity).getNotebookDirectory();
                        dopt.titleText = R.string.select;
                    }

                    @Override
                    public void onFsViewerSelected(String request, File file, final Integer lineNumber) {
                        ask(activity, ReMarkorStats.readCopy(file));
                    }
                }, manager, activity,
                (context, file) -> file != null && file.exists() && file.getName().toLowerCase().endsWith(".json")
        );
    }

    private static void ask(final Activity activity, final ReMarkorStatsData copy) {
        if (copy == null) {
            toast(activity, activity.getString(R.string.remarkor_statistics_wrong_file));
            return;
        }
        new AlertDialog.Builder(activity, R.style.Theme_AppCompat_DayNight_Dialog_Rounded)
                .setTitle(R.string.remarkor_statistics_restore)
                .setMessage(R.string.remarkor_statistics_restore_message)
                .setNeutralButton(android.R.string.cancel, null)
                .setNegativeButton(R.string.remarkor_statistics_replace, (d, w) -> apply(activity, copy, true))
                .setPositiveButton(R.string.remarkor_statistics_combine, (d, w) -> apply(activity, copy, false))
                .show();
    }

    private static void apply(final Activity activity, final ReMarkorStatsData copy, final boolean replace) {
        ReMarkorStats.get(activity).restore(copy, replace);
        toast(activity, activity.getString(R.string.remarkor_statistics_restored));
    }

    private static void toast(final Activity activity, final String text) {
        Toast.makeText(activity, text, Toast.LENGTH_LONG).show();
    }
}
