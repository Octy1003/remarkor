/*#######################################################
 *
 *   Maintained 2017-2025 by Gregor Santner <gsantner AT mailbox DOT org>
 *   License of this file: Apache 2.0
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
#########################################################*/
package net.gsantner.markor.activity;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.preference.Preference;
import androidx.preference.PreferenceCategory;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceScreen;

import com.rarepebble.colorpicker.ColorPreference;

import net.gsantner.markor.R;
import net.gsantner.markor.frontend.MarkorDialogFactory;
import net.gsantner.markor.frontend.filebrowser.MarkorFileBrowserFactory;
import net.gsantner.markor.model.AppSettings;
import net.gsantner.markor.util.BackupUtils;
import net.gsantner.markor.util.MarkorContextUtils;
import net.gsantner.markor.frontend.ReMarkorBackgroundDialogs;
import net.gsantner.markor.frontend.ReMarkorMarkerFormats;
import net.gsantner.markor.frontend.ReMarkorTrashSearch;
import net.gsantner.markor.util.ReMarkorBackgrounds;
import net.gsantner.markor.util.ReMarkorColors;
import net.gsantner.markor.util.ReMarkorStats;
import net.gsantner.markor.frontend.ReMarkorStatsBackup;
import net.gsantner.markor.util.ReMarkorIcons;
import net.gsantner.markor.util.ReMarkorShortcuts;
import net.gsantner.markor.util.ReMarkorUnlockPreference;
import net.gsantner.markor.widget.FileWidgetProvider;
import net.gsantner.markor.widget.TodoWidgetProvider;
import net.gsantner.opoc.frontend.base.GsActivityBase;
import net.gsantner.opoc.frontend.base.GsPreferenceFragmentBase;
import net.gsantner.opoc.frontend.filebrowser.GsFileBrowserOptions;
import net.gsantner.opoc.frontend.settings.GsFontPreferenceCompat;
import net.gsantner.opoc.util.GsContextUtils;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

import other.writeily.widget.WrMarkorWidgetProvider;

public class SettingsActivity extends MarkorBaseActivity {

    @SuppressWarnings("WeakerAccess")
    public static class RESULT {
        public static final int NOCHANGE = -1;
        public static final int CHANGED = 1;
        public static final int RESTART_REQ = 2;
    }

    public static int activityRetVal = RESULT.NOCHANGE;

    protected Toolbar toolbar;

    @Override
    public void onCreate(Bundle b) {
        // Must be applied before setContentView
        super.onCreate(b);

        // Load UI
        setContentView(R.layout.settings__activity);
        toolbar = findViewById(R.id.toolbar);

        // Custom code
        GsFontPreferenceCompat.additionalyCheckedFolder = new File(_appSettings.getNotebookDirectory(), ".app/fonts");
        toolbar.setTitle(R.string.settings);
        setSupportActionBar(findViewById(R.id.toolbar));
        toolbar.setNavigationIcon(getResources().getDrawable(R.drawable.ic_arrow_back_white_24dp));
        toolbar.setNavigationOnClickListener(view -> SettingsActivity.this.onBackPressed());
        showFragment(SettingsFragmentMaster.TAG, false);
    }

    protected void showFragment(String tag, boolean addToBackStack) {
        String toolbarTitle = getString(R.string.settings);
        GsPreferenceFragmentBase prefFrag = (GsPreferenceFragmentBase) getSupportFragmentManager().findFragmentByTag(tag);
        if (prefFrag == null) {
            switch (tag) {
                case SettingsFragmentMaster.TAG:
                default: {
                    prefFrag = new SettingsFragmentMaster();
                    toolbarTitle = prefFrag.getTitleOrDefault(toolbarTitle);
                    break;
                }
            }
        }
        toolbar.setTitle(toolbarTitle);
        FragmentTransaction t = getSupportFragmentManager().beginTransaction();
        if (addToBackStack) {
            t.addToBackStack(tag);
        }
        t.replace(R.id.settings__activity__fragment_placeholder, prefFrag, tag).commit();
    }

    @Override
    protected void onStop() {
        setResult(activityRetVal);
        super.onStop();
    }

    public static abstract class MarkorSettingsFragment extends GsPreferenceFragmentBase<AppSettings> {
        @Override
        protected AppSettings getAppSettings(Context context) {
            return AppSettings.get(context);
        }

        @Override
        protected void onPreferenceChanged(SharedPreferences prefs, String key) {
            activityRetVal = RESULT.CHANGED;
        }

