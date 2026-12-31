// Added for ReMarkor
package net.gsantner.markor.frontend;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Build;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.StringRes;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.FragmentManager;

import net.gsantner.markor.R;
import net.gsantner.markor.frontend.filebrowser.MarkorFileBrowserFactory;
import net.gsantner.markor.frontend.textview.HighlightingEditor;
import net.gsantner.markor.frontend.textview.TextViewUtils;
import net.gsantner.markor.model.AppSettings;
import net.gsantner.markor.model.Document;
import net.gsantner.markor.model.ReMarkorDocumentReader;
import net.gsantner.markor.util.ReMarkorMarkers;
import net.gsantner.opoc.frontend.filebrowser.GsFileBrowserOptions;
import net.gsantner.opoc.util.GsContextUtils;
import net.gsantner.opoc.util.GsFileUtils;
import net.gsantner.opoc.wrapper.GsTextWatcherAdapter;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** "Add marker" and "Markers" of the editor's Tools menu. */
public final class ReMarkorMarkerDialog {
    private static final int DIALOG_STYLE = R.style.Theme_AppCompat_DayNight_Dialog_Rounded;

    private static final int BUTTON_HEIGHT = 44;

    private final Activity _activity;
    private final FragmentManager _fragments;
    private final HighlightingEditor _editor;
    private final File _file;
    private final Runnable _searchInSelection;
    private final String _format;
    private final boolean _markdown;
    private boolean _threeRows;
    private ReMarkorMarkers.Point _cursor; // The row for where the cursor is, null when switched off

    public ReMarkorMarkerDialog(final Activity activity, final FragmentManager fragments, final HighlightingEditor editor,
                                final File file, final boolean markdown, final Runnable searchInSelection) {
        _markdown = markdown;
        _activity = activity;
        _fragments = fragments;
        _editor = editor;
        _file = file;
        _searchInSelection = searchInSelection;
        final String format = AppSettings.get(activity).getMarkerFormat();
        _format = ReMarkorMarkers.isValidFormat(format) ? format : ReMarkorMarkers.DEFAULT_FORMAT;
    }

    // ------------------------------------------------------------------ Add marker

    public void showAdd() {
        final EditText input = new EditText(_activity);
        input.setSingleLine(true);
        // Left empty, the marker gets the name shown in the empty field
        final String unnamed = ReMarkorMarkers.nextName(_editor.getText(), _format);
        input.setHint(unnamed);
        askForText(R.string.remarkor_add_marker, input, typed -> {
            final String name = typed.trim().isEmpty() ? unnamed : typed;
            if (!ReMarkorMarkers.isValidName(_format, name)) {
                toast(R.string.remarkor_marker_bad_name);
                return false;
            }
            final Editable text = _editor.getText();
            final int at = Math.max(0, TextViewUtils.getSelection(text)[0]);
            final String marker = ReMarkorMarkers.onOwnLines(text, at, ReMarkorMarkers.markerText(_format, name));
            _editor.withAutoFormatDisabled(() -> text.insert(at, marker));
            backToEditor(at + marker.length(), at + marker.length());
            return true;
        });
    }

    // ------------------------------------------------------------------ Marker actions

