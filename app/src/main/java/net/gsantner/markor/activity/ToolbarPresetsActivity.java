// Added for ReMarkor
package net.gsantner.markor.activity;

import static androidx.recyclerview.widget.ItemTouchHelper.ACTION_STATE_DRAG;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.util.Consumer;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import net.gsantner.markor.R;
import net.gsantner.markor.format.ActionButtonBase;
import net.gsantner.markor.format.asciidoc.AsciidocActionButtons;
import net.gsantner.markor.format.markdown.MarkdownActionButtons;
import net.gsantner.markor.format.orgmode.OrgmodeActionButtons;
import net.gsantner.markor.format.plaintext.PlaintextActionButtons;
import net.gsantner.markor.format.todotxt.TodoTxtActionButtons;
import net.gsantner.markor.format.wikitext.WikitextActionButtons;
import net.gsantner.markor.util.ReMarkorMenus;
import net.gsantner.markor.util.ReMarkorToolbarPresets;
import net.gsantner.markor.util.ToolbarPreset;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Edits the toolbar presets: which tools a preset has, and in which order.
 * One list holds the tools of every file type. A file type only shows the ones it has.
 */
public class ToolbarPresetsActivity extends MarkorBaseActivity {

    private ReMarkorToolbarPresets _presets;
    private Map<String, ActionButtonBase.ActionItem> _tools;
    private ToolbarPreset _preset;
    private final List<String> _order = new ArrayList<>();
    private final Set<String> _disabled = new HashSet<>();
    private ToolAdapter _adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.action_order_activity);

        setSupportActionBar(findViewById(R.id.toolbar));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        findViewById(R.id.showActionBarSwitch).setVisibility(View.GONE); // Presets always show the toolbar

        _presets = ReMarkorToolbarPresets.get(this);
        _tools = collectTools();

        List<ToolbarPreset> all = _presets.all();
        if (all.isEmpty()) {
            _presets.create(getString(R.string.toolbar_preset_default_name), new ArrayList<>(_tools.keySet()), new HashSet<>());
            all = _presets.all();
        }
        loadPreset(all.get(0));

        final RecyclerView recycler = findViewById(R.id.action_order_activity_recycler);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        _adapter = new ToolAdapter();
        new ItemTouchHelper(new ReorderCallback()).attachToRecyclerView(recycler);
        recycler.setHasFixedSize(true);
        recycler.setAdapter(_adapter);
    }

    /** Every tool of every file type, once. Tools are keyed by signature, the first file type to have a tool decides how it is shown. */
    private Map<String, ActionButtonBase.ActionItem> collectTools() {
        final ActionButtonBase[] formats = {
                new MarkdownActionButtons(this, null),
                new TodoTxtActionButtons(this, null),
                new OrgmodeActionButtons(this, null),
                new AsciidocActionButtons(this, null),
                new WikitextActionButtons(this, null),
                new PlaintextActionButtons(this, null),
        };
        final Map<String, ActionButtonBase.ActionItem> tools = new LinkedHashMap<>();
        for (final ActionButtonBase format : formats) {
            final Map<String, ActionButtonBase.ActionItem> own = format.getActiveActionMap();
            for (final String key : format.getActionOrder()) {
                final ActionButtonBase.ActionItem item = own.get(key);
                if (item != null) {
                    final String signature = ReMarkorToolbarPresets.signature(this, item);
                    if (!tools.containsKey(signature)) { // Bold of Markdown and Bold of Org-mode are one tool
                        tools.put(signature, item);
                    }
                }
            }
        }
        return tools;
    }

    private void loadPreset(final ToolbarPreset preset) {
        _preset = preset;
        _order.clear();
        _disabled.clear();
        for (final String key : preset.order) {
            if (_tools.containsKey(key) && !_order.contains(key)) {
                _order.add(key);
            }
        }
        for (final String key : _tools.keySet()) { // Tools added to the app after the preset was saved
            if (!_order.contains(key)) {
                _order.add(key);
            }
        }
        _disabled.addAll(preset.disabled);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(preset.name);
        }
        if (_adapter != null) {
            _adapter.notifyDataSetChanged();
        }
    }

    private void saveCurrent() {
        _preset.order.clear();
        _preset.order.addAll(_order);
        _preset.disabled.clear();
        _preset.disabled.addAll(_disabled);
        _presets.save(_preset);
    }

    @Override
    protected void onPause() {
        super.onPause();
        saveCurrent();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.toolbar_presets__menu, menu);
        _cu.tintMenuItems(menu, true, _appSettings.getBarForegroundColor());
        ReMarkorMenus.tintPopupIcons(this, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        final int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.action_preset_choose) {
            chooseDialog();
            return true;
        } else if (id == R.id.action_preset_new) {
            askNewPreset();
            return true;
        } else if (id == R.id.action_preset_rename) {
            askName(R.string.toolbar_preset_rename, _preset.name, name -> {
                _preset.name = name;
                saveCurrent();
                loadPreset(_preset);
            });
            return true;
        } else if (id == R.id.action_preset_delete) {
            deleteCurrent();
            return true;
        }
        return false;
    }

    private void chooseDialog() {
        saveCurrent();
        final List<ToolbarPreset> all = _presets.all();
        final String[] names = new String[all.size()];
        int checked = 0;
        for (int i = 0; i < names.length; i++) {
            names[i] = all.get(i).name;
            if (all.get(i).id.equals(_preset.id)) {
                checked = i;
            }
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.toolbar_preset_choose)
                .setSingleChoiceItems(names, checked, (dialog, which) -> {
                    loadPreset(all.get(which));
                    dialog.dismiss();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void deleteCurrent() {
        final List<ToolbarPreset> all = _presets.all();
        if (all.size() <= 1) {
            Toast.makeText(this, R.string.toolbar_preset_keep_one, Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.toolbar_preset_delete)
                .setMessage(_preset.name)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    _presets.delete(_preset.id);
                    loadPreset(_presets.all().get(0));
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    /** Asks for a name, and whether the new preset starts as a copy of the open one or with every tool on. */
    private void askNewPreset() {
        final EditText input = new EditText(this);
        input.setHint(R.string.toolbar_preset_name);
        input.setSingleLine(true);
        final CheckBox copy = new CheckBox(this);
        copy.setText(R.string.toolbar_preset_copy_open);
        final LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        final int pad = Math.round(getResources().getDisplayMetrics().density * 20);
        box.setPadding(pad, pad / 2, pad, 0);
        box.addView(input);
        box.addView(copy);
        new AlertDialog.Builder(this)
                .setTitle(R.string.toolbar_preset_new)
                .setView(box)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    final String name = input.getText().toString().trim();
                    if (name.isEmpty()) {
                        return;
                    }
                    saveCurrent();
                    if (copy.isChecked()) {
                        loadPreset(_presets.create(name, _preset.order, _preset.disabled));
                    } else {
                        loadPreset(_presets.create(name, _tools.keySet(), new HashSet<String>()));
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void askName(@StringRes final int title, final String initial, final Consumer<String> onName) {
        final EditText input = new EditText(this);
        input.setHint(R.string.toolbar_preset_name);
        input.setSingleLine(true);
        input.setText(initial);
        input.setSelection(initial.length());
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setView(input)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    final String name = input.getText().toString().trim();
                    if (!name.isEmpty()) {
                        onName.accept(name);
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private static class Holder extends RecyclerView.ViewHolder {
        private final RelativeLayout _row;

        private Holder(final View row) {
            super(row);
            _row = (RelativeLayout) row;
        }

        private void bind(final ActionButtonBase.ActionItem action, final String key, final Set<String> disabled) {
            final SwitchCompat enabled = _row.findViewById(R.id.enabled_switch);
            enabled.setOnCheckedChangeListener(null);
            enabled.setChecked(!disabled.contains(key));
            enabled.setOnCheckedChangeListener((button, isChecked) -> {
                if (isChecked) {
                    disabled.remove(key);
                } else {
                    disabled.add(key);
                }
            });

            ((ImageView) _row.findViewById(R.id.action_icon)).setImageResource(action.iconId);
            ((TextView) _row.findViewById(R.id.action_text)).setText(action.stringId);

            _row.findViewById(R.id.is_edit_mode_action).setVisibility(
                    action.displayMode == ActionButtonBase.ActionItem.DisplayMode.ANY || action.displayMode == ActionButtonBase.ActionItem.DisplayMode.EDIT ? View.VISIBLE : View.INVISIBLE);
            _row.findViewById(R.id.is_view_mode_action).setVisibility(
                    action.displayMode == ActionButtonBase.ActionItem.DisplayMode.ANY || action.displayMode == ActionButtonBase.ActionItem.DisplayMode.VIEW ? View.VISIBLE : View.INVISIBLE);
        }
    }

    private class ToolAdapter extends RecyclerView.Adapter<Holder> {
        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull final ViewGroup parent, final int viewType) {
            return new Holder(getLayoutInflater().inflate(R.layout.action_order_item, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull final Holder holder, final int position) {
            final String key = _order.get(position);
            holder.bind(_tools.get(key), key, _disabled);
        }

        @Override
        public int getItemCount() {
            return _order.size();
        }
    }

    private class ReorderCallback extends ItemTouchHelper.SimpleCallback {
        private ReorderCallback() {
            super(ItemTouchHelper.UP | ItemTouchHelper.DOWN, 0);
        }

        @Override
        public boolean onMove(@NonNull final RecyclerView recyclerView, @NonNull final RecyclerView.ViewHolder viewHolder, @NonNull final RecyclerView.ViewHolder target) {
            final int from = viewHolder.getAbsoluteAdapterPosition();
            final int to = target.getAbsoluteAdapterPosition();
            _order.add(to, _order.remove(from));
            _adapter.notifyItemMoved(from, to);
            return true;
        }

        @Override
        public void onSwiped(@NonNull final RecyclerView.ViewHolder viewHolder, final int direction) {
            // No swiping
        }

        @Override
        public void onSelectedChanged(final RecyclerView.ViewHolder holder, final int actionState) {
            if (actionState == ACTION_STATE_DRAG && holder != null) {
                holder.itemView.setAlpha(0.5f);
            }
        }

        @Override
        public void clearView(@NonNull final RecyclerView recyclerView, @NonNull final RecyclerView.ViewHolder holder) {
            super.clearView(recyclerView, holder);
            holder.itemView.setAlpha(1.0f);
        }
    }
}