        @Override
        @SuppressWarnings("rawtypes")
        protected void onPreferenceScreenChanged(PreferenceFragmentCompat preferenceFragmentCompat, PreferenceScreen preferenceScreen) {
            super.onPreferenceScreenChanged(preferenceFragmentCompat, preferenceScreen);
            final CharSequence title = preferenceScreen.getTitle();
            final Activity activity = getActivity();
            if (activity instanceof GsActivityBase && !TextUtils.isEmpty(title)) {
                ((GsActivityBase<?, ?>) activity).setToolbarText(title);
            }
        }
    }

    @Override
    public void onBackPressed() {
        GsPreferenceFragmentBase prefFrag = (GsPreferenceFragmentBase) getSupportFragmentManager().findFragmentByTag(SettingsFragmentMaster.TAG);
        if (prefFrag != null && prefFrag.canGoBack()) {
            prefFrag.goBack();
            return;
        }
        super.onBackPressed();
    }

    public static class SettingsFragmentMaster extends MarkorSettingsFragment {
        public static final String TAG = "SettingsFragmentMaster";

        @Override
        public int getPreferenceResourceForInflation() {
            return R.xml.preferences_master;
        }

        @Override
        public String getFragmentTag() {
            return TAG;
        }

        @Override
        public void doUpdatePreferences() {
            // ReMarkor: the list of shortcuts
            fillShortcuts(R.string.pref_key__remarkor_shortcut_own_pref, ReMarkorShortcuts.OWN);
            fillShortcuts(R.string.pref_key__remarkor_shortcut_markor_pref, ReMarkorShortcuts.MARKOR);

            // ReMarkor: until one is picked, the syntax color shown is the automatic one. No XML default,
            // as the color preference would store it right away.
            final Preference syntaxColor = findPreference(R.string.pref_key__syntax_color);
            if (syntaxColor != null && getContext() != null) {
                syntaxColor.setDefaultValue(ReMarkorColors.shownSyntaxColor(_appSettings, false));
            }
            final Preference syntaxColorLight = findPreference(R.string.pref_key__syntax_color_light);
            if (syntaxColorLight != null && getContext() != null) {
                syntaxColorLight.setDefaultValue(ReMarkorColors.shownSyntaxColor(_appSettings, true));
            }
            String remove = "/storage/emulated/0/";
            updateSummary(R.string.pref_key__notebook_directory,
                    _cu.htmlToSpanned("<small><small>" + _appSettings.getNotebookDirectory().getAbsolutePath().replace(remove, "") + "</small></small>")
            );
            updateSummary(R.string.pref_key__quicknote_filepath,
                    _cu.htmlToSpanned("<small><small>" + _appSettings.getQuickNoteFile().getAbsolutePath().replace(remove, "") + "</small></small>")
            );
            updateSummary(R.string.pref_key__todo_filepath,
                    _cu.htmlToSpanned("<small><small>" + _appSettings.getTodoFile().getAbsolutePath().replace(remove, "") + "</small></small>")
            );
            updatePreference(R.string.pref_key__is_launcher_for_special_files_enabled, null,
                    ("Launcher (" + getString(R.string.special_documents) + ")"),
                    getString(R.string.app_drawer_launcher_special_files_description), true
            );
            updateSummary(R.string.pref_key__exts_to_always_open_in_this_app, _appSettings.getString(R.string.pref_key__exts_to_always_open_in_this_app, ""));

            updateSummary(R.string.pref_key__snippet_directory_path, _appSettings.getSnippetsDirectory().getAbsolutePath());

            final String fileDescFormat = _appSettings.getString(R.string.pref_key__file_description_format, "");
            if (fileDescFormat.equals("")) {
                updateSummary(R.string.pref_key__file_description_format, getString(R.string.default_));
            } else {
                updateSummary(R.string.pref_key__file_description_format, fileDescFormat);
            }

            setPreferenceVisible(R.string.pref_key__is_multi_window_enabled, Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP);

            setPreferenceVisible(R.string.pref_key__set_encryption_password, Build.VERSION.SDK_INT >= Build.VERSION_CODES.M);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && _appSettings.isDefaultPasswordSet()) {
                updateSummary(R.string.pref_key__set_encryption_password, getString(R.string.hidden_password));
            }

