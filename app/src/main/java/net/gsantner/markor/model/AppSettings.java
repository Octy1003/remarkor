/*#######################################################
 *
 *   Maintained 2017-2025 by Gregor Santner <gsantner AT mailbox DOT org>
 *   License of this file: Apache 2.0
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
#########################################################*/
package net.gsantner.markor.model;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.AssetManager;
import android.graphics.Color;
import android.os.Build;
import android.os.Environment;
import android.util.Pair;

import androidx.annotation.ColorInt;
import androidx.annotation.ColorRes;
import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.annotation.StringRes;

import net.gsantner.markor.util.ReMarkorTrashNames;
import net.gsantner.markor.ApplicationObject;
import net.gsantner.markor.BuildConfig;
import android.text.TextUtils;
import net.gsantner.markor.R;
import net.gsantner.markor.util.ReMarkorMarkers; // ReMarkor
import net.gsantner.markor.activity.MarkorBaseActivity;
import net.gsantner.markor.format.FormatRegistry;
import net.gsantner.markor.util.MarkorContextUtils;
import net.gsantner.markor.util.ReMarkorColors;
import net.gsantner.markor.util.ReMarkorPaths;
import net.gsantner.markor.util.ShortcutUtils;
import net.gsantner.opoc.format.GsTextUtils;
import net.gsantner.opoc.frontend.filebrowser.GsFileBrowserListAdapter;
import net.gsantner.opoc.model.GsSharedPreferencesPropertyBackend;
import net.gsantner.opoc.util.GsCollectionUtils;
import net.gsantner.opoc.util.GsContextUtils;
import net.gsantner.opoc.util.GsFileUtils;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import other.de.stanetz.jpencconverter.PasswordStore;

@SuppressWarnings({"SameParameterValue", "WeakerAccess", "FieldCanBeLocal"})
public class AppSettings extends GsSharedPreferencesPropertyBackend {
    private final SharedPreferences _prefCache;
    private final SharedPreferences _prefHistory;
    public static Boolean _isDeviceGoodHardware = null;
    private final MarkorContextUtils _cu;

    public static AppSettings get(final Context context) {
        if (context instanceof MarkorBaseActivity) {
            return ((MarkorBaseActivity) context).getAppSettings();
        } else if (context != null) {
            return new AppSettings(context);
        } else {
            return ApplicationObject.settings();
        }
    }

    public AppSettings(final Context context) {
        super(context, SHARED_PREF_APP);
        _prefCache = context.getSharedPreferences("cache", Context.MODE_PRIVATE);
        _prefHistory = context.getSharedPreferences("history", Context.MODE_PRIVATE);
        _cu = new MarkorContextUtils(context);
        _isDeviceGoodHardware = _cu.isDeviceGoodHardware(context);

        if (getInt(R.string.pref_key__basic_color_scheme__bg_light, -999) == -999) {
            setEditorBasicColor(true, R.color.white, R.color.dark__background); // ReMarkor
            setEditorBasicColor(false, R.color.dark_grey, R.color.light__background);
        }
    }

    public boolean isLoadLastDirectoryAtStartup() {
        return getBool(R.string.pref_key__load_last_directory_at_startup, false);
    }

    public boolean isPreferViewMode() {
        return getBool(R.string.pref_key__is_preview_first, false);
    }

    public void setNotebookDirectory(final File file) {
        setString(R.string.pref_key__notebook_directory, GsFileUtils.getPath(file));
    }

    public File getNotebookDirectory() {
        return new File(getString(R.string.pref_key__notebook_directory, getDefaultNotebookFile().getAbsolutePath()));
    }

    public File getDefaultNotebookFile() {
        return GsFileUtils.join(
                Environment.getExternalStorageDirectory(),
                "Documents",
                rstr(R.string.app_name).toLowerCase(Locale.ROOT));
    }

    public File getQuickNoteFile() {
        return new File(getString(R.string.pref_key__quicknote_filepath, getDefaultQuickNoteFile().getAbsolutePath()));
    }

    public void setQuickNoteFile(final File file) {
        setString(R.string.pref_key__quicknote_filepath, GsFileUtils.getPath(file));
    }

    public File getDefaultQuickNoteFile() {
        return new File(getDefaultNotebookFile(), rstr(R.string.quicknote_default_filename));
    }

    public File getTodoFile() {
        return new File(getString(R.string.pref_key__todo_filepath, getDefaultTodoFile().getAbsolutePath()));
    }

    public void setTodoFile(final File file) {
        setString(R.string.pref_key__todo_filepath, GsFileUtils.getPath(file));
    }

    public File getDefaultTodoFile() {
        return new File(getDefaultNotebookFile(), rstr(R.string.todo_default_filename));
    }

    public File getSnippetsDirectory() {
        final File _default = new File(getNotebookDirectory(), ".app/snippets");
        final File snf = new File(getString(R.string.pref_key__snippet_directory_path, _default.getAbsolutePath()));
        return snf.isDirectory() && snf.canRead() ? snf : _default;
    }

    public void setSnippetDirectory(final File folder) {
        setString(R.string.pref_key__snippet_directory_path, GsFileUtils.getPath(folder));
    }

    public String getFontFamily() {
        return getString(R.string.pref_key__font_family, rstr(R.string.default_font_family));
    }

    public int getFontSize() {
        return getInt(R.string.pref_key__editor_font_size, 15);
    }

    private int getDefaultViewFontSize() {
        int size = getInt(R.string.pref_key__view_font_size, -1);
        return size < 2 ? getFontSize() : size;
    }

    // ReMarkor: back to following the size in the settings
    public void resetDocumentFontSize(final String path, final boolean viewMode) {
        getDefaultPreferencesEditor().remove((viewMode ? PREF_PREFIX_VIEW_FONT_SIZE : PREF_PREFIX_FONT_SIZE) + path).apply();
    }

    public void setDocumentViewFontSize(final String path, int size) {
        if (fexists(path)) {
            setInt(PREF_PREFIX_VIEW_FONT_SIZE + path, size);
        }
    }

    public int getDocumentViewFontSize(final String path) {
        final int _default = getDefaultViewFontSize();
        if (!fexists(path)) {
            return _default;
        } else {
            return getInt(PREF_PREFIX_VIEW_FONT_SIZE + path, _default);
        }
    }

    public boolean isHighlightingEnabled() {
        return getBool(R.string.pref_key__is_highlighting_activated, true);
    }

    public boolean isLineNumbersEnabled() {
        return getBool(R.string.pref_key__enable_line_numbers, false);
    }

    public void setLineNumbersEnabled(boolean enabled) {
        setBool(R.string.pref_key__enable_line_numbers, enabled);
    }

    public boolean isDynamicHighlightingEnabled() {
        return getBool(R.string.pref_key__is_dynamic_highlighting_activated, true);
    }

    public int getMarkdownHighlightingDelay() {
        return getInt(R.string.pref_key__markdown__hl_delay_v2, 650);
    }

    public int getAsciidocHighlightingDelay() {
        return getInt(R.string.pref_key__asciidoc__hl_delay, 650);
    }

    public int getOrgmodeHighlightingDelay() {
        return getInt(R.string.pref_key__orgmode__hl_delay, 650);
    }

