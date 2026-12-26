// Added for ReMarkor
package net.gsantner.markor.frontend;

import android.app.Activity;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import net.gsantner.markor.R;
import net.gsantner.markor.model.AppSettings;
import net.gsantner.markor.util.ReMarkorTrash;
import net.gsantner.markor.util.ReMarkorTrashNames;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** What is in the Trash: restore it, delete it for good, or look for more. */
public final class ReMarkorTrashDialog {
    private static final int DIALOG_STYLE = R.style.Theme_AppCompat_DayNight_Dialog_Rounded;

    private ReMarkorTrashDialog() {
    }

    /**
     * @param currentFolder also searched by "Find", may be null
     * @param changed       runs on the main thread after files were restored or deleted
     */
    public static void show(final Activity activity, final File currentFolder, final Runnable changed) {
        final List<File> files = ReMarkorTrash.list(activity);
        Collections.reverse(files); // Newest first
        final String notebook = AppSettings.get(activity).getNotebookDirectory().getAbsolutePath();
        final CharSequence[] rows = new CharSequence[files.size()];
        for (int i = 0; i < rows.length; i++) {
            final File file = files.get(i);
            String folder = String.valueOf(file.getParent());
            if (folder.startsWith(notebook)) {
                folder = folder.substring(notebook.length()) + "/";
            }
            final String name = ReMarkorTrashNames.originalName(file.getName()) + (file.isDirectory() ? "/" : "");
            rows[i] = name + "\n" + folder;
        }

        final boolean[] ticked = new boolean[rows.length];
        final AlertDialog.Builder builder = new AlertDialog.Builder(activity, DIALOG_STYLE)
                .setTitle(R.string.remarkor_trash)
                .setNeutralButton(R.string.remarkor_trash_find, (d, w) -> find(activity, currentFolder, changed));
        if (rows.length == 0) {
            builder.setMessage(R.string.remarkor_trash_empty).setPositiveButton(android.R.string.ok, null).show();
            return;
        }
        final AlertDialog dialog = builder
                .setMultiChoiceItems(rows, ticked, (d, which, checked) -> ticked[which] = checked)
                .setNegativeButton(R.string.remarkor_trash_delete_forever, null)
                .setPositiveButton(R.string.remarkor_trash_restore, null)
                .show();
        // Set afterwards, so that with nothing ticked the dialog stays open
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            final List<File> picked = picked(activity, files, ticked);
            if (!picked.isEmpty()) {
                dialog.dismiss();
                run(activity, changed, () -> ReMarkorTrash.restore(activity, picked));
            }
        });
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setOnClickListener(v -> {
            final List<File> picked = picked(activity, files, ticked);
            if (!picked.isEmpty()) {
                new AlertDialog.Builder(activity, DIALOG_STYLE)
                        .setTitle(R.string.confirm_delete)
                        .setMessage(R.string.remarkor_trash_delete_message)
                        .setNegativeButton(android.R.string.cancel, null)
                        .setPositiveButton(R.string.remarkor_trash_delete_forever, (d, w) -> {
                            dialog.dismiss();
                            run(activity, changed, () -> {
                                ReMarkorTrash.deleteForGood(activity, picked);
                                return 0;
                            });
                        })
                        .show();
            }
        });
    }

    private static List<File> picked(final Activity activity, final List<File> files, final boolean[] ticked) {
        final List<File> picked = new ArrayList<>();
        for (int i = 0; i < ticked.length; i++) {
            if (ticked[i]) {
                picked.add(files.get(i));
            }
        }
        if (picked.isEmpty()) {
            Toast.makeText(activity, R.string.remarkor_trash_nothing_ticked, Toast.LENGTH_SHORT).show();
        }
        return picked;
    }

    private interface Work {
        int run(); // Returns how many files failed
    }

    // Off the main thread, folders can be big
    private static void run(final Activity activity, final Runnable changed, final Work work) {
        new Thread(() -> {
            final int failed = work.run();
            activity.runOnUiThread(() -> {
                if (failed > 0) {
                    Toast.makeText(activity, R.string.remarkor_trash_failed, Toast.LENGTH_LONG).show();
                }
                changed.run();
            });
        }).start();
    }

    private static void find(final Activity activity, final File currentFolder, final Runnable changed) {
        final Set<File> roots = new LinkedHashSet<>();
        roots.add(AppSettings.get(activity).getNotebookDirectory());
        if (currentFolder != null && !ReMarkorTrashNames.isInTrash(currentFolder)) {
            roots.add(currentFolder);
        }
        new Thread(() -> {
            ReMarkorTrash.find(activity, roots);
            activity.runOnUiThread(() -> {
                if (!activity.isFinishing()) {
                    show(activity, currentFolder, changed);
                }
            });
        }).start();
    }
}