            final int[] experimentalKeys = new int[]{
                    R.string.pref_key__swipe_to_change_mode,
                    R.string.pref_key__todotxt__hl_delay,
                    R.string.pref_key__markdown__hl_delay_v2,
                    R.string.pref_key__tab_width_v2,
                    R.string.pref_key__editor_line_spacing,
            };
            for (final int keyId : experimentalKeys) {
                setPreferenceVisible(keyId, _appSettings.isExperimentalFeaturesEnabled());
            }

            setPreferenceVisible(R.string.pref_key__material_you, Build.VERSION.SDK_INT >= Build.VERSION_CODES.S); // ReMarkor
            updateSummary(R.string.pref_key__app_icon, getString(ReMarkorIcons.selected(_appSettings).name)); // ReMarkor
            final Preference appIcon = findPreference(R.string.pref_key__app_icon); // ReMarkor
            if (appIcon instanceof ReMarkorUnlockPreference) {
                ((ReMarkorUnlockPreference) appIcon).setOnHold(this::unlockHiddenLooks);
            }

            // ReMarkor: background sets and the default one
            final Preference backgroundSets = findPreference(R.string.pref_key__remarkor_background_sets);
            final Preference backgroundDefault = findPreference(R.string.pref_key__remarkor_background_default);
            if (backgroundSets != null && backgroundDefault != null) {
                final Runnable showDefaultName = () -> {
                    final ReMarkorBackgrounds.Set set = ReMarkorBackgrounds.byId(
                            ReMarkorBackgrounds.load(_appSettings), _appSettings.getDefaultBackground());
                    backgroundDefault.setSummary(set != null ? set.name : getString(R.string.remarkor_background_none));
                };
                showDefaultName.run();
                backgroundSets.setOnPreferenceClickListener(preference -> {
                    ReMarkorBackgroundDialogs.showSets(getActivity(), getActivity().getSupportFragmentManager(), showDefaultName);
                    return true;
                });
                backgroundDefault.setOnPreferenceClickListener(preference -> {
                    ReMarkorBackgroundDialogs.showDefault(getActivity(), showDefaultName);
                    return true;
                });
            }

            // ReMarkor: files which are not where they were
            final Preference missingFiles = findPreference(R.string.pref_key__remarkor_missing_files);
            if (missingFiles != null) {
                missingFiles.setOnPreferenceClickListener(preference -> {
                    startActivity(new Intent(getActivity(), ReMarkorMissingActivity.class));
                    return true;
                });
            }

            // ReMarkor: the statistics have a backup file of their own
            final Preference backupStatistics = findPreference(R.string.pref_key__remarkor_statistics_backup);
            if (backupStatistics != null) {
                backupStatistics.setOnPreferenceClickListener(preference -> {
                    ReMarkorStatsBackup.save(getActivity(), getFragmentManager());
                    return true;
                });
            }
            final Preference restoreStatistics = findPreference(R.string.pref_key__remarkor_statistics_restore);
            if (restoreStatistics != null) {
                restoreStatistics.setOnPreferenceClickListener(preference -> {
                    ReMarkorStatsBackup.restore(getActivity(), getFragmentManager());
                    return true;
                });
            }

            // ReMarkor: delete the statistics
            final Preference deleteStatistics = findPreference(R.string.pref_key__remarkor_statistics_delete);
            if (deleteStatistics != null) {
                deleteStatistics.setOnPreferenceClickListener(preference -> {
                    new AlertDialog.Builder(getActivity(), R.style.Theme_AppCompat_DayNight_Dialog_Rounded)
                            .setTitle(R.string.remarkor_statistics_delete)
                            .setMessage(R.string.remarkor_statistics_delete_message)
                            .setNegativeButton(android.R.string.cancel, null)
                            .setPositiveButton(R.string.delete, (d, w) -> ReMarkorStats.get(getActivity()).deleteAll())
                            .show();
                    return true;
                });
            }

            // ReMarkor: looking for trashed files
            for (final int key : new int[]{R.string.pref_key__remarkor_trash_search_internal, R.string.pref_key__remarkor_trash_search_sd}) {
                final Preference search = findPreference(key);
                if (search != null) {
                    search.setOnPreferenceClickListener(preference -> {
                        ReMarkorTrashSearch.start(getActivity(), key == R.string.pref_key__remarkor_trash_search_sd);
                        return true;
                    });
                }
            }