    public boolean isMarkdownHighlightLineEnding() {
        return getBool(R.string.pref_key__markdown__highlight_lineending_two_or_more_space, false);
    }

    public boolean isAsciidocHighlightLineEnding() {
        return getBool(R.string.pref_key__asciidoc__highlight_lineending_hard_line_break, false);
    }

    public boolean isHighlightCodeMonospaceFont() {
        return getBool(R.string.pref_key__highlight_code_monospace_font, false);
    }

    public boolean isHighlightCodeBlock() {
        return !getBool(R.string.pref_key__highlight_code_block_disabled, false);
    }

    public int getHighlightingDelayTodoTxt() {
        return getInt(R.string.pref_key__todotxt__hl_delay, 870);
    }

    public boolean isRenderRtl() {
        return getBool(R.string.pref_key__is_render_rtl, false);
    }

    // ReMarkor: View mode keeps its place in the page when the phone is rotated (on by default)
    public boolean isViewKeepPositionOnRotate() {
        return getBool(R.string.pref_key__view_keep_position_rotate, true);
    }

    // ReMarkor: links in View mode use the syntax highlight color (on by default)
    public String getMarkerFormat() { // ReMarkor
        final String format = getString(R.string.pref_key__remarkor_marker_format_chosen, ReMarkorMarkers.DEFAULT_FORMAT);
        // A format that is no longer offered falls back to the default
        final boolean offered = Arrays.asList(ReMarkorMarkers.BUILT_IN_FORMATS).contains(format) || getOwnMarkerFormats().contains(format);
        return offered ? format : ReMarkorMarkers.DEFAULT_FORMAT;
    }

    public boolean isBackgroundsEnabled() { // ReMarkor
        return getBool(R.string.pref_key__remarkor_backgrounds, false);
    }

    public boolean isBackgroundBehindBars() { // ReMarkor
        return getBool(R.string.pref_key__remarkor_background_bars, false);
    }

    public boolean isBackgroundInViewMode() { // ReMarkor
        return getBool(R.string.pref_key__remarkor_background_view, false);
    }

    public String getBackgroundSets() { // ReMarkor: see ReMarkorBackgrounds
        return getString(R.string.pref_key__remarkor_background_sets, "[]");
    }

    public void setBackgroundSets(final String json) { // ReMarkor
        setString(R.string.pref_key__remarkor_background_sets, json);
    }

    public String getDefaultBackground() { // ReMarkor
        return getString(R.string.pref_key__remarkor_background_default, "none");
    }

    public void setDefaultBackground(final String id) { // ReMarkor
        setString(R.string.pref_key__remarkor_background_default, id);
    }

    public String getDocumentBackground(final String path) { // ReMarkor
        return getString(PREF_PREFIX_BACKGROUND + path, "");
    }

    public void setDocumentBackground(final String path, final String id) { // ReMarkor
        setString(PREF_PREFIX_BACKGROUND + path, id);
    }

    // ReMarkor: move everything which is saved under the path of a file (or of files in a folder)
    public void moveRememberedSettings(final String from, final String to) {
        final String[] prefixes = {PREF_PREFIX_EDIT_POS_CHAR, PREF_PREFIX_EDIT_SCROLL_Y, PREF_PREFIX_EDIT_HEIGHT,
                PREF_PREFIX_WRAP_STATE, PREF_PREFIX_BACKGROUND, PREF_PREFIX_HIGHLIGHT_STATE, PREF_PREFIX_PREVIEW_STATE,
                PREF_PREFIX_INDENT_SIZE, PREF_PREFIX_FONT_SIZE, PREF_PREFIX_FILE_FORMAT, PREF_PREFIX_AUTO_FORMAT,
                PREF_PREFIX_VIEW_SCROLL_Y, PREF_PREFIX_VIEW_HEIGHT, PREF_PREFIX_TODO_DONE_NAME, PREF_PREFIX_LINE_NUM_STATE,
                PREF_PREFIX_VIEW_FONT_SIZE, PREF_PREFIX_FOLDER_SORT_ORDER};
        final SharedPreferences.Editor editor = getDefaultPreferencesEditor();
        for (final Map.Entry<String, ?> entry : getDefaultPreferences().getAll().entrySet()) {
            for (final String prefix : prefixes) {
                final String key = entry.getKey();
                if (!key.startsWith(prefix)) {
                    continue;
                }
                final String target = ReMarkorPaths.moved(key.substring(prefix.length()), from, to);
                if (target == null) {
                    continue;
                }
                final Object value = entry.getValue();
                if (value instanceof String) {
                    editor.putString(prefix + target, (String) value);
                } else if (value instanceof Integer) {
                    editor.putInt(prefix + target, (Integer) value);
                } else if (value instanceof Boolean) {
                    editor.putBoolean(prefix + target, (Boolean) value);
                } else {
                    continue;
                }
                editor.remove(key);
            }
        }
        // "Show in recents" has the path in front
        final String recents = "_list_in_recents";
        for (final Map.Entry<String, ?> entry : getDefaultPreferences().getAll().entrySet()) {
            final String key = entry.getKey();
            if (key.endsWith(recents) && entry.getValue() instanceof Boolean) {
                final String target = ReMarkorPaths.moved(key.substring(0, key.length() - recents.length()), from, to);
                if (target != null) {
                    editor.putBoolean(target + recents, (Boolean) entry.getValue());
                    editor.remove(key);
                }
            }
        }
        editor.apply();

        // The list as saved: the usual getter leaves out files which are not there
        final ArrayList<String> favourites = getStringList(R.string.pref_key__favourite_files);
        boolean changed = false;
        for (int i = 0; i < favourites.size(); i++) {
            final String target = ReMarkorPaths.moved(favourites.get(i), from, to);
            if (target != null) {
                favourites.set(i, target);
                changed = true;
            }
        }
        if (changed) {
            setStringList(R.string.pref_key__favourite_files, favourites);
        }
    }

    // ReMarkor: files the user chose something for. Where the cursor was is not reason enough to list a file
    public Set<String> getPathsWithOwnSettings() {
        final Set<String> paths = new LinkedHashSet<>(getStringList(R.string.pref_key__favourite_files));
        for (final String key : getDefaultPreferences().getAll().keySet()) {
            for (final String prefix : new String[]{PREF_PREFIX_BACKGROUND, PREF_PREFIX_FONT_SIZE, PREF_PREFIX_VIEW_FONT_SIZE}) {
                if (key.startsWith(prefix) && !getString(key, "-").isEmpty()) {
                    paths.add(key.substring(prefix.length()));
                }
            }
        }
        return paths;
    }

    public List<String> getIgnoredMissingPaths() { // ReMarkor: one per line
        final List<String> paths = new ArrayList<>();
        for (final String path : getString(R.string.pref_key__remarkor_missing_ignored, "").split("\n")) {
            if (!path.isEmpty()) {
                paths.add(path);
            }
        }
        return paths;
    }

    public void setIgnoredMissingPaths(final Collection<String> paths) { // ReMarkor
        setString(R.string.pref_key__remarkor_missing_ignored, TextUtils.join("\n", paths));
    }

    public boolean isStatisticsEnabled() { // ReMarkor
        return getBool(R.string.pref_key__remarkor_statistics_enabled, true);
    }

