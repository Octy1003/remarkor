// Added for ReMarkor
package net.gsantner.markor.activity;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;

import net.gsantner.markor.R;
import net.gsantner.markor.frontend.filebrowser.MarkorFileBrowserFactory;
import net.gsantner.markor.model.AppSettings;
import net.gsantner.markor.util.ReMarkorPaths;
import net.gsantner.markor.util.ReMarkorRemembered;
import net.gsantner.markor.util.ReMarkorTrashNames;
import net.gsantner.opoc.frontend.filebrowser.GsFileBrowserOptions;
import net.gsantner.opoc.util.GsFileUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Files the app remembers something about which are gone, and pointing to where they went. */
public class ReMarkorMissingActivity extends MarkorBaseActivity {
    private static final int MAX_DEPTH = 30;
    private static final int MAX_SUGGESTIONS = 5;

    private final List<String> _missing = new ArrayList<>();
    // File name -> files of that name in the notebook
    private Map<String, List<File>> _sameName = new HashMap<>();
    private ArrayAdapter<String> _adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.settings__activity);

        final Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(R.string.remarkor_missing_files);
        setSupportActionBar(toolbar);
        toolbar.setNavigationIcon(R.drawable.ic_arrow_back_white_24dp);
        toolbar.setNavigationOnClickListener(view -> onBackPressed());

        _adapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_2, android.R.id.text1, _missing) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                final View view = super.getView(position, convertView, parent);
                final File file = new File(getItem(position));
                ((TextView) view.findViewById(android.R.id.text1)).setText(file.getName());
                ((TextView) view.findViewById(android.R.id.text2)).setText(file.getParent());
                return view;
            }
        };

        final ViewGroup container = findViewById(R.id.settings__activity__fragment_placeholder);
        final ListView list = new ListView(this);
        final TextView empty = new TextView(this);
        empty.setText(R.string.remarkor_missing_files_none);
        empty.setTextSize(16);
        final int pad = (int) (16 * getResources().getDisplayMetrics().density);
        empty.setPadding(pad, pad, pad, pad);
        container.addView(list);
        container.addView(empty);
        list.setEmptyView(empty);
        list.setAdapter(_adapter);
        list.setOnItemClickListener((parent, view, position, id) -> ask(_missing.get(position)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        _missing.clear();
        _missing.addAll(ReMarkorRemembered.missing(this));
        _adapter.notifyDataSetChanged();

        // Looking through the notebook takes a while
        final Map<String, List<File>> wanted = new HashMap<>();
        for (final String path : _missing) {
            wanted.put(new File(path).getName(), new ArrayList<>());
        }
        final File notebook = AppSettings.get(this).getNotebookDirectory();
        if (!wanted.isEmpty()) {
            new Thread(() -> {
                find(notebook, 0, wanted);
                runOnUiThread(() -> _sameName = wanted);
            }).start();
        }
    }

    private static void find(final File folder, final int depth, final Map<String, List<File>> wanted) {
        final File[] children = folder.listFiles();
        if (children == null) {
            return;
        }
        for (final File child : children) {
            if (ReMarkorTrashNames.isTrashed(child.getName())) {
                continue;
            }
            // Also folders: a missing favorite can be one
            final List<File> found = wanted.get(child.getName());
            if (found != null) {
                found.add(child);
            }
            if (child.isDirectory() && depth < MAX_DEPTH && !GsFileUtils.isSymbolicLink(child)) {
                find(child, depth + 1, wanted);
            }
        }
    }

    // Files with the same name first, then choosing by hand, or not asking again
    private void ask(final String path) {
        final File old = new File(path);
        final List<File> found = _sameName.containsKey(old.getName())
                ? _sameName.get(old.getName()) : Collections.<File>emptyList();
        final int count = Math.min(found.size(), MAX_SUGGESTIONS);
        // Without an extension it may have been a folder
        final boolean maybeFolder = old.getName().lastIndexOf('.') <= 0;
        final int choices = count + (maybeFolder ? 3 : 2);
        final CharSequence[] options = new CharSequence[choices];
        for (int i = 0; i < count; i++) {
            options[i] = getString(R.string.remarkor_missing_files_is_it, found.get(i).getAbsolutePath());
        }
        options[count] = getString(R.string.remarkor_missing_files_choose);
        if (maybeFolder) {
            options[count + 1] = getString(R.string.remarkor_missing_files_choose_folder);
        }
        options[choices - 1] = getString(R.string.remarkor_missing_files_ignore);

        new AlertDialog.Builder(this, R.style.Theme_AppCompat_DayNight_Dialog_Rounded)
                .setTitle(old.getName())
                .setItems(options, (dialog, which) -> {
                    if (which < count) {
                        move(path, found.get(which));
                    } else if (which < choices - 1) {
                        choose(path, which != count);
                    } else {
                        ReMarkorRemembered.ignore(this, Collections.singletonList(old));
                        refresh();
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void choose(final String path, final boolean isFolder) {
        // Start as close to the old place as there still is
        File folder = new File(path).getParentFile();
        while (folder != null && !folder.isDirectory()) {
            folder = folder.getParentFile();
        }
        final File start = folder != null && folder.canRead() ? folder : AppSettings.get(this).getNotebookDirectory();
        final GsFileBrowserOptions.SelectionListener listener =
                new GsFileBrowserOptions.SelectionListenerAdapter() {
                    @Override
                    public void onFsViewerConfig(GsFileBrowserOptions.Options dopt) {
                        dopt.rootFolder = start;
                        dopt.titleText = isFolder ? R.string.select_folder : R.string.select;
                    }

                    @Override
                    public void onFsViewerSelected(String request, File file, final Integer lineNumber) {
                        move(path, file);
                    }
                };
        if (isFolder) {
            MarkorFileBrowserFactory.showFolderDialog(listener, getSupportFragmentManager(), this);
        } else {
            MarkorFileBrowserFactory.showFileDialog(listener, getSupportFragmentManager(), this, (context, file) -> file != null);
        }
    }

    private void move(final String path, final File target) {
        // The others which may have gone the same way
        final Map<String, String> others = ReMarkorPaths.alongside(path, GsFileUtils.getPath(target), _missing);
        for (final String other : new ArrayList<>(others.keySet())) {
            if (!new File(others.get(other)).exists()) {
                others.remove(other);
            }
        }

        ReMarkorRemembered.moved(this, new File(path), target);
        Toast.makeText(this, R.string.remarkor_missing_files_done, Toast.LENGTH_SHORT).show();
        refresh();

        if (!others.isEmpty()) {
            final StringBuilder names = new StringBuilder();
            for (final String other : others.keySet()) {
                names.append('\n').append(new File(other).getName());
            }
            new AlertDialog.Builder(this, R.style.Theme_AppCompat_DayNight_Dialog_Rounded)
                    .setMessage(getString(R.string.remarkor_missing_files_others) + "\n" + names)
                    .setNegativeButton(android.R.string.cancel, null)
                    .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                        for (final Map.Entry<String, String> other : others.entrySet()) {
                            ReMarkorRemembered.moved(this, new File(other.getKey()), new File(other.getValue()));
                        }
                        refresh();
                    })
                    .show();
        }
    }
}