            // ReMarkor: picking the marker format
            final Preference markerFormat = findPreference(R.string.pref_key__remarkor_marker_format_chosen);
            if (markerFormat != null) {
                markerFormat.setSummary(_appSettings.getMarkerFormat());
                markerFormat.setOnPreferenceClickListener(preference -> {
                    ReMarkorMarkerFormats.show(getActivity(), () -> preference.setSummary(_appSettings.getMarkerFormat()));
                    return true;
                });
            }

            refreshEditorColorPreferences();
        }

        // ReMarkor
        private void fillShortcuts(final int categoryKey, final Object[][] shortcuts) {
            final Preference found = findPreference(categoryKey);
            if (!(found instanceof PreferenceCategory) || ((PreferenceCategory) found).getPreferenceCount() > 0) {
                return;
            }
            for (final Object[] shortcut : shortcuts) {
                final Preference line = new Preference(found.getContext());
                line.setTitle((Integer) shortcut[0]);
                line.setSummary((String) shortcut[1]);
                line.setPersistent(false);
                line.setSelectable(false);
                line.setIconSpaceReserved(false);
                ((PreferenceCategory) found).addPreference(line);
            }
        }

        @SuppressLint("ApplySharedPref")
        @Override
        protected void onPreferenceChanged(final SharedPreferences prefs, final String key) {
            super.onPreferenceChanged(prefs, key);
            final Context context = getContext();
            if (context == null) {
                return;
            }

            if (eq(key, R.string.pref_key__language)) {
                activityRetVal = RESULT.RESTART_REQ;
                _appSettings.setRecreateMainRequired(true);
            } else if (eq(key, R.string.pref_key__app_theme)) {
                _appSettings.applyAppTheme();
                _appSettings.setRecreateMainRequired(true);
                recreateKeepingScreen();
            } else if (eq(key, R.string.pref_key__amoled_dark, R.string.pref_key__material_you, // ReMarkor
                    R.string.pref_key__accent_color_v2, R.string.pref_key__secondary_accent_color_v2,
                    R.string.pref_key__syntax_color_custom, R.string.pref_key__syntax_color, R.string.pref_key__syntax_color_light,
                    R.string.pref_key__syntax_in_view, R.string.pref_key__accent_backdrop,
                    R.string.pref_key__bottom_bar_animation, R.string.pref_key__bottom_bar_circle,
                    R.string.pref_key__header_shadow_off)) {
                FileWidgetProvider.updateFileWidgets();
                _appSettings.setRecreateMainRequired(true);
                if (getView() != null && eq(key, R.string.pref_key__accent_color_v2, R.string.pref_key__secondary_accent_color_v2, R.string.pref_key__syntax_color, R.string.pref_key__syntax_color_light)) {
                    // A color picked in the color dialog: give the dialog time to close and the value time to be stored
                    getView().postDelayed(this::recreateKeepingScreen, 350);
                } else {
                    recreateKeepingScreen();
                }
            } else if (eq(key, R.string.pref_key__widget_max_lines, R.string.pref_key__widget_max_chars)) { // ReMarkor
                FileWidgetProvider.updateFileWidgets();
            } else if (eq(key, R.string.pref_key__theming_hide_system_statusbar)) {
                activityRetVal = RESULT.RESTART_REQ;
                _appSettings.setRecreateMainRequired(true);
            } else if (eq(key, R.string.pref_key__ui_flat_top_bottom_bars)) {
                final Activity activity = getActivity();
                if (activity instanceof MarkorBaseActivity) {
                    ((MarkorBaseActivity) activity).applyActivityBarBackgroundColors();
                }
                _appSettings.setRecreateMainRequired(true); // ReMarkor: the bottom bar circle depends on it
            } else if (eq(key, R.string.pref_key__file_browser_show_dividers, R.string.pref_key__zen_mode_type,
                    R.string.pref_key__main_bottom_bar_show_tab_titles)) { // ReMarkor: the circle depends on the titles
                _appSettings.setRecreateMainRequired(true);
            } else if (eq(key, R.string.pref_key__is_launcher_for_special_files_enabled)) {
                boolean extraLaunchersEnabled = prefs.getBoolean(key, false);
                new MarkorContextUtils(getActivity()).applySpecialLaunchersVisibility(getActivity(), extraLaunchersEnabled);
            } else if (eq(key, R.string.pref_key__file_description_format)) {
                try {
                    new SimpleDateFormat(prefs.getString(key, ""), Locale.getDefault());
                } catch (IllegalArgumentException e) {
                    Toast.makeText(getContext(), e.getLocalizedMessage() + "\n\n" + getString(R.string.loading_default_value), Toast.LENGTH_SHORT).show();
                    prefs.edit().putString(key, "").commit();
                }
            } else if (eq(key, R.string.pref_key__share_into_format)) {
                try {
                    Toast.makeText(context, GsContextUtils.instance.formatDateTime(context, prefs.getString(key, ""), System.currentTimeMillis()), Toast.LENGTH_SHORT).show();
                } catch (IllegalArgumentException e) {
                    Toast.makeText(context, e.getLocalizedMessage() + "\n\n" + getString(R.string.loading_default_value), Toast.LENGTH_SHORT).show();
                }
            } else if (eq(key, R.string.pref_key__notebook_directory, R.string.pref_key__quicknote_filepath, R.string.pref_key__todo_filepath)) {
                WrMarkorWidgetProvider.updateLauncherWidgets();
                TodoWidgetProvider.updateTodoWidgets();
                FileWidgetProvider.updateFileWidgets();
            }
        }