    public int getStatisticsIdleSeconds(final boolean viewing) { // ReMarkor: saved as text by the list in settings
        final int standard = viewing ? 300 : 60;
        try {
            return Integer.parseInt(getString(viewing ? R.string.pref_key__remarkor_statistics_idle_view
                    : R.string.pref_key__remarkor_statistics_idle_edit, String.valueOf(standard)));
        } catch (NumberFormatException e) {
            return standard;
        }
    }

    public int getStatisticsMinimumSeconds() { // ReMarkor: files open for less on a day are not shown
        try {
            return Integer.parseInt(getString(R.string.pref_key__remarkor_statistics_minimum, "60"));
        } catch (NumberFormatException e) {
            return 60;
        }
    }

    public int getStatisticsDiagram() { // ReMarkor: bit 0: by category, bit 1: typed characters
        return getInt(R.string.pref_key__remarkor_statistics_diagram, 0);
    }

    public void setStatisticsDiagram(final int diagram) { // ReMarkor
        setInt(R.string.pref_key__remarkor_statistics_diagram, diagram);
    }

    public int getStatisticsBars() { // ReMarkor
        return getInt(R.string.pref_key__remarkor_statistics_bars, 0);
    }

    public void setStatisticsBars(final int value) { // ReMarkor
        setInt(R.string.pref_key__remarkor_statistics_bars, value);
    }

    public int getStatisticsAverage() { // ReMarkor
        return getInt(R.string.pref_key__remarkor_statistics_average, 0);
    }

    public void setStatisticsAverage(final int value) { // ReMarkor
        setInt(R.string.pref_key__remarkor_statistics_average, value);
    }

    public String getStatisticsFrom() { // ReMarkor
        return getString(R.string.pref_key__remarkor_statistics_from, "");
    }

    public void setStatisticsFrom(final String value) { // ReMarkor
        setString(R.string.pref_key__remarkor_statistics_from, value);
    }

    public String getStatisticsTo() { // ReMarkor
        return getString(R.string.pref_key__remarkor_statistics_to, "");
    }

    public void setStatisticsTo(final String value) { // ReMarkor
        setString(R.string.pref_key__remarkor_statistics_to, value);
    }

    public boolean isTrashEnabled() { // ReMarkor
        return getBool(R.string.pref_key__remarkor_trash, true);
    }

    public List<String> getTrashedPaths() { // ReMarkor: one per line
        final List<String> paths = new ArrayList<>();
        for (final String path : getString(R.string.pref_key__remarkor_trashed_paths, "").split("\n")) {
            if (!path.isEmpty()) {
                paths.add(path);
            }
        }
        return paths;
    }

    public void setTrashedPaths(final Collection<String> paths) { // ReMarkor
        setString(R.string.pref_key__remarkor_trashed_paths, TextUtils.join("\n", paths));
    }

    public void setMarkerFormat(final String format) { // ReMarkor
        setString(R.string.pref_key__remarkor_marker_format_chosen, format);
    }

    public List<String> getOwnMarkerFormats() { // ReMarkor: one per line
        final List<String> formats = new ArrayList<>();
        for (final String format : getString(R.string.pref_key__remarkor_marker_formats_own, "").split("\n")) {
            if (ReMarkorMarkers.isValidFormat(format)) {
                formats.add(format);
            }
        }
        return formats;
    }

    public void setOwnMarkerFormats(final List<String> formats) { // ReMarkor
        setString(R.string.pref_key__remarkor_marker_formats_own, TextUtils.join("\n", formats));
    }

    public boolean[] getMarkerHeaderLevels() { // ReMarkor: which headers Marker actions lists (H1, H2, H3)
        return new boolean[]{
                getBool(R.string.pref_key__remarkor_marker_h1, true),
                getBool(R.string.pref_key__remarkor_marker_h2, true),
                getBool(R.string.pref_key__remarkor_marker_h3, true)
        };
    }

    public boolean isLinksSyntaxColor() {
        return getBool(R.string.pref_key__links_syntax_color, true);
    }

    // ReMarkor
    public boolean isSyntaxInViewEnabled() {
        return getBool(R.string.pref_key__syntax_in_view, true);
    }

    // ReMarkor
    public boolean isMarkdownHeadingUnderlineEnabled() {
        return getBool(R.string.pref_key__markdown_heading_underline, false);
    }

    public boolean isMarkdownMathEnabled() {
        return getBool(R.string.pref_key__markdown_render_math, true); // ReMarkor
    }

    public List<String> getMarkdownShownYamlFrontMatterKeys() {
        String pref = getString(R.string.pref_key__markdown_always_shown_yaml_front_matter_keys, "title,tags,date");
        List<String> keys = new ArrayList<>(Arrays.asList(pref.replace(" ", "").split(",\\s*")));
        keys.removeAll(Arrays.asList("", null));
        return keys;
    }

    public boolean isMarkdownNewlineNewparagraphEnabled() {
        return getBool(R.string.pref_key__markdown_newline_newparagraph, false);
    }

    public boolean isMarkdownTableOfContentsEnabled() {
        return getMarkdownTableOfContentLevels().length > 0;
    }

    public int[] getMarkdownTableOfContentLevels() {
        final List<String> v = getStringSet(R.string.pref_key__markdown_table_of_contents_enabled_levels, Collections.emptyList());
        int[] ret = new int[v.size()];
        for (int i = 0; i < v.size(); i++) {
            ret[i] = Integer.parseInt(v.get(i));
        }
        return ret;
    }

    public boolean isHideSystemStatusbar() {
        return getBool(R.string.pref_key__theming_hide_system_statusbar, false);
    }

    public boolean isSpecialFileLaunchersEnabled() {
        if (BuildConfig.IS_TEST_BUILD) {
            return false;
        }
        return getBool(R.string.pref_key__is_launcher_for_special_files_enabled, false);
    }

    public boolean isKeepScreenOn() {
        return getBool(R.string.pref_key__is_keep_screen_on, !BuildConfig.IS_TEST_BUILD);
    }

    public boolean isDisallowScreenshots() {
        return getBool(R.string.pref_key__is_disallow_screenshots, false);
    }

    public String getLanguage() {
        return getString(R.string.pref_key__language, "");
    }

    public void setRecreateMainRequired(boolean value) {
        setBool(R.string.pref_key__is_main_recreate_required, value);
    }

    public boolean isRecreateMainRequired() {
        boolean ret = getBool(R.string.pref_key__is_main_recreate_required, false);
        setBool(R.string.pref_key__is_main_recreate_required, false);
        return ret;
    }

    private final String PREF_PREFIX_FOLDER_SORT_ORDER = "PREF_PREFIX_FOLDER_SORT_ORDER";

    /**
     * Set sort order for a folder or globally.
     * Passing null as folder will set the global sort order.
     * Passing null as sortOrder will remove the sort order for the folder (revert to global).
     *
     * @param folder    Folder to set the sort order for
     * @param sortOrder Sort order to set
     */
    public void setFolderSortOrder(final @Nullable File folder, final @Nullable GsFileUtils.SortOrder sortOrder) {
        if (folder == null && sortOrder == null) {
            return;
        }

        // Null folders have empty suffix
        final String key = PREF_PREFIX_FOLDER_SORT_ORDER + GsFileUtils.getPath(folder);

        if (sortOrder == null) {
            remove(key);
            return;
        }

        setString(key, sortOrder.toString());
    }

