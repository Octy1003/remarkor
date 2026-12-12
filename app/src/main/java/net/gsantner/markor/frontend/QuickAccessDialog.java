// Added for ReMarkor
package net.gsantner.markor.frontend;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.text.format.DateUtils;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import net.gsantner.markor.R;
import net.gsantner.markor.model.AppSettings;
import net.gsantner.markor.util.ReMarkorBookmarks;
import net.gsantner.markor.util.ReMarkorFileFinder;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The Quick access dialog: bookmarked files and folders (drag the handle to reorder, hold a row to remove it)
 * and the most recently opened files. Tapping a row hands the file or folder to the caller.
 */
public final class QuickAccessDialog {
    private static final int TYPE_HEADER = 0;
    private static final int TYPE_HINT = 1;
    private static final int TYPE_BOOKMARK = 2;
    private static final int TYPE_RECENT = 3;

    public interface OnOpen {
        void open(File fileOrFolder);
    }

    private static final class Row {
        final int type;
        final File file; // Not for headers and the hint
        final @StringRes int title; // Only for headers

        Row(final int type, final File file, final @StringRes int title) {
            this.type = type;
            this.file = file;
            this.title = title;
        }
    }

    private final Activity _activity;
    private final ReMarkorBookmarks _bookmarks;
    private final AppSettings _appSettings;
    private final OnOpen _onOpen;
    private final List<Row> _rows = new ArrayList<>();
    private RowAdapter _adapter;
    private ItemTouchHelper _touchHelper;
    private AlertDialog _dialog;
    private boolean _searching; // A search for a missing entry is running, more taps are ignored until it is done

    private QuickAccessDialog(final Activity activity, final OnOpen onOpen) {
        _activity = activity;
        _bookmarks = ReMarkorBookmarks.get(activity);
        _appSettings = AppSettings.get(activity);
        _onOpen = onOpen;
    }

    public static void show(final Activity activity, final OnOpen onOpen) {
        new QuickAccessDialog(activity, onOpen).show();
    }

    private void show() {
        final RecyclerView list = (RecyclerView) _activity.getLayoutInflater().inflate(R.layout.quick_access__dialog, null);
        list.setLayoutManager(new LinearLayoutManager(_activity));
        rebuildRows();
        _adapter = new RowAdapter();
        list.setAdapter(_adapter);
        _touchHelper = new ItemTouchHelper(new ReorderCallback());
        _touchHelper.attachToRecyclerView(list);

        _dialog = new AlertDialog.Builder(_activity, R.style.Theme_AppCompat_DayNight_Dialog_Rounded)
                .setTitle(R.string.quick_access)
                .setView(list)
                .setNegativeButton(R.string.cancel, null)
                .create();
        _dialog.show();
        // Always wide, not as wide as the longest file name
        if (_dialog.getWindow() != null) {
            final android.util.DisplayMetrics metrics = _activity.getResources().getDisplayMetrics();
            final int width = Math.min((int) (metrics.widthPixels * 0.92f), (int) (480 * metrics.density));
            _dialog.getWindow().setLayout(width, android.view.WindowManager.LayoutParams.WRAP_CONTENT);
        }
    }

    private void rebuildRows() {
        _rows.clear();
        _rows.add(new Row(TYPE_HEADER, null, R.string.bookmarks));
        final List<File> bookmarks = _bookmarks.all();
        if (bookmarks.isEmpty()) {
            _rows.add(new Row(TYPE_HINT, null, 0));
        }
        for (final File file : bookmarks) {
            _rows.add(new Row(TYPE_BOOKMARK, file, 0));
        }
        final List<File> recent = _bookmarks.recent();
        if (!recent.isEmpty()) {
            _rows.add(new Row(TYPE_HEADER, null, R.string.recently_opened));
            for (final File file : recent) {
                _rows.add(new Row(TYPE_RECENT, file, 0));
            }
        }
        if (_adapter != null) {
            _adapter.notifyDataSetChanged();
        }
    }

    private void open(final File file, final boolean isBookmark) {
        if (!file.exists()) {
            findReplacement(file, isBookmark);
            return;
        }
        _dialog.dismiss();
        _onOpen.open(file);
    }