        @Override
        @SuppressWarnings({"ConstantConditions", "ConstantIfStatement", "StatementWithEmptyBody"})
        public Boolean onPreferenceClicked(Preference preference, String key, int keyResId) {
            final FragmentManager fragManager = getActivity().getSupportFragmentManager();
            switch (keyResId) {
                case R.string.pref_key__request_external_storage: {
                    GsContextUtils.instance.requestExternalStoragePermission(getActivity());
                    return true;
                }
                case R.string.pref_key__color_preset: { // ReMarkor
                    showColorPresets();
                    return true;
                }
                case R.string.pref_key__app_icon: { // ReMarkor
                    showAppIcons();
                    return true;
                }
                case R.string.pref_key__add_widget: { // ReMarkor
                    if (!FileWidgetProvider.requestPin(getActivity())) {
                        Toast.makeText(getActivity(), R.string.add_widget_unsupported, Toast.LENGTH_LONG).show();
                    }
                    return true;
                }
                case R.string.pref_key__snippet_directory_path: {
                    MarkorFileBrowserFactory.showFolderDialog(new GsFileBrowserOptions.SelectionListenerAdapter() {
                        @Override
                        public void onFsViewerSelected(String request, File file, final Integer lineNumber) {
                            _appSettings.setSnippetDirectory(file);
                            doUpdatePreferences();
                        }

                        @Override
                        public void onFsViewerConfig(GsFileBrowserOptions.Options dopt) {
                            dopt.titleText = R.string.snippet_directory;
                            dopt.rootFolder = _appSettings.getNotebookDirectory();
                        }
                    }, fragManager, getActivity());
                    return true;
                }

                case R.string.pref_key__notebook_directory: {
                    MarkorFileBrowserFactory.showFolderDialog(new GsFileBrowserOptions.SelectionListenerAdapter() {
                        @Override
                        public void onFsViewerSelected(String request, File file, final Integer lineNumber) {
                            _appSettings.setNotebookDirectory(file);
                            _appSettings.setRecreateMainRequired(true);
                            doUpdatePreferences();
                        }

                        @Override
                        public void onFsViewerConfig(GsFileBrowserOptions.Options dopt) {
                            dopt.titleText = R.string.select_storage_folder;
                            dopt.rootFolder = _appSettings.getNotebookDirectory();
                        }
                    }, fragManager, getActivity());
                    return true;
                }
                case R.string.pref_key__quicknote_filepath: {
                    MarkorFileBrowserFactory.showFileDialog(new GsFileBrowserOptions.SelectionListenerAdapter() {
                        @Override
                        public void onFsViewerSelected(String request, File file, final Integer lineNumber) {
                            _appSettings.setQuickNoteFile(file);
                            _appSettings.setRecreateMainRequired(true);
                            doUpdatePreferences();
                        }

                        @Override
                        public void onFsViewerConfig(GsFileBrowserOptions.Options dopt) {
                            dopt.titleText = R.string.quicknote;
                            dopt.rootFolder = _appSettings.getNotebookDirectory();
                            dopt.newDirButtonEnable = false;
                        }
                    }, fragManager, getActivity(), MarkorFileBrowserFactory.IsMimeText);
                    return true;
                }
                case R.string.pref_key__todo_filepath: {
                    MarkorFileBrowserFactory.showFileDialog(new GsFileBrowserOptions.SelectionListenerAdapter() {
                        @Override
                        public void onFsViewerSelected(String request, File file, final Integer lineNumber) {
                            _appSettings.setTodoFile(file);
                            _appSettings.setRecreateMainRequired(true);
                            doUpdatePreferences();
                        }

                        @Override
                        public void onFsViewerConfig(GsFileBrowserOptions.Options dopt) {
                            dopt.titleText = R.string.todo;
                            dopt.rootFolder = _appSettings.getNotebookDirectory();
                            dopt.newDirButtonEnable = false;
                        }
                    }, fragManager, getActivity(), MarkorFileBrowserFactory.IsMimeText);
                    return true;
                }
                case R.string.pref_key__basic_color_scheme_markor: {
                    _appSettings.setEditorBasicColor(true, R.color.dark__primary_text, R.color.dark__background);
                    _appSettings.setEditorBasicColor(false, R.color.light__primary_text, R.color.light__background);
                    _appSettings.setRecreateMainRequired(true);
                    break;
                }
                case R.string.pref_key__basic_color_scheme_blackorwhite: {
                    _appSettings.setEditorBasicColor(true, R.color.white, R.color.black);
                    _appSettings.setEditorBasicColor(false, R.color.black, R.color.white);
                    _appSettings.setRecreateMainRequired(true);
                    break;
                }
                case R.string.pref_key__basic_color_scheme_solarized: {
                    _appSettings.setEditorBasicColor(true, R.color.solarized_fg, R.color.solarized_bg_dark);
                    _appSettings.setEditorBasicColor(false, R.color.solarized_fg, R.color.solarized_bg_light);
                    _appSettings.setRecreateMainRequired(true);
                    break;
                }
                case R.string.pref_key__basic_color_scheme_gruvbox: {
                    _appSettings.setEditorBasicColor(true, R.color.gruvbox_fg_dark, R.color.gruvbox_bg_dark);
                    _appSettings.setEditorBasicColor(false, R.color.gruvbox_fg_light, R.color.gruvbox_bg_light);
                    _appSettings.setRecreateMainRequired(true);
                    break;
                }
                case R.string.pref_key__basic_color_scheme_nord: {
                    _appSettings.setEditorBasicColor(true, R.color.nord_fg_dark, R.color.nord_bg_dark);
                    _appSettings.setEditorBasicColor(false, R.color.nord_fg_light, R.color.nord_bg_light);
                    _appSettings.setRecreateMainRequired(true);
                    break;
                }
                case R.string.pref_key__basic_color_scheme_greenscale: {
                    _appSettings.setEditorBasicColor(true, R.color.green_dark, R.color.black);
                    _appSettings.setEditorBasicColor(false, R.color.green_light, R.color.white);
                    _appSettings.setRecreateMainRequired(true);
                    break;
                }
                case R.string.pref_key__basic_color_scheme_sepia: {
                    _appSettings.setEditorBasicColor(true, R.color.sepia_bg_light__fg_dark, R.color.sepia_fg_light__bg_dark);
                    _appSettings.setEditorBasicColor(false, R.color.sepia_fg_light__bg_dark, R.color.sepia_bg_light__fg_dark);
                    _appSettings.setRecreateMainRequired(true);
                    break;
                }
                case R.string.pref_key__toolbar_presets_edit: { // ReMarkor
                    startActivity(new Intent(getActivity(), ToolbarPresetsActivity.class));
                    break;
                }
                case R.string.pref_key__plaintext__reorder_actions:
                case R.string.pref_key__asciidoc__reorder_actions:
                case R.string.pref_key__markdown__reorder_actions:
                case R.string.pref_key__wikitext_reorder_actions:
                case R.string.pref_key__orgmode__reorder_actions:
                case R.string.pref_key__todotxt__reorder_actions: {
                    startActivity(new Intent(getActivity(), ActionButtonSettingsActivity.class).putExtra(ActionButtonSettingsActivity.EXTRA_FORMAT_KEY, keyResId));
                    break;
                }
                case R.string.pref_key__set_encryption_password: {
                    MarkorDialogFactory.showSetPasswordDialog(getActivity());
                    break;
                }
                case R.string.pref_key__backup_settings: {
                    BackupUtils.showBackupWriteToDialog(getContext(), getFragmentManager());
                    break;
                }
                case R.string.pref_key__restore_settings: {
                    BackupUtils.showBackupSelectFromDialog(getContext(), getFragmentManager());
                    break;
                }
            }

            if (key.startsWith("pref_key__editor_basic_color_scheme") && !key.contains("_fg_") && !key.contains("_bg_")) {
                _appSettings.setRecreateMainRequired(true);
                doUpdatePreferences();
            }
            return null;
        }