    /**
     * Get sort order for a folder or globally.
     * If no sort order is set for the folder, the global sort order is returned.
     * If folder is null, the global sort order is returned.
     *
     * @param folder
     * @return
     */
    public GsFileUtils.SortOrder getFolderSortOrder(final @Nullable File folder) {
        // Null folders have empty suffix
        final String path = GsFileUtils.getPath(folder);
        final String key = PREF_PREFIX_FOLDER_SORT_ORDER + path;
        String json = getString(key, null);

        final boolean isFolderLocal = !GsTextUtils.isNullOrEmpty(path) && json != null;

        if (!isFolderLocal) {
            json = getString(PREF_PREFIX_FOLDER_SORT_ORDER, null);
        }

        final GsFileUtils.SortOrder order = GsFileUtils.SortOrder.fromString(json);
        order.isFolderLocal = isFolderLocal;
        return order;
    }

    public boolean isShowSettingsOptionInMainToolbar() {
        return false; // getBool(R.string.pref_key__show_settings_option_in_main_toolbar, true);
    }

    public boolean isHighlightingHexColorEnabled() {
        return getBool(R.string.pref_key__is_highlighting_for_hexcolor_activated, true); // ReMarkor
    }

    public boolean isTodoAppendProConOnEndEnabled() {
        return getBool(R.string.pref_key__todotxt__append_contexts_and_projects_on_end_of_task, true);
    }

    public boolean isTodoAddCompletionDateEnabled() {
        return getBool(R.string.pref_key__todotxt__add_completion_date_for_todos, true);
    }

    // ReMarkor: goes by the version name, which also changes with a new ReMarkor version.
    // The build time of test builds is left out, so the changelog does not show after every build.
    public boolean isAppCurrentVersionFirstStart(boolean doSet) {
        final String version = BuildConfig.IS_TEST_BUILD
                ? BuildConfig.VERSION_NAME.replaceFirst("-[0-9]{4}$", "") : BuildConfig.VERSION_NAME;
        final String value = getString("remarkor_changelog_shown_for", "");
        if (doSet) {
            setString("remarkor_changelog_shown_for", version);
        }
        return !version.equals(value);
    }

    public float getEditorLineSpacing() {
        return getInt(R.string.pref_key__editor_line_spacing, 100) / 100f;
    }

    public String getLastTodoUsedArchiveFilename() {
        return getString(R.string.pref_key__todotxt__last_used_archive_filename, "todo.archive.txt");
    }

    public boolean isEditorStartOnBotttom() {
        return getBool(R.string.pref_key__editor_start_editing_on_bottom, true);
    }

    public boolean isEditorStartEditingInCenter() {
        return getBool(R.string.pref_key__editor_start_editing_in_center, false);
    }

    public int getEditorActionButtonItemPadding() {
        return getInt(R.string.pref_key__editor_textaction_bar_item_padding, 8); // ReMarkor
    }

    public boolean isDisableSpellingRedUnderline() {
        return getBool(R.string.pref_key__editor_disable_spelling_red_underline, true);
    }

    public void addRecentFile(final File file) {
        // ReMarkor: a file in use is asked about again if it goes missing later
        final List<String> ignored = getIgnoredMissingPaths();
        if (ignored.remove(GsFileUtils.getPath(file))) {
            setIgnoredMissingPaths(ignored);
        }
        if (!listFileInRecents(file)) {
            return;
        }
        final String path = GsFileUtils.getPath(file);
        if (!file.equals(getTodoFile()) && !file.equals(getQuickNoteFile())) {
            ArrayList<String> recent = getRecentDocuments();
            recent.add(0, path);
            recent.remove(GsFileUtils.getPath(getTodoFile()));
            recent.remove(GsFileUtils.getPath(getQuickNoteFile()));
            recent.remove("");
            recent.remove(null);

            setInt(path, getInt(path, 0, _prefCache) + 1, _prefCache);
            setRecentDocuments(recent);
        }
        ShortcutUtils.setShortcuts(_context);
    }

    public void setFavouriteFiles(final Collection<File> files) {
        final Set<String> set = new LinkedHashSet<>();
        for (final File f : files) {
            if (GsFileUtils.exists(f)) {
                set.add(GsFileUtils.getPath(f));
            }
        }
        // ReMarkor: keep those which are missing, they may only have been moved (see Missing files)
        for (final String path : getStringList(R.string.pref_key__favourite_files)) {
            if (!new File(path).exists()) {
                set.add(path);
            }
        }

        setStringList(R.string.pref_key__favourite_files, GsCollectionUtils.map(set, p -> p));
    }

    public void setFavouriteFile(final File file, final boolean favourite) {
        final Set<File> favourites = getFavouriteFiles();
        if (favourite) {
            favourites.add(file);
        } else {
            favourites.remove(file);
        }
        setFavouriteFiles(favourites);
    }

    public void toggleFavouriteFile(final File file) {
        setFavouriteFile(file, !getFavouriteFiles().contains(file));
    }

    private static final String PREF_PREFIX_EDIT_POS_CHAR = "PREF_PREFIX_EDIT_POS_CHAR";
    private static final String PREF_PREFIX_EDIT_SCROLL_Y = "PREF_PREFIX_EDIT_SCROLL_Y";
    private static final String PREF_PREFIX_EDIT_HEIGHT = "PREF_PREFIX_EDIT_HEIGHT";
    private static final String PREF_PREFIX_WRAP_STATE = "PREF_PREFIX_WRAP_STATE";
    private static final String PREF_PREFIX_BACKGROUND = "PREF_PREFIX_REMARKOR_BACKGROUND"; // ReMarkor
    private static final String PREF_PREFIX_HIGHLIGHT_STATE = "PREF_PREFIX_HIGHLIGHT_STATE";
    private static final String PREF_PREFIX_PREVIEW_STATE = "PREF_PREFIX_PREVIEW_STATE";
    private static final String PREF_PREFIX_INDENT_SIZE = "PREF_PREFIX_INDENT_SIZE";
    private static final String PREF_PREFIX_FONT_SIZE = "PREF_PREFIX_FONT_SIZE";
    private static final String PREF_PREFIX_FILE_FORMAT = "PREF_PREFIX_FILE_FORMAT";
    private static final String PREF_PREFIX_AUTO_FORMAT = "PREF_PREFIX_AUTO_FORMAT";
    private static final String PREF_PREFIX_VIEW_SCROLL_Y = "PREF_PREFIX_VIEW_SCROLL_Y";
    private static final String PREF_PREFIX_VIEW_HEIGHT = "PREF_PREFIX_VIEW_HEIGHT";
    private static final String PREF_PREFIX_TODO_DONE_NAME = "PREF_PREFIX_TODO_DONE_NAME";
    private static final String PREF_PREFIX_LINE_NUM_STATE = "PREF_PREFIX_LINE_NUM_STATE";
    private static final String PREF_PREFIX_VIEW_FONT_SIZE = "PREF_PREFIX_VIEW_FONT_SIZE";

    public void setLastTodoDoneName(final String path, final String name) {
        if (fexists(path)) {
            setString(PREF_PREFIX_TODO_DONE_NAME + path, name);
        }
    }

