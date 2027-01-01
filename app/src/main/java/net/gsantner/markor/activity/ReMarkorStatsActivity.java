// Added for ReMarkor
package net.gsantner.markor.activity;

import android.app.DatePickerDialog;
import android.content.Context;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;

import com.rarepebble.colorpicker.ColorPickerView;

import net.gsantner.markor.R;
import net.gsantner.markor.frontend.ReMarkorStatsDiagram;
import net.gsantner.markor.model.AppSettings;
import net.gsantner.markor.util.ReMarkorColors;
import net.gsantner.markor.util.ReMarkorAchievements;
import net.gsantner.markor.util.ReMarkorStats;
import net.gsantner.markor.util.ReMarkorStatsChart;
import net.gsantner.markor.util.ReMarkorStatsData;
import net.gsantner.opoc.util.GsContextUtils;
import net.gsantner.opoc.wrapper.GsCallback;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** A diagram of days, weeks or totals, and the files behind what it shows. */
public class ReMarkorStatsActivity extends MarkorBaseActivity {
    private static final int BARS = 7;
    private static final int BARS_WEEK = 1; // 0 is per day
    private static final int BARS_TOTALS = 2;
    private static final String STATE_PAGE = "page";
    private static final String STATE_SELECTED = "selected";

    private int _pageBack = 0;
    private int _selected = BARS - 1;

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
            _pageBack = savedInstanceState.getInt(STATE_PAGE);
            _selected = savedInstanceState.getInt(STATE_SELECTED, BARS - 1);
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
        outState.putInt(STATE_PAGE, _pageBack);
        outState.putInt(STATE_SELECTED, _selected);
    }

    @Override
    protected void onResume() {
        super.onResume();
        render();
        announceAchievements();
    }

    private void announceAchievements() {
        final List<ReMarkorAchievements.Achievement> fresh = ReMarkorAchievements.takeNew(this);
        if (fresh.isEmpty()) {
            return;
        }
        final Map<String, String> unlocked = ReMarkorStats.get(this).snapshot().achievements;
        final LinearLayout list = achievementList();
        for (final ReMarkorAchievements.Achievement achievement : fresh) {
            addAchievement(list, achievement, unlocked.get(achievement.id));
        }
        dialog().setTitle(R.string.remarkor_achievement_new)
                .setView(scrolling(list))
                .setNeutralButton(R.string.remarkor_achievements, (d, w) -> showAchievements())
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    private LinearLayout achievementList() {
        final LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(dp(24), dp(8), dp(24), 0);
        return list;
    }

    private ScrollView scrolling(final View content) {
        final ScrollView scroll = new ScrollView(this);
        scroll.addView(content);
        return scroll;
    }

    // Colors of the dialog, not of the page
    private void addAchievement(final LinearLayout list, final ReMarkorAchievements.Achievement achievement, final String day) {
        final TextView title = new TextView(list.getContext());
        title.setText(achievement.emoji + "  " + getString(achievement.title));
        title.setTextSize(16);
        title.setPadding(0, dp(8), 0, 0);
        list.addView(title);
        final TextView how = new TextView(list.getContext());
        how.setText(getString(achievement.how) + " \u00B7 "
                + new SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(ReMarkorStatsChart.date(day)));
        how.setTextSize(13);
        how.setAlpha(0.7f);
        list.addView(how);
    }

    // ---------------------------------------------------------------------------------------------

    private boolean isByCategory() {
        return (_settings.getStatisticsDiagram() & 1) != 0;
    }

    private boolean isTyped() {
        return (_settings.getStatisticsDiagram() & 2) != 0;
    }

    private static String today() {
        return ReMarkorStatsChart.day(Calendar.getInstance());
    }

    // The first day with numbers
    private String firstDay() {
        String first = today();
        for (final String day : _data.days.keySet()) {
            if (day.compareTo(first) < 0) {
                first = day;
            }
        }
        return first;
    }

    private String rangeFrom() {
        return _settings.getStatisticsFrom().isEmpty() ? firstDay() : _settings.getStatisticsFrom();
    }

    private String rangeTo() {
        return _settings.getStatisticsTo().isEmpty() ? today() : _settings.getStatisticsTo();
    }

    // The days from "start" for a number of days, as far as they are within the range
    private static List<String> within(final String start, final int length, final String from, final String to) {
        final List<String> days = ReMarkorStatsChart.between(start, ReMarkorStatsChart.shift(start, length - 1));
        for (final java.util.Iterator<String> i = days.iterator(); i.hasNext(); ) {
            final String day = i.next();
            if (day.compareTo(from) < 0 || day.compareTo(to) > 0) {
                i.remove();
            }
        }
        return days;
    }

    private void render() {
        ReMarkorAchievements.check(this);
        _data = ReMarkorStats.get(this).snapshot();
        _page.removeAllViews();

        final int barsMode = _settings.getStatisticsBars();
        final long minimum = 1000L * _settings.getStatisticsMinimumSeconds();
        if (barsMode == BARS_TOTALS) {
            renderTotals(minimum);
        } else {
            renderBars(barsMode == BARS_WEEK, minimum);
        }
    }

    // Seven bars, of a day or a week each
    private void renderBars(final boolean weeks, final long minimum) {
        final boolean byCategory = isByCategory();
        final String from = rangeFrom();
        final String to = rangeTo();
        final int length = weeks ? 7 : 1;
        final String last = weeks ? ReMarkorStatsChart.monday(to) : to;
        final String first = ReMarkorStatsChart.shift(last, -length * (BARS * (_pageBack + 1) - 1));

        final List<String> starts = new ArrayList<>();
        final List<List<String>> barDays = new ArrayList<>();
        final List<String> shown = new ArrayList<>();
        final List<Map<String, Long>> values = new ArrayList<>();
        for (int i = 0; i < BARS; i++) {
            starts.add(ReMarkorStatsChart.shift(first, i * length));
            barDays.add(within(starts.get(i), length, from, to));
            shown.addAll(barDays.get(i));
            values.add(ReMarkorStatsChart.sum(_data, barDays.get(i), byCategory, isTyped(), minimum));
        }
        _shades = ReMarkorStatsChart.shadeOrder(_data, shown, minimum);
        if (!byCategory) {
            ReMarkorStatsChart.groupSmall(values, ReMarkorStatsChart.MAX_FILES);
        }

        final SimpleDateFormat shortDate = new SimpleDateFormat("d MMM", Locale.getDefault());
        final String end = ReMarkorStatsChart.shift(first, BARS * length - 1);
        addPageRow(shortDate.format(ReMarkorStatsChart.date(first)) + " \u2013 "
                        + shortDate.format(ReMarkorStatsChart.date(end.compareTo(to) > 0 ? to : end)),
                first.compareTo(from) > 0);

        final Set<String> used = new LinkedHashSet<>();
        for (final Map<String, Long> bar : values) {
            used.addAll(bar.keySet());
        }
        final List<String> keys = ReMarkorStatsChart.order(_data, byCategory, used);
        addLegend(keys, byCategory);
        showDiagram(starts, values, keys, weeks, shown, minimum);
        _page.addView(_diagram, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(260)));
        addOptionRows();

        final Date selected = ReMarkorStatsChart.date(starts.get(_selected));
        final String title = weeks
                ? shortDate.format(selected) + " \u2013 " + shortDate.format(ReMarkorStatsChart.date(ReMarkorStatsChart.shift(starts.get(_selected), 6)))
                : new SimpleDateFormat("EEEE, d MMM", Locale.getDefault()).format(selected);
        addFiles(title, barDays.get(_selected), minimum);
    }

    // One bar per file or category, lying down so that there is room for the names
    private void renderTotals(final long minimum) {
        final boolean byCategory = isByCategory();
        final boolean typed = isTyped();
        final List<String> days = ReMarkorStatsChart.between(rangeFrom(), rangeTo());
        _shades = ReMarkorStatsChart.shadeOrder(_data, days, minimum);
        final Map<String, Long> totals = ReMarkorStatsChart.sum(_data, days, byCategory, typed, minimum);
        final List<String> keys = new ArrayList<>(totals.keySet());
        Collections.sort(keys, (a, b) -> Long.compare(totals.get(b), totals.get(a)));

        final SimpleDateFormat date = new SimpleDateFormat("d MMM yyyy", Locale.getDefault());
        final String title = date.format(ReMarkorStatsChart.date(rangeFrom())) + " \u2013 "
                + date.format(ReMarkorStatsChart.date(rangeTo()));
        final TextView header = text(title, 16, true);
        header.setGravity(Gravity.CENTER);
        header.setPadding(0, dp(12), 0, dp(12));
        _page.addView(header);
        _page.addView(text(getString(typed ? R.string.remarkor_statistics_typed : R.string.remarkor_statistics_time), 12, false));

        final long highest = keys.isEmpty() ? 1 : totals.get(keys.get(0));
        for (final String key : keys) {
            final long value = totals.get(key);
            final LinearLayout names = new LinearLayout(this);
            names.setPadding(0, dp(8), 0, dp(2));
            names.addView(text(byCategory && !_data.colorOf.containsKey(key) ? name(key, true) : fileName(key), 14, false), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            names.addView(text(typed ? String.valueOf(value) : duration(value), 14, true));
            _page.addView(names);

            // The bar and the empty rest of its line share the width
            final LinearLayout line = new LinearLayout(this);
            final View bar = new View(this);
            bar.setBackgroundColor(color(key, byCategory));
            bar.setMinimumWidth(dp(2));
            line.addView(bar, new LinearLayout.LayoutParams(0, dp(12), value));
            line.addView(new View(this), new LinearLayout.LayoutParams(0, dp(12), highest - value));
            _page.addView(line);
        }
        addOptionRows();
        addFiles(title, days, minimum);
    }

    // The arrows which go to earlier and later bars
    private void addPageRow(final String title, final boolean hasEarlier) {
        final LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        final View earlier = arrow(true, R.string.remarkor_statistics_previous, () -> {
            _pageBack++;
            render();
        });
        earlier.setVisibility(hasEarlier ? View.VISIBLE : View.INVISIBLE);
        row.addView(earlier);
        final TextView range = text(title, 16, true);
        range.setGravity(Gravity.CENTER);
        row.addView(range, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        final View later = arrow(false, R.string.remarkor_statistics_next, () -> {
            _pageBack--;
            render();
        });
        later.setVisibility(_pageBack > 0 ? View.VISIBLE : View.INVISIBLE);
        row.addView(later);
        _page.addView(row);
    }

    // What the colors stand for
    private void addLegend(final List<String> keys, final boolean byCategory) {
        final LinearLayout legend = new LinearLayout(this);
        legend.setGravity(Gravity.CENTER_VERTICAL);
        for (final String key : keys) {
            final View square = new View(this);
            square.setBackgroundColor(color(key, byCategory));
            final LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(dp(12), dp(12));
            size.setMargins(0, 0, dp(6), 0);
            legend.addView(square, size);
            final TextView name = text(name(key, byCategory), 14, false);
            name.setPadding(0, 0, dp(16), 0);
            legend.addView(name);
        }
        final HorizontalScrollView scroll = new HorizontalScrollView(this);
        scroll.addView(legend);
        _page.addView(scroll);
    }

    private static final int[] DIAGRAM_NAMES = {R.string.remarkor_statistics_diagram_time_file,
            R.string.remarkor_statistics_diagram_time_category, R.string.remarkor_statistics_diagram_typed_file,
            R.string.remarkor_statistics_diagram_typed_category};
    private static final int[] BAR_NAMES = {R.string.remarkor_statistics_per_day, R.string.remarkor_statistics_per_week,
            R.string.remarkor_statistics_totals};
    private static final int[] RANGE_NAMES = {R.string.remarkor_statistics_all_history, R.string.remarkor_statistics_custom};
    private static final int[] AVERAGE_NAMES = {R.string.remarkor_statistics_average_off,
            R.string.remarkor_statistics_average_shown, R.string.remarkor_statistics_average_month,
            R.string.remarkor_statistics_average_all};

    private boolean isAllHistory() {
        return _settings.getStatisticsFrom().isEmpty() && _settings.getStatisticsTo().isEmpty();
    }

    private void addOptionRows() {
        final String summary = getString(DIAGRAM_NAMES[_settings.getStatisticsDiagram() & 3]) + " \u00B7 "
                + getString(BAR_NAMES[_settings.getStatisticsBars()]) + " \u00B7 "
                + getString(RANGE_NAMES[isAllHistory() ? 0 : 1]);
        addRow(R.drawable.ic_remarkor_statistics_black_24dp, _textColor, getString(R.string.remarkor_statistics_diagram),
                summary, this::chooseDiagram);
        addRow(R.drawable.ic_new_label_black_24dp, _textColor, getString(R.string.remarkor_statistics_categories),
                getString(R.string.remarkor_statistics_categories_summary), this::editCategories);
        addRow(R.drawable.ic_star_black_24dp, _textColor, getString(R.string.remarkor_achievements),
                getString(R.string.remarkor_achievements_summary), this::showAchievements);
    }

    // Only the unlocked ones are named, the others are for discovering
    private void showAchievements() {
        final List<ReMarkorAchievements.Achievement> all = ReMarkorAchievements.all();
        final Map<String, String> unlocked = ReMarkorStats.get(this).snapshot().achievements;
        final LinearLayout list = achievementList();
        int count = 0;
        for (final ReMarkorAchievements.Achievement achievement : all) {
            final String day = unlocked.get(achievement.id);
            if (day != null) {
                count++;
                addAchievement(list, achievement, day);
            }
        }
        final TextView message = new TextView(list.getContext());
        message.setText(count == 0 ? R.string.remarkor_achievements_none
                : count == all.size() ? R.string.remarkor_achievements_all : R.string.remarkor_achievements_more);
        message.setPadding(0, dp(16), 0, 0);
        list.addView(message);
        dialog().setTitle(R.string.remarkor_achievements)
                .setView(scrolling(list))
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    private void addHeader(final int name, final String title) {
        final TextView header = text(getString(name) + " \u00B7 " + title, 16, true);
        header.setPadding(0, dp(16), 0, dp(4));
        _page.addView(header);
    }

    // Time and characters, as written under a file or category
    private String summary(final long[] n) {
        final long change = n[ReMarkorStatsData.TYPED] + n[ReMarkorStatsData.PASTED]
                - n[ReMarkorStatsData.REMOVED] - n[ReMarkorStatsData.REMOVED_BULK];
        return getString(R.string.remarkor_statistics_times,
                duration(n[ReMarkorStatsData.EDIT_MS]), duration(n[ReMarkorStatsData.VIEW_MS])) + "\n"
                + getString(R.string.remarkor_statistics_characters, (change > 0 ? "+" : "") + change, n[ReMarkorStatsData.TYPED]);
    }

    private String fileName(final String path) {
        final String category = _data.categoryOf.get(path);
        final String name = new File(path).getName();
        return category == null ? name : name + " (" + category + ")";
    }

    private void addCategories(final String title, final Map<String, long[]> files) {
        final Map<String, long[]> categories = ReMarkorStatsChart.perCategory(_data, files);
        // Nothing to add up while none of these files has a category
        if (categories.isEmpty() || (categories.size() == 1 && categories.containsKey(ReMarkorStatsChart.NO_CATEGORY))) {
            return;
        }
        addHeader(R.string.remarkor_statistics_categories, title);
        for (final Map.Entry<String, long[]> category : categories.entrySet()) {
            final String key = category.getKey();
            addRow(R.drawable.ic_new_label_black_24dp, color(key, true), name(key, true), summary(category.getValue()),
                    key.isEmpty() ? this::editCategories : () -> editCategory(key));
        }
    }

    private void addFiles(final String title, final List<String> days, final long minimum) {
        final Map<String, long[]> files = ReMarkorStatsChart.numbers(_data, days, minimum);
        addCategories(title, files);
        addHeader(R.string.remarkor_statistics_files, title);
        if (files.isEmpty()) {
            _page.addView(text(getString(R.string.remarkor_statistics_empty), 14, false));
        }
        for (final Map.Entry<String, long[]> file : files.entrySet()) {
            final String path = file.getKey();
            final long[] n = file.getValue();
            addRow(R.drawable.ic_insert_drive_file_black_24dp, fileColor(path, isByCategory()),
                    fileName(path), summary(n), () -> askFile(path, n));
        }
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

    private void showDiagram(final List<String> starts, final List<Map<String, Long>> values, final List<String> keys,
                             final boolean weeks, final List<String> shown, final long minimum) {
        final boolean byCategory = isByCategory();
        final boolean typed = isTyped();
        final List<ReMarkorStatsDiagram.Bar> bars = new ArrayList<>();
        final SimpleDateFormat label = new SimpleDateFormat(weeks ? "d MMM" : "EEE d", Locale.getDefault());
        long highest = 0;
        for (int i = 0; i < values.size(); i++) {
            final ReMarkorStatsDiagram.Bar bar = new ReMarkorStatsDiagram.Bar();
            bar.label = label.format(ReMarkorStatsChart.date(starts.get(i)));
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

        final long average = average(shown, weeks, minimum);
        final long top = ReMarkorStatsChart.axisTop(Math.max(highest, average), !typed);
        final String[] axis = new String[5];
        for (int i = 0; i < axis.length; i++) {
            final long value = top * i / (axis.length - 1);
            axis[i] = typed ? String.valueOf(value) : axisTime(value / 60_000);
        }
        _diagram.show(bars, top, axis,
                getString(typed ? R.string.remarkor_statistics_typed : R.string.remarkor_statistics_time),
                getString(weeks ? R.string.remarkor_statistics_week : R.string.remarkor_statistics_day), _selected,
                average, getString(R.string.remarkor_statistics_average_value, typed ? String.valueOf(average) : duration(average)));
    }

    // Of the days chosen for the line, 0 for no line
    private long average(final List<String> shown, final boolean weeks, final long minimum) {
        final int mode = _settings.getStatisticsAverage();
        if (mode == 0) {
            return 0;
        }
        List<String> days = shown;
        if (mode == 2) {
            days = ReMarkorStatsChart.between(today().substring(0, 8) + "01", today());
        } else if (mode == 3) {
            days = ReMarkorStatsChart.between(firstDay(), today());
        }
        // A weekly average is of whole weeks
        if (weeks && mode == 2 && !days.isEmpty()) {
            days = ReMarkorStatsChart.between(ReMarkorStatsChart.monday(days.get(0)), today());
        }
        return ReMarkorStatsChart.average(_data, days, weeks, isTyped(), minimum);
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

    // Everything about the diagram: what it shows, the bars, the days and the average line
    private void chooseDiagram() {
        final AlertDialog.Builder builder = dialog();
        final Context context = builder.getContext();
        final LinearLayout view = new LinearLayout(context);
        view.setOrientation(LinearLayout.VERTICAL);
        view.setPadding(dp(20), dp(4), dp(20), 0);

        final Spinner diagram = spinner(view, R.string.remarkor_statistics_shows, DIAGRAM_NAMES, _settings.getStatisticsDiagram() & 3);
        final Spinner bars = spinner(view, R.string.remarkor_statistics_bars, BAR_NAMES, _settings.getStatisticsBars());
        final Spinner range = spinner(view, R.string.remarkor_statistics_scope, RANGE_NAMES, isAllHistory() ? 0 : 1);

        final String[] days = {rangeFrom(), rangeTo()};
        final Button from = dateButton(context, R.string.remarkor_statistics_from, days, 0);
        final Button to = dateButton(context, R.string.remarkor_statistics_to, days, 1);
        view.addView(from);
        view.addView(to);
        onSelected(range, position -> {
            from.setVisibility(position == 1 ? View.VISIBLE : View.GONE);
            to.setVisibility(position == 1 ? View.VISIBLE : View.GONE);
        });

        // Totals have no average line
        final LinearLayout averageGroup = new LinearLayout(context);
        averageGroup.setOrientation(LinearLayout.VERTICAL);
        final Spinner average = spinner(averageGroup, R.string.remarkor_statistics_average, AVERAGE_NAMES, _settings.getStatisticsAverage());
        view.addView(averageGroup);
        onSelected(bars, position -> averageGroup.setVisibility(position == BARS_TOTALS ? View.GONE : View.VISIBLE));

        final ScrollView scroll = new ScrollView(context);
        scroll.addView(view);
        builder.setTitle(R.string.remarkor_statistics_diagram)
                .setView(scroll)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok, (d, w) -> {
                    final boolean custom = range.getSelectedItemPosition() == 1;
                    final boolean turned = days[0].compareTo(days[1]) > 0;
                    final String newFrom = custom ? days[turned ? 1 : 0] : "";
                    final String newTo = custom ? days[turned ? 0 : 1] : "";
                    // Back to the newest bars if other days are looked at
                    if (bars.getSelectedItemPosition() != _settings.getStatisticsBars()
                            || !newFrom.equals(_settings.getStatisticsFrom()) || !newTo.equals(_settings.getStatisticsTo())) {
                        _pageBack = 0;
                        _selected = BARS - 1;
                    }
                    _settings.setStatisticsDiagram(diagram.getSelectedItemPosition());
                    _settings.setStatisticsBars(bars.getSelectedItemPosition());
                    _settings.setStatisticsFrom(newFrom);
                    _settings.setStatisticsTo(newTo);
                    _settings.setStatisticsAverage(average.getSelectedItemPosition());
                    render();
                })
                .show();
    }

    // A title with its choices under it
    private Spinner spinner(final LinearLayout parent, final int title, final int[] names, final int current) {
        final Context context = parent.getContext();
        final TextView label = new TextView(context);
        label.setText(title);
        label.setTextSize(13);
        label.setAlpha(0.7f);
        label.setPadding(0, dp(12), 0, 0);
        parent.addView(label);

        final List<String> options = new ArrayList<>();
        for (final int name : names) {
            options.add(getString(name));
        }
        final ArrayAdapter<String> adapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_item, options);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        final Spinner spinner = new Spinner(context);
        spinner.setAdapter(adapter);
        spinner.setSelection(current);
        spinner.setMinimumHeight(dp(44));
        parent.addView(spinner, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return spinner;
    }

    private static void onSelected(final Spinner spinner, final GsCallback.a1<Integer> callback) {
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                callback.callback(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private Button dateButton(final Context context, final int name, final String[] days, final int which) {
        final Button button = new Button(context);
        final SimpleDateFormat format = new SimpleDateFormat("d MMM yyyy", Locale.getDefault());
        button.setText(getString(name, format.format(ReMarkorStatsChart.date(days[which]))));
        button.setOnClickListener(v -> {
            final Calendar now = Calendar.getInstance();
            now.setTime(ReMarkorStatsChart.date(days[which]));
            new DatePickerDialog(context, (picker, year, month, day) -> {
                days[which] = ReMarkorStatsChart.day(new GregorianCalendar(year, month, day));
                button.setText(getString(name, format.format(ReMarkorStatsChart.date(days[which]))));
            }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH)).show();
        });
        return button;
    }

    // The name and all numbers on top, what can be changed below
    private void askFile(final String path, final long[] n) {
        final AlertDialog.Builder builder = dialog();
        final LinearLayout title = new LinearLayout(builder.getContext());
        title.setOrientation(LinearLayout.VERTICAL);
        title.setPadding(dp(24), dp(20), dp(24), dp(8));
        final TextView name = new TextView(builder.getContext());
        name.setText(new File(path).getName());
        name.setTextSize(20);
        name.setTypeface(Typeface.DEFAULT_BOLD);
        title.addView(name);
        final TextView details = new TextView(builder.getContext());
        details.setPadding(0, dp(12), 0, 0);
        details.setText(getString(R.string.remarkor_statistics_counts, n[ReMarkorStatsData.TYPED],
                n[ReMarkorStatsData.PASTED], n[ReMarkorStatsData.REMOVED], n[ReMarkorStatsData.REMOVED_BULK])
                .replace(" \u00B7 ", "\n") + "\n\n" + path);
        title.addView(details);

        final String category = _data.categoryOf.get(path);
        final CharSequence[] options = {
                getString(R.string.remarkor_statistics_category) + ": "
                        + (category == null ? getString(R.string.remarkor_statistics_category_none) : category),
                getString(R.string.remarkor_statistics_color)};
        builder.setCustomTitle(title)
                .setItems(options, (d, which) -> {
                    if (which == 0) {
                        chooseCategory(path);
                    } else {
                        chooseColor(color -> change(data -> {
                            if (color == 0) {
                                data.colorOf.remove(path);
                            } else {
                                data.colorOf.put(path, color);
                            }
                        }), color(path, false));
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