        @Override
        public boolean isDividerVisible() {
            return false;
        }

        // ReMarkor: the settings screen that is open when the activity is recreated, or -1
        private static int _screenToRestore = -1;

        // ReMarkor: restart to apply a color or theme, and come back to the same screen
        private static int _scrollPosition = -1;
        private static int _scrollOffset;

        private void recreateKeepingScreen() {
            if (getActivity() != null) {
                _screenToRestore = getOpenScreenIndex();
                rememberScroll();
                getActivity().recreate();
            }
        }

        // ReMarkor: the first visible entry and how far it is scrolled, to come back to the same place
        private void rememberScroll() {
            _scrollPosition = -1;
            final androidx.recyclerview.widget.RecyclerView list = getListView();
            if (list != null && list.getLayoutManager() instanceof androidx.recyclerview.widget.LinearLayoutManager) {
                final androidx.recyclerview.widget.LinearLayoutManager manager = (androidx.recyclerview.widget.LinearLayoutManager) list.getLayoutManager();
                final int position = manager.findFirstVisibleItemPosition();
                final View first = manager.findViewByPosition(position);
                if (position >= 0 && first != null) {
                    _scrollPosition = position;
                    _scrollOffset = first.getTop() - list.getPaddingTop();
                }
            }
        }

        private void restoreScroll() {
            final int position = _scrollPosition;
            final int offset = _scrollOffset;
            _scrollPosition = -1;
            final androidx.recyclerview.widget.RecyclerView list = getListView();
            if (position >= 0 && list != null && list.getLayoutManager() instanceof androidx.recyclerview.widget.LinearLayoutManager) {
                final androidx.recyclerview.widget.LinearLayoutManager manager = (androidx.recyclerview.widget.LinearLayoutManager) list.getLayoutManager();
                list.post(() -> manager.scrollToPositionWithOffset(position, offset));
            }
        }