    public String getLastTodoDoneName(final String path) {
        final String def = getLastTodoUsedArchiveFilename();
        if (!fexists(path)) {
            return def;
        } else {
            return getString(PREF_PREFIX_TODO_DONE_NAME + path, def);
        }
    }

    public void setLastEditPosition(final String path, final int pos) {
        if (fexists(path)) {
            setInt(PREF_PREFIX_EDIT_POS_CHAR + path, pos);
        }
    }

    public void setLastEditScrollY(final String path, final int scrollY) {
        if (fexists(path)) {
            setInt(PREF_PREFIX_EDIT_SCROLL_Y + path, scrollY);
        }
    }

    public void setLastEditHeight(final String path, final int height) {
        if (fexists(path)) {
            setInt(PREF_PREFIX_EDIT_HEIGHT + path, height);
        }
    }

    public int getLastEditHeight(final String path, final int def) {
        if (!fexists(path)) {
            return def;
        } else {
            return getInt(PREF_PREFIX_EDIT_HEIGHT + path, def);
        }
    }

    public int getLastEditPosition(final String path, final int def) {
        if (!fexists(path)) {
            return def;
        } else {
            return getInt(PREF_PREFIX_EDIT_POS_CHAR + path, def);
        }
    }

    public int getLastEditScrollY(final String path, final int def) {
        if (!fexists(path)) {
            return def;
        } else {
            return getInt(PREF_PREFIX_EDIT_SCROLL_Y + path, def);
        }
    }

    public void setLastViewScrollY(final String path, final int scrollY) {
        if (fexists(path)) {
            setInt(PREF_PREFIX_VIEW_SCROLL_Y + path, scrollY);
        }
    }

    public int getLastViewScrollY(final String path, final int def) {
        if (!fexists(path)) {
            return def;
        } else {
            return getInt(PREF_PREFIX_VIEW_SCROLL_Y + path, def);
        }
    }

    public void setLastViewHeight(final String path, final int height) {
        if (fexists(path)) {
            setInt(PREF_PREFIX_VIEW_HEIGHT + path, height);
        }
    }

    public int getLastViewHeight(final String path, final int def) {
        if (!fexists(path)) {
            return def;
        } else {
            return getInt(PREF_PREFIX_VIEW_HEIGHT + path, def);
        }
    }

    public void setDocumentWrapState(final String path, final boolean state) {
        if (fexists(path)) {
            setBool(PREF_PREFIX_WRAP_STATE + path, state);
        }
    }

    public boolean getDocumentWrapState(final String path) {
        final boolean _default = isEditorLineBreakingEnabled();
        if (!fexists(path)) {
            return _default;
        } else {
            return getBool(PREF_PREFIX_WRAP_STATE + path, _default);
        }
    }

    public void setDocumentLineNumbersEnabled(final String path, final boolean enabled) {
        if (fexists(path)) {
            setBool(PREF_PREFIX_LINE_NUM_STATE + path, enabled);
        }
    }

    public boolean getDocumentLineNumbersEnabled(final String path) {
        final boolean _default = false;
        if (!fexists(path)) {
            return _default;
        } else {
            return getBool(PREF_PREFIX_LINE_NUM_STATE + path, _default);
        }
    }

    public void setDocumentFormat(final String path, @StringRes final int format) {
        if (fexists(path) && format != FormatRegistry.FORMAT_UNKNOWN) {
            setString(PREF_PREFIX_FILE_FORMAT + path, _context.getString(format));
        }
    }

    @StringRes
    public int getDocumentFormat(final String path, final int _default) {
        if (!fexists(path)) {
            return _default;
        } else {
            final String value = getString(PREF_PREFIX_FILE_FORMAT + path, null);
            if (value == null) {
                return _default;
            }
            final int sid = _cu.getResId(_context, GsContextUtils.ResType.STRING, value);
            return sid != FormatRegistry.FORMAT_UNKNOWN ? sid : _default;
        }
    }

    public void setDocumentAutoFormatEnabled(final String path, final boolean enabled) {
        if (fexists(path)) {
            setBool(PREF_PREFIX_AUTO_FORMAT + path, enabled);
        }
    }

    public boolean getDocumentAutoFormatEnabled(final String path) {
        final boolean _default = true;
        if (!fexists(path)) {
            return _default;
        } else {
            return getBool(PREF_PREFIX_AUTO_FORMAT + path, _default);
        }
    }

    public void setDocumentFontSize(final String path, final int size) {
        if (fexists(path)) {
            setInt(PREF_PREFIX_FONT_SIZE + path, size);
        }
    }

    public int getDocumentFontSize(final String path) {
        final int _default = getFontSize();
        if (!fexists(path)) {
            return _default;
        } else {
            return getInt(PREF_PREFIX_FONT_SIZE + path, _default);
        }
    }

    public void setDocumentIndentSize(final String path, final int size) {
        if (fexists(path)) {
            setInt(PREF_PREFIX_INDENT_SIZE + path, size);
        }
    }

    public int getDocumentIndentSize(final String path) {
        final int _default = 4;
        if (!fexists(path)) {
            return _default;
        } else {
            return getInt(PREF_PREFIX_INDENT_SIZE + path, _default);
        }
    }

    public void setDocumentPreviewState(final String path, final boolean isViewMode) {
        setBool(PREF_PREFIX_PREVIEW_STATE + path, isViewMode);
    }

    public boolean getDocumentPreviewState(final String path) {
        // Use global setting as default
        final boolean _default = isPreferViewMode();
        // Always open in preview state when prefer preview mode is enabled
        if (_default || !fexists(path)) {
            return _default;
        } else {
            return getBool(PREF_PREFIX_PREVIEW_STATE + path, _default);
        }
    }

    public void setDocumentHighlightState(final String path, final boolean state) {
        setBool(PREF_PREFIX_HIGHLIGHT_STATE + path, state);
    }

    public boolean getDocumentHighlightState(final String path, final CharSequence chars) {
        final boolean lengthOk = chars != null && chars.length() < (_isDeviceGoodHardware ? 100000 : 35000);
        return getBool(PREF_PREFIX_HIGHLIGHT_STATE + path, lengthOk && isHighlightingEnabled());
    }

    private List<String> getPopularDocumentsSorted() {
        List<String> popular = getRecentDocuments();
        Collections.sort(popular, (o1, o2) -> Integer.compare(getInt(o1, 0, _prefCache), getInt(o2, 0, _prefCache)));
        return popular;
    }

    public void setPopularDocuments(List<String> v) {
        limitListTo(v, 20, true);
        setStringList(R.string.pref_key__popular_documents, v, _prefApp);
    }

    public void setRecentDocuments(List<String> v) {
        limitListTo(v, 20, true);
        setStringList(R.string.pref_key__recent_documents, v, _prefApp);
        setPopularDocuments(getPopularDocumentsSorted());
    }

    public ArrayList<String> getRecentDocuments() {
        final ArrayList<String> list = getStringList(R.string.pref_key__recent_documents);
        for (int i = 0; i < list.size(); i++) {
            if (!new File(list.get(i)).isFile()) {
                list.remove(i);
                i--;
            }
        }
        return list;
    }

    public ArrayList<File> getAsFileList(List<String> list) {
        ArrayList<File> r = new ArrayList<>();
        for (String f : list) {
            r.add(new File(f));
        }
        return r;
    }