    /**
     * For an entry that is gone (renamed or moved): lists files that look like it so the person can point to the new one.
     * A bookmark is swapped in place, so it keeps its position. A recent file is just opened.
     */
    private void findReplacement(final File missing, final boolean isBookmark) {
        if (_searching) {
            return;
        }
        _searching = true;
        final Toast searching = Toast.makeText(_activity, R.string.quick_access_searching, Toast.LENGTH_SHORT);
        searching.show();
        new Thread(() -> {
            final List<File> candidates = ReMarkorFileFinder.similarTo(missing, _appSettings.getNotebookDirectory());
            _activity.runOnUiThread(() -> {
                searching.cancel();
                _searching = false;
                if (_activity.isFinishing() || _activity.isDestroyed()) { // Destroyed: the phone was rotated during the search
                    return;
                }
                if (candidates.isEmpty()) {
                    Toast.makeText(_activity, R.string.quick_access_nothing_found, Toast.LENGTH_LONG).show();
                    return;
                }
                final String root = _appSettings.getNotebookDirectory().getAbsolutePath() + File.separator;
                MarkorDialogFactory.selectItemDialog(_activity, R.string.quick_access_find, candidates, f -> {
                    final String path = f.getAbsolutePath();
                    return path.startsWith(root) ? path.substring(root.length()) : path; // Whole folder name only, so /Notes2 is not shortened by /Notes
                }, found -> {
                    if (isBookmark) {
                        _bookmarks.replace(missing, found);
                        rebuildRows();
                    } else {
                        _dialog.dismiss();
                        _onOpen.open(found);
                    }
                });
            });
        }).start();
    }