    public void showList() {
        final CharSequence text = _editor.getText();
        final List<ReMarkorMarkers.Point> markers = ReMarkorMarkers.find(text, _format);
        final Map<String, Integer> uses = new HashMap<>();
        for (final ReMarkorMarkers.Point marker : markers) {
            uses.put(marker.name, (uses.containsKey(marker.name) ? uses.get(marker.name) : 0) + 1);
        }
        final List<ReMarkorMarkers.Point> points = new ArrayList<>(markers);
        if (_markdown) {
            points.addAll(ReMarkorMarkers.headers(text, AppSettings.get(_activity).getMarkerHeaderLevels()));
        }
        _cursor = null;
        if (AppSettings.get(_activity).isMarkerCursorShown()) {
            int at = Math.max(0, TextViewUtils.getSelection(_editor.getText())[0]);
            for (final ReMarkorMarkers.Point marker : markers) {
                if (at > marker.start && at < marker.end) { // Inside a marker: before it
                    at = marker.start;
                }
            }
            _cursor = new ReMarkorMarkers.Point(null, at, at);
            points.add(_cursor);
        }
        // The cursor goes before what starts at the same place
        Collections.sort(points, (a, b) -> a.start != b.start ? Integer.compare(a.start, b.start) : a == _cursor ? -1 : b == _cursor ? 1 : 0);
        points.add(0, new ReMarkorMarkers.Point(null, 0, 0));
        points.add(new ReMarkorMarkers.Point(null, text.length(), text.length()));

        final LinearLayout list = column();
        final ScrollView scroll = new ScrollView(_activity);
        scroll.addView(list);
        final LinearLayout buttons = column();
        buttons.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        final LinearLayout root = column();
        final int pad = dp(16);
        root.setPadding(pad, pad / 2, pad, 0);
        // The button area keeps one size, so nothing moves when something is ticked.
        // The window is as high as its content; a long list scrolls
        final DisplayMetrics metrics = _activity.getResources().getDisplayMetrics();
        final int width = Math.min((int) (metrics.widthPixels * 0.92f), dp(480)); // Same as Quick access
        _threeRows = !fitsInOneRow(width - 2 * pad - dp(32),
                R.string.delete, R.string.remarkor_marker_copy, R.string.remarkor_marker_copy_to_file);
        root.addView(scroll, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        root.addView(buttons, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, (_threeRows ? 3 : 2) * dp(BUTTON_HEIGHT)));

        final AlertDialog dialog = new AlertDialog.Builder(_activity, DIALOG_STYLE)
                .setTitle(R.string.remarkor_marker_actions)
                .setView(root)
                .setNegativeButton(android.R.string.cancel, null)
                .create();

        final List<CheckBox> boxes = new ArrayList<>();
        final List<ReMarkorMarkers.Point> picked = new ArrayList<>();
        int line = 1;
        int counted = 0;
        for (int i = 0; i < points.size(); i++) {
            final ReMarkorMarkers.Point point = points.get(i);
            for (; counted < point.start; counted++) {
                if (text.charAt(counted) == '\n') {
                    line++;
                }
            }
            if (point.isMarker() && uses.get(point.name) > 1) {
                // Not clear which one is meant: tapping jumps there instead of picking it
                final TextView row = new TextView(_activity);
                row.setText(_activity.getString(R.string.remarkor_marker_repeated, point.name, line));
                row.setPadding(pad / 2, pad / 2, 0, pad / 2);
                row.setOnClickListener(v -> {
                    dialog.dismiss();
                    backToEditor(point.start, point.end);
                });
                list.addView(row);
                continue;
            }
            final CheckBox box = new CheckBox(_activity);
            if (point == _cursor) {
                box.setText(_activity.getString(R.string.remarkor_marker_cursor_row, line));
            } else if (point.level > 0) {
                box.setText(_activity.getString(R.string.remarkor_marker_header_row, point.level, point.name, line));
            } else if (point.isMarker()) {
                box.setText(_activity.getString(R.string.remarkor_marker_row, point.name, line));
            } else if (i == 0) {
                box.setText(R.string.remarkor_marker_document_start);
            } else {
                box.setText(_activity.getString(R.string.remarkor_marker_document_end, ReMarkorMarkers.lineCount(text)));
            }
            box.setOnCheckedChangeListener((view, checked) -> {
                if (checked) {
                    picked.add(point);
                } else {
                    picked.remove(point);
                }
                for (final CheckBox other : boxes) {
                    other.setEnabled(other.isChecked() || picked.size() < 2);
                }
                showButtons(dialog, buttons, picked);
            });
            boxes.add(box);
            list.addView(box);
        }
        showButtons(dialog, buttons, picked);
        dialog.show();
        closeIfTextChanges(dialog);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(width, WindowManager.LayoutParams.WRAP_CONTENT);
        }
    }

    private void showButtons(final AlertDialog dialog, final LinearLayout buttons, final List<ReMarkorMarkers.Point> picked) {
        buttons.removeAllViews();
        if (picked.isEmpty()) {
            final TextView hint = new TextView(_activity);
            hint.setText(R.string.remarkor_marker_hint);
            buttons.addView(hint);
        } else if (picked.size() == 1) {
            final ReMarkorMarkers.Point point = picked.get(0);
            if (point != _cursor) {
                button(dialog, row(buttons), point.isMarker() ? R.string.remarkor_marker_jump : R.string.remarkor_marker_jump_there,
                        () -> backToEditor(point.start, point.end));
            }
            button(dialog, row(buttons), R.string.remarkor_marker_paste_from_file, () -> pasteFromFile(point));
        } else {
            // Start and end of the document can sit at the same place as a header or marker
            final ReMarkorMarkers.Point a = picked.get(0), b = picked.get(1);
            final boolean ordered = a.start != b.start ? a.start < b.start
                    : a == _cursor || b == _cursor ? a == _cursor
                    : (a.name == null ? a.start == 0 : b.name == null && b.start != 0);
            final ReMarkorMarkers.Point first = ordered ? a : b;
            final ReMarkorMarkers.Point second = ordered ? b : a;
            final int[] range = ReMarkorMarkers.between(_editor.getText(), first, second);
            final String name = first.name != null ? first.name : second.name;
            final LinearLayout top = row(buttons);
            button(dialog, top, R.string.delete, () -> delete(range));
            button(dialog, top, R.string.remarkor_marker_copy, () -> copy(range));
            button(dialog, _threeRows ? row(buttons) : top, R.string.remarkor_marker_copy_to_file, () -> copyToNewFile(range, name));
            final LinearLayout bottom = row(buttons);
            button(dialog, bottom, R.string.remarkor_marker_search_in, () -> searchIn(range));
            button(dialog, bottom, R.string.select, () -> backToEditor(range[0], range[1]));
        }
    }

    // ------------------------------------------------------------------ Actions

    private void delete(final int[] range) {
        if (isEmpty(range)) {
            return;
        }
        final AlertDialog dialog = new AlertDialog.Builder(_activity, DIALOG_STYLE)
                .setTitle(R.string.confirm_delete)
                .setMessage(_activity.getString(R.string.remarkor_marker_delete_count, range[1] - range[0]))
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.delete, (d, w) -> {
                    d.dismiss(); // First, or deleting would count as the text changing under it
                    _editor.withAutoFormatDisabled(() -> _editor.getText().delete(range[0], range[1]));
                    backToEditor(range[0], range[0]);
                })
                .show();
        closeIfTextChanges(dialog);
    }

    private void copy(final int[] range) {
        if (isEmpty(range)) {
            return;
        }
        // Always tried. A very long text may not arrive, so say so
        final boolean large = range[1] - range[0] > ReMarkorMarkers.COPY_LIMIT;
        try {
            final ClipboardManager clipboard = (ClipboardManager) _activity.getSystemService(Context.CLIPBOARD_SERVICE);
            clipboard.setPrimaryClip(ClipData.newPlainText(_file.getName(), _editor.getText().subSequence(range[0], range[1]).toString()));
            // Newer Android shows its own note after copying
            if (large) {
                Toast.makeText(_activity, _activity.getString(R.string.remarkor_marker_large_copy, ReMarkorMarkers.COPY_LIMIT), Toast.LENGTH_LONG).show();
            } else if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.S_V2) {
                toast(R.string.clipboard);
            }
        } catch (RuntimeException e) {
            toast(R.string.remarkor_marker_copy_failed);
        }
        backToEditor(range[0], range[0]);
    }

    private void copyToNewFile(final int[] range, final String markerName) {
        if (isEmpty(range)) {
            return;
        }
        final String content = _editor.getText().subSequence(range[0], range[1]).toString();
        final String fileName = _file.getName();
        // The copy of an encrypted note must be encrypted too: notes.md.jenc keeps both endings
        final boolean encrypted = fileName.endsWith(".jenc");
        final String plain = encrypted ? fileName.substring(0, fileName.length() - ".jenc".length()) : fileName;
        final String plainExtension = GsFileUtils.getFilenameExtension(plain);
        final String extension = plainExtension + (encrypted ? ".jenc" : "");
        final String base = markerName != null ? markerName : plain.substring(0, plain.length() - plainExtension.length());
        String suggestion = base.replaceAll("[\\\\/:*?\"<>|]", "_").trim();
        if (suggestion.length() > 60) { // Header titles can be long
            suggestion = suggestion.substring(0, 60).trim();
        }
        final File folder = _file.getParentFile();
        String free = suggestion + extension;
        for (int i = 2; new File(folder, free).exists(); i++) {
            free = suggestion + " (" + i + ")" + extension;
        }

        final EditText input = new EditText(_activity);
        input.setSingleLine(true);
        input.setText(free);
        askForText(R.string.remarkor_marker_copy_to_file, input, name -> {
            final File target = new File(folder, name);
            if (name.trim().isEmpty() || name.contains("/") || target.exists()) {
                toast(R.string.remarkor_marker_bad_file_name); // Never overwrite
                return false;
            }
            if (new Document(target).saveContent(_activity, content, null, true)) {
                Toast.makeText(_activity, _activity.getString(R.string.remarkor_marker_saved_as, name), Toast.LENGTH_SHORT).show();
            } else {
                toast(R.string.remarkor_marker_copy_failed);
            }
            return true;
        });
    }

    private void searchIn(final int[] range) {
        if (isEmpty(range)) {
            return;
        }
        _editor.postDelayed(() -> {
            _editor.requestFocus();
            TextViewUtils.setSelectionAndShow(_editor, range[0], range[1]);
            // The selection above is only set in the next step, the search has to come after it
            _editor.post(_searchInSelection);
        }, 250); // The dialog has to be gone first
    }

    private void pasteFromFile(final ReMarkorMarkers.Point point) {
        final String before = _editor.getText().toString(); // The point belongs to this text
        MarkorFileBrowserFactory.showFileDialog(new GsFileBrowserOptions.SelectionListenerAdapter() {
                    @Override
                    public void onFsViewerSelected(String request, File file, final Integer lineNumber) {
                        final String content = ReMarkorDocumentReader.read(_activity, file);
                        if (content == null || content.isEmpty()) {
                            toast(R.string.remarkor_marker_nothing);
                            return;
                        }
                        final Editable text = _editor.getText();
                        if (!TextUtils.equals(before, text.toString())) {
                            toast(R.string.remarkor_marker_text_changed);
                            return;
                        }
                        final int at = Math.min(text.length(), ReMarkorMarkers.pastePosition(text, point));
                        final String insert = ReMarkorMarkers.onOwnLines(text, at, content);
                        _editor.withAutoFormatDisabled(() -> text.insert(at, insert));
                        backToEditor(at, at);
                    }

                    @Override
                    public void onFsViewerConfig(GsFileBrowserOptions.Options dopt) {
                        dopt.titleText = R.string.select;
                    }
                }, _fragments, _activity,
                (context, file) -> file != null && (file.isDirectory() || GsFileUtils.isTextFile(file) || Document.isEncrypted(file))
        );
    }

    // ------------------------------------------------------------------ Helpers

    // The dialog works with places in the text. If the file is reloaded with other content
    // meanwhile, they are wrong, so it closes
    private void closeIfTextChanges(final AlertDialog dialog) {
        final TextWatcher watcher = GsTextWatcherAdapter.after(s -> {
            if (dialog.isShowing()) {
                dialog.dismiss();
                toast(R.string.remarkor_marker_text_changed);
            }
        });
        _editor.addTextChangedListener(watcher);
        // Runs a moment after closing, so not while the editor is telling its listeners
        dialog.setOnDismissListener(d -> _editor.removeTextChangedListener(watcher));
    }

    private boolean isEmpty(final int[] range) {
        if (range[1] > range[0]) {
            return false;
        }
        toast(R.string.remarkor_marker_nothing);
        return true;
    }

    // Selects (or places the cursor) and brings up the keyboard, so the selection stays usable
    private void backToEditor(final int from, final int to) {
        _editor.postDelayed(() -> {
            _editor.requestFocus();
            TextViewUtils.setSelectionAndShow(_editor, from, to);
            GsContextUtils.instance.showSoftKeyboard(_activity, true, _editor);
        }, 250); // The dialog has to be gone first
    }

    private interface TextAnswer {
        /** True to close the dialog. */
        boolean accept(String text);
    }

    private void askForText(final @StringRes int title, final EditText input, final TextAnswer answer) {
        final AlertDialog dialog = new AlertDialog.Builder(_activity, DIALOG_STYLE)
                .setTitle(title)
                .setView(input)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok, null)
                .show();
        // Set afterwards, so a refused name leaves the dialog open
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            if (answer.accept(input.getText().toString())) {
                dialog.dismiss();
            }
        });
        input.requestFocus();
    }

    private LinearLayout column() {
        final LinearLayout layout = new LinearLayout(_activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    // A row of buttons, pushed to the right
    private LinearLayout row(final LinearLayout buttons) {
        final LinearLayout row = new LinearLayout(_activity);
        row.setGravity(Gravity.END);
        buttons.addView(row, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(BUTTON_HEIGHT)));
        return row;
    }

    private boolean fitsInOneRow(final int room, final int... texts) {
        int needed = 0;
        for (final int text : texts) {
            final Button button = newButton(text);
            button.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
            needed += button.getMeasuredWidth();
        }
        return needed <= room;
    }

    // Only as wide as its text, so that more of them fit side by side
    private Button newButton(final @StringRes int text) {
        final Button button = new Button(_activity, null, android.R.attr.borderlessButtonStyle);
        button.setText(text);
        button.setAllCaps(false);
        button.setMinWidth(0);
        button.setMinimumWidth(0);
        button.setPadding(dp(10), 0, dp(10), 0);
        return button;
    }

    private void button(final AlertDialog dialog, final LinearLayout row, final @StringRes int text, final Runnable action) {
        final Button button = newButton(text);
        button.setOnClickListener((View v) -> {
            dialog.dismiss();
            action.run();
        });
        row.addView(button, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.MATCH_PARENT));
    }

    private int dp(final int value) {
        return (int) (value * _activity.getResources().getDisplayMetrics().density);
    }

    private void toast(final @StringRes int text) {
        Toast.makeText(_activity, text, Toast.LENGTH_SHORT).show();
    }
}