    public static Set<File> getFileSet(final List<String> paths) {
        final Set<File> set = new LinkedHashSet<>();
        for (final String fp : paths) {
            final File f = new File(fp);
            if (GsFileUtils.exists(f)) {
                set.add(f);
            }
        }
        return set;
    }

    public Set<File> getFavouriteFiles() {
        return getFileSet(getStringList(R.string.pref_key__favourite_files));
    }

    public Set<File> getRecentFiles() {
        return getFileSet(getStringList(R.string.pref_key__recent_documents));
    }

    public Set<File> getPopularFiles() {
        return getFileSet(getStringList(R.string.pref_key__popular_documents));
    }

    public String getInjectedHeader() {
        return getString(R.string.pref_key__inject_to_head, rstr(R.string.inject_to_head_default));
    }

    public String getInjectedBody() {
        return getString(R.string.pref_key__inject_to_body, "");
    }

    public boolean isEditorHistoryEnabled() {
        return true;//getBool(R.string.pref_key__editor_history_enabled3, true);
    }

    public @ColorInt int getEditorForegroundColor() {
        final boolean night = GsContextUtils.instance.isDarkModeEnabled(_context);
        return getInt(night ? R.string.pref_key__basic_color_scheme__fg_dark : R.string.pref_key__basic_color_scheme__fg_light, rcolor(R.color.primary_text));
    }

    public @ColorInt int getEditorBackgroundColor() {
        final boolean night = GsContextUtils.instance.isDarkModeEnabled(_context);
        int c = getInt(night ? R.string.pref_key__basic_color_scheme__bg_dark : R.string.pref_key__basic_color_scheme__bg_light, rcolor(R.color.background));
        if (isAmoledActive()) { // ReMarkor
            c = Color.BLACK;
        }
        return c;
    }

    // ReMarkor: pure black applies whenever the app is dark and either the AMOLED switch is on or the Black theme is chosen
    public boolean isAmoledActive() {
        return GsContextUtils.instance.isDarkModeEnabled(_context)
                && (getBool(R.string.pref_key__amoled_dark, true) || getAppThemeName().contains("black"));
    }

    // ReMarkor
    public boolean isHeaderShadowOff() {
        return getBool(R.string.pref_key__header_shadow_off, true);
    }

    // ReMarkor
    public boolean isTodoAutoDateNewTasks() {
        return !getBool(R.string.pref_key__todotxt__no_auto_date_new_tasks, true); // ReMarkor: no automatic date by default
    }

    // ReMarkor: the file widget shows the first lines of a file, up to these limits (whichever is reached first)
    public int getFileWidgetMaxLines() {
        return getIntFromString(R.string.pref_key__widget_max_lines, 500);
    }

    public int getFileWidgetMaxChars() {
        return getIntFromString(R.string.pref_key__widget_max_chars, 10000);
    }

    private int getIntFromString(final int keyResId, final int defaultValue) {
        try {
            return Math.max(1, Integer.parseInt(getString(keyResId, String.valueOf(defaultValue))));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    // ReMarkor: the preview never loads anything from the internet
    public boolean isFullyOffline() {
        return getBool(R.string.pref_key__fully_offline, false);
    }

    // ReMarkor: the editor toolbar can be hidden from the editor menu
    public String getToolbarShortcut() { // ReMarkor
        return getString(R.string.pref_key__remarkor_shortcut_toolbar_pref, "cycle");
    }

    public String getBackgroundShortcut() { // ReMarkor
        return getString(R.string.pref_key__remarkor_shortcut_background_pref, "cycle");
    }

    public boolean isMarkerCursorShown() { // ReMarkor
        return getBool(R.string.pref_key__remarkor_marker_cursor, true);
    }

    public boolean isToolbarHidden() {
        return getBool(R.string.pref_key__toolbar_hidden, false);
    }

    public void setToolbarHidden(final boolean hidden) {
        setBool(R.string.pref_key__toolbar_hidden, hidden);
    }

    // ReMarkor: pill (default) or circle behind the selected bottom bar icon
    public boolean isBottomBarPill() {
        return !getBool(R.string.pref_key__bottom_bar_circle, false);
    }

    // ReMarkor: new file dialog shows CANCEL, FOLDER, FILE together on the right
    public boolean isIntuitiveNewFileButtons() {
        return getBool(R.string.pref_key__intuitive_new_file_buttons, true);
    }

    public void applyAppTheme() {
        GsContextUtils.instance.applyDayNightTheme(getString(R.string.pref_key__app_theme, getAppThemeName()));
    }

    public String getAppThemeName() {
        return getString(R.string.pref_key__app_theme, _context.getString(R.string.app_theme_system));
    }

    public boolean isFlatTopBottomBarColorEnabled() {
        return getBool(R.string.pref_key__ui_flat_top_bottom_bars, true); // ReMarkor
    }

    public boolean isMainBottomBarTabTitlesShown() {
        return getBool(R.string.pref_key__main_bottom_bar_show_tab_titles, false); // ReMarkor
    }

    public boolean isZenModeOptionShown() {
        return !"off".equals(getZenMode()); // ReMarkor
    }

    // ReMarkor: "off", "zen" or "ultra". The first time it is taken from the two switches used before
    public String getZenMode() {
        String mode = getString(R.string.pref_key__zen_mode_type, "");
        if (mode == null || mode.isEmpty()) {
            mode = !getBool(R.string.pref_key__show_zen_mode, true) ? "off"
                    : getBool(R.string.pref_key__ultra_zen, false) ? "ultra" : "zen";
            setString(R.string.pref_key__zen_mode_type, mode);
        }
        return mode;
    }

    public boolean isFileBrowserDividerEnabled() {
        return getBool(R.string.pref_key__file_browser_show_dividers, false); // ReMarkor
    }

    public @ColorInt int getUiBackgroundColor() {
        if (isAmoledActive()) { // ReMarkor
            return Color.BLACK;
        }
        return rcolor(R.color.background);
    }

    public @ColorInt int getConfiguredBarBackgroundColor() {
        // ReMarkor: colored bars use the secondary color (the additional visibility color)
        return isFlatTopBottomBarColorEnabled() ? getUiBackgroundColor()
                : ReMarkorColors.barColor(_context, this, rcolor(R.color.primary));
    }

    // ReMarkor: text and icons on the top and bottom bars, readable on whatever color the bars have
    public @ColorInt int getBarForegroundColor() {
        return ReMarkorColors.readableOn(getConfiguredBarBackgroundColor(), rcolor(R.color.dark__primary_text), rcolor(R.color.light__primary_text));
    }

    public @ColorInt int getBarSecondaryForegroundColor() {
        return ReMarkorColors.readableOn(getConfiguredBarBackgroundColor(), rcolor(R.color.dark__secondary_text), 0x99000000);
    }

    public void setEditorBasicColor(boolean forDarkMode, @ColorRes int fgColor, @ColorRes int bgColor) {
        int resIdFg = forDarkMode ? R.string.pref_key__basic_color_scheme__fg_dark : R.string.pref_key__basic_color_scheme__fg_light;
        int resIdBg = forDarkMode ? R.string.pref_key__basic_color_scheme__bg_dark : R.string.pref_key__basic_color_scheme__bg_light;
        setInt(resIdFg, rcolor(fgColor));
        setInt(resIdBg, rcolor(bgColor));
    }

    public boolean isMultiWindowEnabled() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            return getBool(R.string.pref_key__is_multi_window_enabled, true); // ReMarkor
        } else {
            return false;
        }
    }