        @Override
        public void onResume() {
            super.onResume();
            if (_screenToRestore >= 0) {
                final int index = _screenToRestore;
                _screenToRestore = -1;
                if (index > 0) {
                    openScreenIndex(index);
                }
                restoreScroll();
            }
        }

        // ReMarkor: holding App icon
        private void unlockHiddenLooks() {
            ReMarkorIcons.unlock(_appSettings);
            Toast.makeText(getActivity(), R.string.hidden_icons_unlocked, Toast.LENGTH_SHORT).show();
        }

        // ReMarkor: pick the launcher icon, with a preview of each one
        private void showAppIcons() {
            final ReMarkorIcons.Icon selected = ReMarkorIcons.selected(_appSettings);
            final List<ReMarkorIcons.Icon> icons = ReMarkorIcons.available(_appSettings);
            final AlertDialog.Builder builder = new AlertDialog.Builder(getActivity()).setTitle(R.string.app_icon);
            final ArrayAdapter<ReMarkorIcons.Icon> adapter = new ArrayAdapter<ReMarkorIcons.Icon>(
                    builder.getContext(), android.R.layout.simple_list_item_1, icons) {
                @NonNull
                @Override
                public View getView(final int position, final View convertView, @NonNull final ViewGroup parent) {
                    final TextView view = (TextView) super.getView(position, convertView, parent);
                    final ReMarkorIcons.Icon icon = icons.get(position);
                    final float density = getResources().getDisplayMetrics().density;
                    final Drawable preview = ContextCompat.getDrawable(getContext(), icon.drawable);
                    if (preview != null) {
                        preview.setBounds(0, 0, (int) (48 * density), (int) (48 * density));
                    }
                    view.setCompoundDrawablesRelative(preview, null, null, null);
                    view.setCompoundDrawablePadding((int) (16 * density));
                    view.setPadding((int) (24 * density), (int) (8 * density), (int) (24 * density), (int) (8 * density));
                    // The dialog is measured without the icon, so say how tall a row is, or it comes out too short
                    view.setMinHeight((int) (64 * density));
                    view.setText((icon == selected ? "\u2713 " : "") + getString(icon.name));
                    return view;
                }
            };
            builder.setAdapter(adapter, (dialog, which) -> {
                final ReMarkorIcons.Icon icon = icons.get(which);
                _appSettings.setString(R.string.pref_key__app_icon, icon.key);
                ReMarkorIcons.apply(getActivity(), icon);
                doUpdatePreferences();
            }).show();
        }

