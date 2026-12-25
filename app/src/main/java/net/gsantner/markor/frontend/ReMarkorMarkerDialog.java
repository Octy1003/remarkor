// Added for ReMarkor
package net.gsantner.markor.frontend;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Build;
import android.text.Editable;
import android.view.Gravity;
import android.view.View;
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

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** "Add marker" and "Markers" of the editor's Tools menu. */
public final class ReMarkorMarkerDialog {
    private static final int DIALOG_STYLE = R.style.Theme_AppCompat_DayNight_Dialog_Rounded;

    private final Activity _activity;
    private final FragmentManager _fragments;
    private final HighlightingEditor _editor;
    private final File _file;
    private final Runnable _searchInSelection;
    private final String _format;

    public ReMarkorMarkerDialog(final Activity activity, final FragmentManager fragments, final HighlightingEditor editor,
                                final File file, final Runnable searchInSelection) {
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
        input.setHint(R.string.remarkor_marker_name);
        askForText(R.string.remarkor_add_marker, input, name -> {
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

    // ------------------------------------------------------------------ Markers

    public void showList() {
        final CharSequence text = _editor.getText();
        final List<ReMarkorMarkers.Point> markers = ReMarkorMarkers.find(text, _format);
        final Map<String, Integer> uses = new HashMap<>();
        for (final ReMarkorMarkers.Point marker : markers) {
            uses.put(marker.name, (uses.containsKey(marker.name) ? uses.get(marker.name) : 0) + 1);
        }
        final List<ReMarkorMarkers.Point> points = new ArrayList<>(markers);
        points.add(0, new ReMarkorMarkers.Point(null, 0, 0));
        points.add(new ReMarkorMarkers.Point(null, text.length(), text.length()));

        final LinearLayout list = column();
        final LinearLayout buttons = column();
        buttons.setGravity(Gravity.END);
        final ScrollView scroll = new ScrollView(_activity);
        scroll.addView(list);
        final LinearLayout root = column();
        final int pad = (int) (16 * _activity.getResources().getDisplayMetrics().density);
        root.setPadding(pad, pad / 2, pad, 0);
        // The list takes the room that is left over, the buttons always stay visible
        root.addView(scroll, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));
        root.addView(buttons);

        final AlertDialog dialog = new AlertDialog.Builder(_activity, DIALOG_STYLE)
                .setTitle(R.string.remarkor_markers)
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
            if (point.isMarker()) {
                box.setText(_activity.getString(R.string.remarkor_marker_row, point.name, line));
            } else {
                box.setText(i == 0 ? R.string.remarkor_marker_document_start : R.string.remarkor_marker_document_end);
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
    }

    private void showButtons(final AlertDialog dialog, final LinearLayout buttons, final List<ReMarkorMarkers.Point> picked) {
        buttons.removeAllViews();
        if (picked.isEmpty()) {
            final TextView hint = new TextView(_activity);
            hint.setText(R.string.remarkor_marker_hint);
            buttons.addView(hint);
        } else if (picked.size() == 1) {
            final ReMarkorMarkers.Point point = picked.get(0);
            button(dialog, buttons, R.string.remarkor_marker_paste_from_file, () -> pasteFromFile(point));
        } else {
            final boolean ordered = picked.get(0).start <= picked.get(1).start;
            final ReMarkorMarkers.Point first = picked.get(ordered ? 0 : 1);
            final ReMarkorMarkers.Point second = picked.get(ordered ? 1 : 0);
            final int[] range = ReMarkorMarkers.between(_editor.getText(), first, second);
            final ReMarkorMarkers.Point named = first.isMarker() ? first : second;
            button(dialog, buttons, R.string.delete, () -> delete(range));
            button(dialog, buttons, R.string.remarkor_marker_copy, () -> copy(range));
            button(dialog, buttons, R.string.remarkor_marker_copy_to_file, () -> copyToNewFile(range, named.name));
            button(dialog, buttons, R.string.remarkor_marker_search_in, () -> searchIn(range));
            button(dialog, buttons, R.string.select, () -> backToEditor(range[0], range[1]));
        }
    }

    // ------------------------------------------------------------------ Actions

    private void delete(final int[] range) {
        if (isEmpty(range)) {
            return;
        }
        new AlertDialog.Builder(_activity, DIALOG_STYLE)
                .setTitle(R.string.confirm_delete)
                .setMessage(_activity.getString(R.string.remarkor_marker_delete_count, range[1] - range[0]))
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.delete, (d, w) -> {
                    _editor.withAutoFormatDisabled(() -> _editor.getText().delete(range[0], range[1]));
                    backToEditor(range[0], range[0]);
                })
                .show();
    }

    private void copy(final int[] range) {
        if (isEmpty(range)) {
            return;
        }
        if (range[1] - range[0] > ReMarkorMarkers.COPY_LIMIT) {
            toast(R.string.remarkor_marker_too_long);
            return;
        }
        try {
            final ClipboardManager clipboard = (ClipboardManager) _activity.getSystemService(Context.CLIPBOARD_SERVICE);
            clipboard.setPrimaryClip(ClipData.newPlainText(_file.getName(), _editor.getText().subSequence(range[0], range[1]).toString()));
            // Newer Android shows its own note after copying
            if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.S_V2) {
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
        final String suggestion = base.replaceAll("[\\\\/:*?\"<>|]", "_").trim();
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
            _searchInSelection.run();
        }, 250); // The dialog has to be gone first
    }

    private void pasteFromFile(final ReMarkorMarkers.Point point) {
        MarkorFileBrowserFactory.showFileDialog(new GsFileBrowserOptions.SelectionListenerAdapter() {
                    @Override
                    public void onFsViewerSelected(String request, File file, final Integer lineNumber) {
                        final String content = ReMarkorDocumentReader.read(_activity, file);
                        if (content == null || content.isEmpty()) {
                            toast(R.string.remarkor_marker_nothing);
                            return;
                        }
                        final Editable text = _editor.getText();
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

    private void button(final AlertDialog dialog, final LinearLayout buttons, final @StringRes int text, final Runnable action) {
        final Button button = new Button(_activity, null, android.R.attr.borderlessButtonStyle);
        button.setText(text);
        button.setAllCaps(false);
        button.setOnClickListener((View v) -> {
            dialog.dismiss();
            action.run();
        });
        buttons.addView(button, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));
    }

    private void toast(final @StringRes int text) {
        Toast.makeText(_activity, text, Toast.LENGTH_SHORT).show();
    }
}