    public boolean isSearchQueryCaseSensitive() {
        return getBool(R.string.pref_key__is_search_query_case_sensitive, false);
    }

    public void setSearchQueryCaseSensitivity(final boolean isQuerySensitive) {
        setBool(R.string.pref_key__is_search_query_case_sensitive, isQuerySensitive);
    }

    public boolean isSearchQueryUseRegex() {
        return getBool(R.string.pref_key__is_search_query_use_regex, false);
    }

    public void setSearchQueryRegexUsing(final boolean isUseRegex) {
        setBool(R.string.pref_key__is_search_query_use_regex, isUseRegex);
    }

    public boolean isSearchInContent() {
        return getBool(R.string.pref_key__is_search_in_content, false);
    }

    public void setSearchInContent(final boolean isSearchInContent) {
        setBool(R.string.pref_key__is_search_in_content, isSearchInContent);
    }

    public boolean isOnlyFirstContentMatch() {
        return getBool(R.string.pref_key__is_only_first_content_match, false);
    }

    public void setOnlyFirstContentMatch(final boolean isOnlyFirstContentMatch) {
        setBool(R.string.pref_key__is_only_first_content_match, isOnlyFirstContentMatch);
    }

    public int getSearchMaxDepth() {
        int depth = getIntOfStringPref(R.string.pref_key__max_search_depth, Integer.MAX_VALUE);

        if (depth == 0) {
            return Integer.MAX_VALUE;
        }

        return depth;
    }

    public List<String> getFileSearchIgnorelist() {
        String pref = getString(R.string.pref_key__filesearch_ignorelist, "");
        return Arrays.asList(pref.replace("\r", "").replace("\n\n", "\n").split("\n"));
    }

    public @IdRes
    int getAppStartupTab() {
        int i = getIntOfStringPref(R.string.pref_key__app_start_tab_v2, R.id.nav_notebook);
        switch (i) {
            case 1:
                return R.id.nav_todo;
            case 2:
                return R.id.nav_quicknote;
        }
        return R.id.nav_notebook;
    }

    public boolean isSwipeToChangeMode() {
        return getBool(R.string.pref_key__swipe_to_change_mode, false);
    }

    public boolean setFileBrowserSortFolderFirst(boolean v) {
        setBool(R.string.pref_key__filesystem_folder_first, v);
        return v;
    }


    public boolean isFileBrowserSortFolderFirst() {
        return getBool(R.string.pref_key__filesystem_folder_first, true);
    }

    public String getAppStartupFolderMenuId() {
        return getString(R.string.pref_key__app_start_folder, "notebook");
    }

    public File getFolderToLoadByMenuId(String itemId) {
        List<Pair<File, String>> appDataPublicDirs = _cu.getAppDataPublicDirs(_context, false, true, false);
        switch (itemId) {
            case "storage": {
                return new File("/storage");
            }
            case "notebook": {
                return getNotebookDirectory();
            }
            case "popular_documents": {
                return GsFileBrowserListAdapter.VIRTUAL_STORAGE_POPULAR;
            }
            case "recently_viewed_documents": {
                return GsFileBrowserListAdapter.VIRTUAL_STORAGE_RECENTS;
            }
            case "favourites": {
                return GsFileBrowserListAdapter.VIRTUAL_STORAGE_FAVOURITE;
            }
            case "appdata_private": {
                return _cu.getAppDataPrivateDir(_context);
            }
            case "internal_storage": {
                return Environment.getExternalStorageDirectory();
            }
            case "appdata_sdcard_1": {
                if (appDataPublicDirs.size() > 0) {
                    return appDataPublicDirs.get(0).first;
                }
                return Environment.getExternalStorageDirectory();
            }
            case "appdata_sdcard_2": {
                if (appDataPublicDirs.size() > 1) {
                    return appDataPublicDirs.get(1).first;
                }
                return Environment.getExternalStorageDirectory();
            }
            case "appdata_public": {
                appDataPublicDirs = _cu.getAppDataPublicDirs(_context, true, false, false);
                if (appDataPublicDirs.size() > 0) {
                    return appDataPublicDirs.get(0).first;
                }
                return _cu.getAppDataPrivateDir(_context);
            }
        }
        return getNotebookDirectory();
    }

    public int getTabWidth() {
        return getInt(R.string.pref_key__tab_width_v2, 1);
    }

    public boolean listFileInRecents(File file) {
        return getBool(GsFileUtils.getPath(file) + "_list_in_recents", true);
    }

    public void setListFileInRecents(File file, boolean value) {
        setBool(GsFileUtils.getPath(file) + "_list_in_recents", value);

        if (!value) {
            ArrayList<String> recent = getRecentDocuments();
            if (recent.contains(GsFileUtils.getPath(file))) {
                recent.remove(GsFileUtils.getPath(file));
                setRecentDocuments(recent);
            }
        }
    }

    /*public ArrayList<String> getFilesRatedWith(int rating) {
        return getFilesTaggedWith("rating_" + Integer.toString(rating));
    }

    public ArrayList<String> getFilesTaggedWith(String tag) {
        return getStringList("files_tagged_with" + tag, _prefHistory);
    }*/

    public int getRating(File file) {
        return getInt(GsFileUtils.getPath(file) + "_rating", 0);
    }

    public void setRating(File file, int value) {
        setInt(GsFileUtils.getPath(file) + "_rating", value);
    }

    public boolean isEditorLineBreakingEnabled() {
        return getBool(R.string.pref_key__editor_enable_line_breaking, true);
    }

    private List<String> _extSettingCache = null;

    public synchronized boolean isExtOpenWithThisApp(String ext) {
        if (_extSettingCache == null) {
            String pref = getString(R.string.pref_key__exts_to_always_open_in_this_app, "");
            _extSettingCache = Arrays.asList(pref.toLowerCase()
                    .replace("none", "")   // none == no ext
                    .replace(" ", "")      // remove spaces
                    .replace(",.", ",")    // remove leading dot
                    .split(","));
        }

        ext = ext.trim();
        ext = ext.startsWith(".") ? ext.substring(1) : ext;
        return _extSettingCache.contains(ext) || _extSettingCache.contains("*");
    }

    public boolean isIndentWithTabKey() {
        return getBool(R.string.pref_key__editor_tab_to_indent, true); // ReMarkor
    }

    public boolean isStaticCursorEnabled() {
        return getBool(R.string.pref_key__editor_static_cursor, false);
    }

    public boolean isExperimentalFeaturesEnabled() {
        return getBool(R.string.pref_key__is_enable_experimental_features, BuildConfig.IS_TEST_BUILD);
    }

    public boolean isHighlightBiggerHeadings() {
        return getBool(R.string.pref_key__editor_markdown_bigger_headings_3, true); // ReMarkor
    }

    public String getViewModeLinkColor() {
        return GsTextUtils.colorToHexString(getInt(R.string.pref_key__view_mode_link_color, Color.parseColor("#388E3C")));
    }