        // ReMarkor: sets accent, secondary and syntax color in one go. The last entry saves the colors in use as a new palette.
        private void showColorPresets() {
            final List<ReMarkorColors.Preset> presets = ReMarkorColors.presets(_appSettings);
            final boolean canRestore = ReMarkorColors.hasRemovedBuiltIns(_appSettings);
            final String[] names = new String[presets.size() + (canRestore ? 2 : 1)];
            for (int i = 0; i < presets.size(); i++) {
                names[i] = presets.get(i).label(getActivity());
            }
            names[presets.size()] = "+ " + getString(R.string.color_preset_save_current);
            if (canRestore) {
                names[presets.size() + 1] = getString(R.string.color_preset_restore);
            }
            final AlertDialog dialog = new AlertDialog.Builder(getActivity())
                    .setTitle(R.string.color_preset)
                    .setItems(names, (d, which) -> {
                        if (which == presets.size()) {
                            askPaletteName();
                            return;
                        }
                        if (which > presets.size()) {
                            ReMarkorColors.restoreBuiltIns(_appSettings);
                            showColorPresets();
                            return;
                        }
                        presets.get(which).applyTo(_appSettings);
                        _appSettings.setRecreateMainRequired(true);
                        recreateKeepingScreen();
                    })
                    .create();
            dialog.show();
            // Hold a palette to delete it. The last one stays
            dialog.getListView().setOnItemLongClickListener((parent, view, position, id) -> {
                if (position >= presets.size() || presets.size() <= 1) {
                    return false;
                }
                final ReMarkorColors.Preset preset = presets.get(position);
                new AlertDialog.Builder(getActivity())
                        .setTitle(preset.label(getActivity()))
                        .setMessage(R.string.color_preset_delete_question)
                        .setPositiveButton(R.string.delete, (d, which) -> {
                            ReMarkorColors.remove(_appSettings, preset);
                            dialog.dismiss();
                            showColorPresets();
                        })
                        .setNegativeButton(R.string.cancel, null)
                        .show();
                return true;
            });
        }

        private void askPaletteName() {
            final EditText input = new EditText(getActivity());
            input.setHint(R.string.color_preset_name);
            input.setSingleLine(true);
            final FrameLayout box = new FrameLayout(getActivity());
            final int pad = Math.round(getResources().getDisplayMetrics().density * 20);
            box.setPadding(pad, pad / 2, pad, 0);
            box.addView(input);
            new AlertDialog.Builder(getActivity())
                    .setTitle(R.string.color_preset_save_current)
                    .setMessage(R.string.color_preset_delete_hint)
                    .setView(box)
                    .setPositiveButton(android.R.string.ok, (d, which) -> {
                        final String name = input.getText().toString().trim();
                        if (!name.isEmpty()) {
                            ReMarkorColors.saveCurrentAs(_appSettings, name);
                            Toast.makeText(getActivity(), R.string.color_preset_saved, Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton(R.string.cancel, null)
                    .show();
        }

        private void refreshEditorColorPreferences() {
            updateColorPreference(R.string.pref_key__basic_color_scheme__bg_light, _appSettings.getInt(R.string.pref_key__basic_color_scheme__bg_light, _cu.rcolor(getContext(), R.color.background)));
            updateColorPreference(R.string.pref_key__basic_color_scheme__fg_light, _appSettings.getInt(R.string.pref_key__basic_color_scheme__fg_light, _cu.rcolor(getContext(), R.color.primary_text)));
            updateColorPreference(R.string.pref_key__basic_color_scheme__bg_dark, _appSettings.getInt(R.string.pref_key__basic_color_scheme__bg_dark, _cu.rcolor(getContext(), R.color.background)));
            updateColorPreference(R.string.pref_key__basic_color_scheme__fg_dark, _appSettings.getInt(R.string.pref_key__basic_color_scheme__fg_dark, _cu.rcolor(getContext(), R.color.primary_text)));
        }

        private void updateColorPreference(@StringRes int key, int color) {
            Preference pref = findPreference(key);
            if (pref instanceof ColorPreference) {
                try {
                    ((ColorPreference) pref).setColor(color);
                } catch (Exception ignored) {
                }
            }
        }
    }
}