    private void askRemove(final File file) {
        new AlertDialog.Builder(_activity, R.style.Theme_AppCompat_DayNight_Dialog_Rounded)
                .setTitle(file.getName())
                .setMessage(R.string.quick_access_remove_question)
                .setPositiveButton(R.string.remove_bookmark, (dialog, which) -> {
                    _bookmarks.remove(Collections.singletonList(file));
                    rebuildRows();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    /** "just now", "34 min ago", "2 h ago", "3 days ago", or the date once it is a month old. Short, so the file name keeps the space. */
    private String shortAge(final long modified) {
        final long minutes = Math.max(0, (System.currentTimeMillis() - modified) / DateUtils.MINUTE_IN_MILLIS);
        final long hours = minutes / 60;
        final long days = hours / 24;
        if (minutes < 1) {
            return _activity.getString(R.string.quick_access_age_now);
        } else if (hours < 1) {
            return _activity.getString(R.string.quick_access_age_minutes, (int) minutes);
        } else if (days < 1) {
            return _activity.getString(R.string.quick_access_age_hours, (int) hours);
        } else if (days < 30) {
            return _activity.getResources().getQuantityString(R.plurals.quick_access_age_days, (int) days, (int) days);
        }
        return DateUtils.formatDateTime(_activity, modified, DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_SHOW_YEAR | DateUtils.FORMAT_NUMERIC_DATE);
    }

    /** Files that are gone are shown dimmed. */
    private static float restingAlpha(final Row row) {
        return row.file != null && !row.file.exists() ? 0.5f : 1f;
    }

    private void saveOrder() {
        final List<File> ordered = new ArrayList<>();
        for (final Row row : _rows) {
            if (row.type == TYPE_BOOKMARK) {
                ordered.add(row.file);
            }
        }
        _bookmarks.setOrder(ordered);
    }

    private static final class SimpleHolder extends RecyclerView.ViewHolder {
        private SimpleHolder(final View view) {
            super(view);
        }
    }

    private final class ItemHolder extends RecyclerView.ViewHolder {
        private final ImageView _icon;
        private final TextView _title;
        private final TextView _description;
        private final ImageView _handle;

        private ItemHolder(final View view) {
            super(view);
            _icon = view.findViewById(R.id.quick_access__icon);
            _title = view.findViewById(R.id.quick_access__title);
            _description = view.findViewById(R.id.quick_access__description);
            _handle = view.findViewById(R.id.quick_access__drag_handle);
        }

        @SuppressLint("ClickableViewAccessibility")
        private void bind(final Row row) {
            final File file = row.file;
            final boolean exists = file.exists();
            final boolean isBookmark = row.type == TYPE_BOOKMARK;

            _icon.setImageResource(file.isDirectory() ? R.drawable.ic_folder_gray_24dp : R.drawable.ic_file_gray_24dp);
            _title.setText(file.getName());
            if (!exists) {
                _description.setText(R.string.quick_access_missing);
            } else if (isBookmark) {
                _description.setText(DateUtils.formatDateTime(_activity, file.lastModified(),
                        DateUtils.FORMAT_SHOW_TIME | DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_SHOW_YEAR | DateUtils.FORMAT_NUMERIC_DATE));
            } else {
                // The list is in the order files were opened, but only the edit time is known, so the label says so
                _description.setText(_activity.getString(R.string.quick_access_last_edited, shortAge(file.lastModified())));
            }
            itemView.setAlpha(restingAlpha(row));
            itemView.setOnClickListener(v -> open(file, isBookmark));

            _handle.setVisibility(isBookmark ? View.VISIBLE : View.GONE);
            if (isBookmark) {
                itemView.setOnLongClickListener(v -> {
                    askRemove(file);
                    return true;
                });
                // Only the handle drags, so holding the row itself can ask to remove it
                _handle.setOnTouchListener((v, event) -> {
                    if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                        _touchHelper.startDrag(this);
                    }
                    return false;
                });
            } else {
                itemView.setOnLongClickListener(null);
                _handle.setOnTouchListener(null);
            }
        }
    }

    private final class RowAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
        @Override
        public int getItemViewType(final int position) {
            return _rows.get(position).type;
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull final ViewGroup parent, final int viewType) {
            // The activity's inflater, so the tint set in the layouts is applied
            switch (viewType) {
                case TYPE_HEADER:
                    return new SimpleHolder(_activity.getLayoutInflater().inflate(R.layout.quick_access__header, parent, false));
                case TYPE_HINT:
                    return new SimpleHolder(_activity.getLayoutInflater().inflate(R.layout.quick_access__hint, parent, false));
                default:
                    return new ItemHolder(_activity.getLayoutInflater().inflate(R.layout.quick_access__item, parent, false));
            }
        }

        @Override
        public void onBindViewHolder(@NonNull final RecyclerView.ViewHolder holder, final int position) {
            final Row row = _rows.get(position);
            if (holder instanceof ItemHolder) {
                ((ItemHolder) holder).bind(row);
            } else if (row.type == TYPE_HEADER) {
                ((TextView) holder.itemView.findViewById(R.id.quick_access__header_text)).setText(row.title);
            }
        }

        @Override
        public int getItemCount() {
            return _rows.size();
        }
    }

    private final class ReorderCallback extends ItemTouchHelper.SimpleCallback {
        private ReorderCallback() {
            super(ItemTouchHelper.UP | ItemTouchHelper.DOWN, 0);
        }

        @Override
        public boolean isLongPressDragEnabled() {
            return false;
        }

        @Override
        public boolean canDropOver(@NonNull final RecyclerView recyclerView, @NonNull final RecyclerView.ViewHolder current, @NonNull final RecyclerView.ViewHolder target) {
            return target.getItemViewType() == TYPE_BOOKMARK;
        }

        @Override
        public boolean onMove(@NonNull final RecyclerView recyclerView, @NonNull final RecyclerView.ViewHolder viewHolder, @NonNull final RecyclerView.ViewHolder target) {
            final int from = viewHolder.getAbsoluteAdapterPosition();
            final int to = target.getAbsoluteAdapterPosition();
            if (from < 0 || to < 0) {
                return false;
            }
            _rows.add(to, _rows.remove(from));
            _adapter.notifyItemMoved(from, to);
            return true;
        }

        @Override
        public void onSwiped(@NonNull final RecyclerView.ViewHolder viewHolder, final int direction) {
            // No swiping
        }

        @Override
        public void onSelectedChanged(final RecyclerView.ViewHolder holder, final int actionState) {
            super.onSelectedChanged(holder, actionState);
            if (actionState == ItemTouchHelper.ACTION_STATE_DRAG && holder != null) {
                holder.itemView.setAlpha(0.5f);
            }
        }

        @Override
        public void clearView(@NonNull final RecyclerView recyclerView, @NonNull final RecyclerView.ViewHolder holder) {
            super.clearView(recyclerView, holder);
            final int position = holder.getAbsoluteAdapterPosition();
            holder.itemView.setAlpha(position >= 0 && position < _rows.size() ? restingAlpha(_rows.get(position)) : 1f);
            saveOrder();
        }
    }
}
