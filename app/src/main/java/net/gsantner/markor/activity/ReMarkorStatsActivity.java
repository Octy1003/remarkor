// Added for ReMarkor
package net.gsantner.markor.activity;

import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;

import com.rarepebble.colorpicker.ColorPickerView;

import net.gsantner.markor.R;
import net.gsantner.markor.frontend.ReMarkorStatsDiagram;
import net.gsantner.markor.model.AppSettings;
import net.gsantner.markor.util.ReMarkorColors;
import net.gsantner.markor.util.ReMarkorStats;
import net.gsantner.markor.util.ReMarkorStatsChart;
import net.gsantner.markor.util.ReMarkorStatsData;
import net.gsantner.opoc.util.GsContextUtils;
import net.gsantner.opoc.wrapper.GsCallback;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Seven days as a diagram, and the files of the day tapped in it. */
public class ReMarkorStatsActivity extends MarkorBaseActivity {
    private static final int DAYS = 7;
    private static final String STATE_WEEK = "week";
    private static final String STATE_DAY = "day";

    private int _weeksBack = 0;
    private int _selected = DAYS - 1;

    private AppSettings _settings;
    private ReMarkorStatsData _data;
    private List<String> _shades; // Files with an automatic color
    private int _textColor;

    private LinearLayout _page;
    private ReMarkorStatsDiagram _diagram;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.settings__activity);
        _settings = AppSettings.get(this);
        if (savedInstanceState != null) {
            _weeksBack = savedInstanceState.getInt(STATE_WEEK);
            _selected = savedInstanceState.getInt(STATE_DAY, DAYS - 1);
        }

        final Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(R.string.remarkor_statistics);
        setSupportActionBar(toolbar);
        toolbar.setNavigationIcon(R.drawable.ic_arrow_back_white_24dp);
        toolbar.setNavigationOnClickListener(view -> onBackPressed());

        _textColor = new TextView(this).getCurrentTextColor();
        _diagram = new ReMarkorStatsDiagram(this, _textColor, day -> {
            _selected = day;
            render();
        });
        _page = new LinearLayout(this);
        _page.setOrientation(LinearLayout.VERTICAL);
        _page.setPadding(dp(16), dp(8), dp(16), dp(24));
        final ScrollView scroll = new ScrollView(this);
        scroll.addView(_page);
        ((ViewGroup) findViewById(R.id.settings__activity__fragment_placeholder)).addView(scroll);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_WEEK, _weeksBack);
        outState.putInt(STATE_DAY, _selected);
    }

    @Override
    protected void onResume() {
        super.onResume();
        render();
    }

    // ---------------------------------------------------------------------------------------------

    private void render() {
        _data = ReMarkorStats.get(this).snapshot();
        final int diagram = _settings.getStatisticsDiagram();
        final boolean byCategory = (diagram & 1) != 0;
        final boolean typed = (diagram & 2) != 0;
        final long minimum = 1000L * _settings.getStatisticsMinimumSeconds();

        final List<Date> dates = new ArrayList<>();
        final List<String> days = new ArrayList<>();
        final List<Map<String, Long>> values = new ArrayList<>();
        for (int i = 0; i < DAYS; i++) {
            final Calendar calendar = Calendar.getInstance();
            calendar.add(Calendar.DAY_OF_MONTH, i - (DAYS - 1) - DAYS * _weeksBack);
            dates.add(calendar.getTime());
            days.add(new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(calendar.getTime()));
            values.add(ReMarkorStatsChart.bar(_data, days.get(i), byCategory, typed, minimum));
        }
        _shades = ReMarkorStatsChart.shadeOrder(_data, days, minimum);
        if (!byCategory) {
            ReMarkorStatsChart.groupSmall(values, ReMarkorStatsChart.MAX_FILES);
        }

        _page.removeAllViews();
        addWeekRow(dates);

        // What the colors stand for
        final Set<String> used = new LinkedHashSet<>();
        for (final Map<String, Long> bar : values) {
            used.addAll(bar.keySet());
        }
        final List<String> keys = ReMarkorStatsChart.order(_data, byCategory, used);
        final LinearLayout legend = new LinearLayout(this);
        for (final String key : keys) {
            final View square = new View(this);
            square.setBackgroundColor(color(key, byCategory));
            final LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(dp(12), dp(12));
            size.setMargins(0, 0, dp(6), 0);
            legend.setGravity(Gravity.CENTER_VERTICAL);
            legend.addView(square, size);
            final TextView name = text(name(key, byCategory), 14, false);
            name.setPadding(0, 0, dp(16), 0);
            legend.addView(name);
        }
        final HorizontalScrollView legendScroll = new HorizontalScrollView(this);
        legendScroll.addView(legend);
        _page.addView(legendScroll);

        showDiagram(dates, values, keys, typed);
        _page.addView(_diagram, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(260)));

        final int[] diagramNames = {R.string.remarkor_statistics_diagram_time_file, R.string.remarkor_statistics_diagram_time_category,
                R.string.remarkor_statistics_diagram_typed_file, R.string.remarkor_statistics_diagram_typed_category};
        addRow(R.drawable.ic_remarkor_statistics_black_24dp, _textColor, getString(R.string.remarkor_statistics_diagram),
                getString(diagramNames[diagram & 3]), () -> chooseDiagram(diagramNames));
        addRow(R.drawable.ic_baseline_keyboard_arrow_down_24, _textColor, getString(R.string.remarkor_statistics_categories),
                getString(R.string.remarkor_statistics_categories_summary), this::editCategories);

        final TextView header = text(getString(R.string.remarkor_statistics_files) + " \u00B7 "
                + new SimpleDateFormat("EEEE, d MMM", Locale.getDefault()).format(dates.get(_selected)), 16, true);
        header.setPadding(0, dp(16), 0, dp(4));
        _page.addView(header);

        final String day = days.get(_selected);
        final List<String> files = ReMarkorStatsChart.files(_data, day, minimum);
        if (files.isEmpty()) {
            _page.addView(text(getString(R.string.remarkor_statistics_empty), 14, false));
        }
        for (final String path : files) {
            final long[] n = _data.days.get(day).get(path);
            final long change = n[ReMarkorStatsData.TYPED] + n[ReMarkorStatsData.PASTED]
                    - n[ReMarkorStatsData.REMOVED] - n[ReMarkorStatsData.REMOVED_BULK];
            final String details = getString(R.string.remarkor_statistics_times,
                    duration(n[ReMarkorStatsData.EDIT_MS]), duration(n[ReMarkorStatsData.VIEW_MS])) + "\n"
                    + getString(R.string.remarkor_statistics_characters, (change > 0 ? "+" : "") + change, n[ReMarkorStatsData.TYPED]);
            addRow(R.drawable.ic_insert_drive_file_black_24dp, fileColor(path, byCategory),
                    new File(path).getName(), details, () -> askFile(path, n));
        }
    }

    private void addWeekRow(final List<Date> dates) {
        final SimpleDateFormat format = new SimpleDateFormat("d MMM", Locale.getDefault());
        final LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.addView(arrow(true, R.string.remarkor_statistics_previous, () -> {
            _weeksBack++;
            render();
        }));
        final TextView range = text(format.format(dates.get(0)) + " \u2013 " + format.format(dates.get(DAYS - 1)), 16, true);
        range.setGravity(Gravity.CENTER);
        row.addView(range, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        final View later = arrow(false, R.string.remarkor_statistics_next, () -> {
            _weeksBack--;
            render();
        });
        later.setVisibility(_weeksBack > 0 ? View.VISIBLE : View.INVISIBLE);
        row.addView(later);
        _page.addView(row);
    }

    private View arrow(final boolean back, final int description, final Runnable action) {
        final ImageButton button = new ImageButton(this);
        button.setImageResource(R.drawable.baseline_chevron_right_24);
        button.setColorFilter(_textColor);
        button.setRotation(back ? 180 : 0);
        button.setContentDescription(getString(description));
        button.setBackgroundResource(selectable());
        button.setPadding(dp(12), dp(12), dp(12), dp(12));
        button.setOnClickListener(v -> action.run());
        return button;
    }

    private void showDiagram(final List<Date> dates, final List<Map<String, Long>> values,
                             final List<String> keys, final boolean typed) {
        final boolean byCategory = (_settings.getStatisticsDiagram() & 1) != 0;
        final List<ReMarkorStatsDiagram.Bar> bars = new ArrayList<>();
        final SimpleDateFormat label = new SimpleDateFormat("EEE d", Locale.getDefault());
        long highest = 0;
        for (int i = 0; i < values.size(); i++) {
            final ReMarkorStatsDiagram.Bar bar = new ReMarkorStatsDiagram.Bar();
            bar.label = label.format(dates.get(i));
            long total = 0;
            for (final String key : keys) {
                final Long value = values.get(i).get(key);
                if (value != null) {
                    bar.parts.add(new long[]{value, color(key, byCategory)});
                    total += value;
                }
            }
            highest = Math.max(highest, total);
            bars.add(bar);
        }
        final long top = ReMarkorStatsChart.axisTop(highest, !typed);
        final String[] axis = new String[5];
        for (int i = 0; i < axis.length; i++) {
            final long value = top * i / (axis.length - 1);
            axis[i] = typed ? String.valueOf(value) : axisTime(value / 60_000);
        }
        _diagram.show(bars, top, axis,
                getString(typed ? R.string.remarkor_statistics_typed : R.string.remarkor_statistics_time),
                getString(R.string.remarkor_statistics_day), _selected);
    }

    private static String axisTime(final long minutes) {
        if (minutes < 60) {
            return minutes + " min";
        }
        return minutes % 60 == 0 ? minutes / 60 + " h" : minutes / 60 + " h " + minutes % 60;
    }

    private static String duration(final long ms) {
        final long seconds = ms / 1000;
        final long minutes = seconds / 60;
        if (minutes >= 60) {
            return minutes / 60 + " h " + minutes % 60 + " min";
        }
        return minutes > 0 ? minutes + " min" : seconds + " s";
    }

    // ---------------------------------------------------------------------------------------------

    private String name(final String key, final boolean byCategory) {
        if (ReMarkorStatsChart.OTHER.equals(key)) {
            return getString(R.string.remarkor_statistics_other);
        }
        if (byCategory && !_data.colorOf.containsKey(key)) {
            return key.isEmpty() ? getString(R.string.remarkor_statistics_category_none) : key;
        }
        return new File(key).getName();
    }

    private int color(final String key, final boolean byCategory) {
        if (ReMarkorStatsChart.OTHER.equals(key)) {
            return 0xFF707070;
        }
        if (byCategory && !_data.colorOf.containsKey(key)) {
            return key.isEmpty() ? 0xFFA0A0A0 : categoryColor(key);
        }
        final int chosen = ReMarkorStatsChart.chosenColor(_data, key);
        return chosen != 0 ? chosen : autoColor(_shades.indexOf(key));
    }

    // The color of a file's icon in the list, matching the diagram
    private int fileColor(final String path, final boolean byCategory) {
        final String category = _data.categoryOf.get(path);
        if (byCategory && !_data.colorOf.containsKey(path)) {
            return color(category == null ? ReMarkorStatsChart.NO_CATEGORY : category, true);
        }
        return color(path, false);
    }

    private int categoryColor(final String category) {
        final Integer chosen = _data.categories.get(category);
        return chosen != null && chosen != 0 ? chosen
                : autoColor(new ArrayList<>(_data.categories.keySet()).indexOf(category));
    }

    private int autoColor(final int index) {
        return ReMarkorStatsChart.autoColor(ReMarkorColors.chosenAccent(_settings), Math.max(0, index),
                GsContextUtils.instance.isDarkModeEnabled(this));
    }

    // ---------------------------------------------------------------------------------------------

    private AlertDialog.Builder dialog() {
        return new AlertDialog.Builder(this, R.style.Theme_AppCompat_DayNight_Dialog_Rounded);
    }

    private void change(final GsCallback.a1<ReMarkorStatsData> change) {
        ReMarkorStats.get(this).edit(change);
        render();
    }

    private void chooseDiagram(final int[] names) {
        final CharSequence[] options = new CharSequence[names.length];
        for (int i = 0; i < names.length; i++) {
            options[i] = getString(names[i]);
        }
        dialog().setTitle(R.string.remarkor_statistics_diagram)
                .setSingleChoiceItems(options, _settings.getStatisticsDiagram() & 3, (d, which) -> {
                    _settings.setStatisticsDiagram(which);
                    d.dismiss();
                    render();
                })
                .show();
    }

    private void askFile(final String path, final long[] n) {
        final String category = _data.categoryOf.get(path);
        final CharSequence[] options = {
                getString(R.string.remarkor_statistics_category) + ": "
                        + (category == null ? getString(R.string.remarkor_statistics_category_none) : category),
                getString(R.string.remarkor_statistics_color),
                getString(R.string.remarkor_statistics_details)};
        dialog().setTitle(new File(path).getName())
                .setItems(options, (d, which) -> {
                    if (which == 0) {
                        chooseCategory(path);
                    } else if (which == 1) {
                        chooseColor(color -> change(data -> {
                            if (color == 0) {
                                data.colorOf.remove(path);
                            } else {
                                data.colorOf.put(path, color);
                            }
                        }), color(path, false));
                    } else {
                        dialog().setTitle(new File(path).getName())
                                .setMessage(getString(R.string.remarkor_statistics_counts, n[ReMarkorStatsData.TYPED],
                                        n[ReMarkorStatsData.PASTED], n[ReMarkorStatsData.REMOVED], n[ReMarkorStatsData.REMOVED_BULK])
                                        .replace(" \u00B7 ", "\n") + "\n\n" + path)
                                .setPositiveButton(android.R.string.ok, null)
                                .show();
                    }
                })
                .show();
    }

    private void chooseCategory(final String path) {
        final List<String> categories = new ArrayList<>(_data.categories.keySet());
        final CharSequence[] options = new CharSequence[categories.size() + 2];
        options[0] = getString(R.string.remarkor_statistics_category_none);
        for (int i = 0; i < categories.size(); i++) {
            options[i + 1] = categories.get(i);
        }
        options[options.length - 1] = getString(R.string.remarkor_statistics_category_new);
        dialog().setTitle(R.string.remarkor_statistics_category)
                .setItems(options, (d, which) -> {
                    if (which == 0) {
                        change(data -> data.categoryOf.remove(path));
                    } else if (which <= categories.size()) {
                        change(data -> data.categoryOf.put(path, categories.get(which - 1)));
                    } else {
                        askName("", name -> change(data -> {
                            if (!data.categories.containsKey(name)) {
                                data.categories.put(name, 0);
                            }
                            data.categoryOf.put(path, name);
                        }));
                    }
                })
                .show();
    }

    private void editCategories() {
        final List<String> categories = new ArrayList<>(_data.categories.keySet());
        final CharSequence[] options = new CharSequence[categories.size() + 1];
        for (int i = 0; i < categories.size(); i++) {
            options[i] = categories.get(i);
        }
        options[categories.size()] = getString(R.string.remarkor_statistics_category_new);
        dialog().setTitle(R.string.remarkor_statistics_categories)
                .setItems(options, (d, which) -> {
                    if (which < categories.size()) {
                        editCategory(categories.get(which));
                    } else {
                        askName("", name -> change(data -> {
                            if (!data.categories.containsKey(name)) {
                                data.categories.put(name, 0);
                            }
                        }));
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void editCategory(final String category) {
        final CharSequence[] options = {
                getString(R.string.remarkor_statistics_rename),
                getString(R.string.remarkor_statistics_color),
                getString(R.string.remarkor_statistics_delete_category)};
        dialog().setTitle(category)
                .setItems(options, (d, which) -> {
                    if (which == 0) {
                        askName(category, name -> change(data -> data.renameCategory(category, name)));
                    } else if (which == 1) {
                        chooseColor(color -> change(data -> data.categories.put(category, color)), categoryColor(category));
                    } else {
                        change(data -> data.deleteCategory(category));
                    }
                })
                .show();
    }

    private void askName(final String current, final GsCallback.a1<String> callback) {
        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        input.setText(current);
        input.setSelection(current.length());
        dialog().setTitle(R.string.remarkor_statistics_category)
                .setView(input)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok, (d, w) -> {
                    final String name = input.getText().toString().trim();
                    if (!name.isEmpty()) {
                        callback.callback(name);
                    }
                })
                .show();
    }

    /** @param callback gets 0 for automatic */
    private void chooseColor(final GsCallback.a1<Integer> callback, final int current) {
        final CharSequence[] options = {
                getString(R.string.remarkor_statistics_color_auto),
                getString(R.string.remarkor_statistics_color_pick)};
        dialog().setTitle(R.string.remarkor_statistics_color)
                .setItems(options, (d, which) -> {
                    if (which == 0) {
                        callback.callback(0);
                        return;
                    }
                    final ColorPickerView picker = new ColorPickerView(this);
                    picker.showAlpha(false);
                    picker.setColor(current);
                    dialog().setView(picker)
                            .setNegativeButton(android.R.string.cancel, null)
                            .setPositiveButton(android.R.string.ok, (d2, w) -> callback.callback(picker.getColor() | 0xFF000000))
                            .show();
                })
                .show();
    }

    // ---------------------------------------------------------------------------------------------

    private void addRow(final int icon, final int iconColor, final String title, final String summary, final Runnable action) {
        final LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(10), 0, dp(10));
        row.setBackgroundResource(selectable());
        row.setOnClickListener(v -> action.run());

        final ImageView image = new ImageView(this);
        image.setImageResource(icon);
        image.setColorFilter(iconColor);
        row.addView(image, new LinearLayout.LayoutParams(dp(32), dp(32)));

        final LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setPadding(dp(16), 0, 0, 0);
        texts.addView(text(title, 16, false));
        final TextView below = text(summary, 13, false);
        below.setAlpha(0.7f);
        texts.addView(below);
        row.addView(texts);
        _page.addView(row);
    }

    private TextView text(final String value, final int size, final boolean bold) {
        final TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(_textColor);
        if (bold) {
            view.setTypeface(Typeface.DEFAULT_BOLD);
        }
        return view;
    }

    private int selectable() {
        final TypedValue value = new TypedValue();
        getTheme().resolveAttribute(android.R.attr.selectableItemBackground, value, true);
        return value.resourceId;
    }

    private int dp(final int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }
}