    public String getUnorderedListCharacter() {
        return getString(R.string.pref_key__editor_unordered_list_character, "-");
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    public char[] getDefaultPassword() {
        return new PasswordStore(getContext()).loadKey(R.string.pref_key__default_encryption_password);
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    public boolean isDefaultPasswordSet() {
        final char[] key = getDefaultPassword();
        return (key != null && key.length > 0);
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    public void setDefaultPassword(String password) {
        new PasswordStore(getContext()).storeKey(password, R.string.pref_key__default_encryption_password);
    }

    public boolean getNewFileDialogLastUsedEncryption() {
        return getBool(R.string.pref_key__new_file_dialog_lastused_encryption, false);
    }

    public void setNewFileDialogLastUsedEncryption(boolean b) {
        setBool(R.string.pref_key__new_file_dialog_lastused_encryption, b);
    }

    public boolean getNewFileDialogLastUsedUtf8Bom() {
        return getBool(R.string.pref_key__new_file_dialog_lastused_encryption, false);
    }

    public void setNewFileDialogLastUsedUtf8Bom(boolean b) {
        setBool(R.string.pref_key__new_file_dialog_lastused_encryption, b);
    }

    public String getNewFileDialogLastUsedExtension() {
        return getString(R.string.pref_key__new_file_dialog_lastused_extension, ".md");
    }

    public void setNewFileDialogLastUsedExtension(String v) {
        setString(R.string.pref_key__new_file_dialog_lastused_extension, v);
    }

    public int getNewFileDialogLastUsedType() {
        try {
            final String typeStr = getString(R.string.pref_key__new_file_dialog_lastused_type, "");
            return _cu.getResId(_context, GsContextUtils.ResType.STRING, typeStr);
        } catch (ClassCastException e) {
            return FormatRegistry.FORMAT_MARKDOWN;
        }
    }

    public void setNewFileDialogLastUsedType(final int format) {
        setString(R.string.pref_key__new_file_dialog_lastused_type, _context.getString(format));
    }

    public void setFileBrowserLastBrowsedFolder(File f) {
        setString(R.string.pref_key__file_browser_last_browsed_folder, GsFileUtils.getPath(f));
    }

    public File getFileBrowserLastBrowsedFolder() {
        return new File(getString(R.string.pref_key__file_browser_last_browsed_folder, getNotebookDirectory().getAbsolutePath()));
    }

    public boolean getSetWebViewFulldrawing(boolean... setValue) {
        final String k = "getSetWebViewFulldrawing";
        if (setValue != null && setValue.length == 1) {
            setBool(k, setValue[0]);
            return setValue[0];
        }
        return getBool(k, false);
    }

    public String getTodotxtAdditionalContextsAndProjects() {
        return getString(R.string.pref_key__todotxt__additional_projects_contexts, "+music +video @home @shop");
    }

    // Not tied to an actual settings. Just moved here for clarity.
    public int getDueDateOffset() {
        return getInt(R.string.pref_key__todotxt__due_date_offset, 3);
    }

    public boolean isWikitextDynamicNotebookRootEnabled() {
        return getBool(R.string.pref_key__wikitext_dynamic_notebook_root, false);
    }

    public boolean isOpenLinksWithChromeCustomTabs() {
        return getBool(R.string.pref_key__open_links_with_chrome_custom_tabs, true);
    }

    public String getShareIntoPrefix() {
        return getString(R.string.pref_key__share_into_format, "\\n----\\n{{text}}");
    }

    public @NonNull
    File getAttachmentFolder(final File file) {
        final File parent = file.getParentFile();
        if (parent == null) {
            return getNotebookDirectory();
        }
        final String child = getString(R.string.pref_key__attachment_folder_name, "_res").trim();
        return GsTextUtils.isNullOrEmpty(child) ? parent : new File(parent, child);
    }

    public List<Pair<String, String>> getBuiltinTemplates() {
        final List<Pair<String, String>> templates = new ArrayList<>();
        final String templateAssetDir = "templates";
        try {
            // Assuming templates are stored in res/raw directory
            final AssetManager am = _context.getAssets();
            final String[] names = am.list("templates");
            for (final String name : names) {
                try (final InputStream is = am.open(templateAssetDir + File.separator + name)) {
                    final String contents = GsFileUtils.readInputStreamFast(is, null).first;
                    templates.add(Pair.create(name, contents));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return templates;
    }

    // Read all plain text files in the snippets folder
    public List<File> getSnippetFiles() {
        final File dir = getSnippetsDirectory();
        if (dir != null && dir.isDirectory()) {
            final File[] files = dir.listFiles(f -> f.isFile() && !ReMarkorTrashNames.isTrashed(f.getName()) // ReMarkor
                    && (GsFileUtils.isContentsPlainText(f) || GsFileUtils.isTextFile(f)));
            if (files != null) {
                Arrays.sort(files, (f1, f2) -> f1.getName().compareToIgnoreCase(f2.getName()));
                return Arrays.asList(files);
            }
        }
        return Collections.emptyList();
    }

    public void setTypeTemplate(final @StringRes int format, final String template) {
        final String js = getString(R.string.pref_key__filetype_template_map, "{}");
        final Map<String, String> map = GsTextUtils.jsonStringToMap(js);
        map.put(_context.getString(format), template);
        setString(R.string.pref_key__filetype_template_map, GsTextUtils.mapToJsonString(map));
    }

    public @Nullable String getTypeTemplate(final @StringRes int format) {
        final String js = getString(R.string.pref_key__filetype_template_map, "{}");
        final Map<String, String> map = GsTextUtils.jsonStringToMap(js);
        return map.get(format == 0 ? "" : _context.getString(format));
    }

    public void setTemplateTitleFormat(final String templateName, final String titleFormat) {
        final String js = getString(R.string.pref_key__template_title_format_map, "{}");
        final Map<String, String> map = GsTextUtils.jsonStringToMap(js);
        map.put(templateName, titleFormat);
        setString(R.string.pref_key__template_title_format_map, GsTextUtils.mapToJsonString(map));
    }

    public @Nullable String getTemplateTitleFormat(final String templateName) {
        final String js = getString(R.string.pref_key__template_title_format_map, "{}");
        final Map<String, String> map = GsTextUtils.jsonStringToMap(js);
        return map.get(templateName);
    }

    public Set<String> getTitleFormats() {
        final String js = getString(R.string.pref_key__title_format_list, "[]");
        final Set<String> formats = new LinkedHashSet<>(GsTextUtils.jsonStringToList(js));
        formats.addAll(Arrays.asList(
                "`yyyy-MM-dd`-{{title}}",
                "{{date}}_{{title}}",
                "{{date}}T{{time}}_{{title}}",
                "`yyyyMMddHHmmss`_{{title}}",
                "{{uuid}}"
        ));
        return formats;
    }

    public void saveTitleFormat(final String format, final int maxCount) {
        final Set<String> formats = getTitleFormats();
        final Set<String> updated = new LinkedHashSet<>(Collections.singleton(format));
        for (final String f : formats) {
            updated.add(f);
            if (updated.size() >= maxCount) {
                break;
            }
        }
        setString(R.string.pref_key__title_format_list, GsTextUtils.listToJsonString(updated));
    }

    public void setFormatShareAsLink(final boolean asLink) {
        setBool(R.string.pref_key__format_share_as_link, asLink);
    }

    public boolean getFormatShareAsLink() {
        return getBool(R.string.pref_key__format_share_as_link, true);
    }
}
