# What ReMarkor changes compared to Markor

ReMarkor is a fork of [Markor](https://github.com/gsantner/markor). This file lists every place where the
code differs from upstream, so that updates from Markor can be merged without surprises.

**Based on upstream commit `8bb06aa` (2026-11-18).** Keep this line up to date after every sync.

## Syncing with upstream Markor

Run in Termux. The first line is only needed once.

```
cd ~/remarkor
git remote add upstream https://github.com/gsantner/markor
git fetch upstream
git log --oneline HEAD..upstream/master      # what is new. Nothing listed = up to date
git merge upstream/master
```

If git reports conflicts:

1. `git status` lists the files with `both modified`.
2. Open each one and search for `<<<<<<<`. Above `=======` is ReMarkor, below is upstream.
   Usually both parts are wanted. Lines marked `// ReMarkor` are ours and must stay.
3. When all are resolved: `git add -A && git commit` and `git push`.
4. Update the commit hash at the top of this file, then go through `SPECS.md`.
5. Update the `remarkor_base_*` values in `res/values/remarkor-info.xml` (shown in About Markor), the "Based on Markor" line under Fork Specifics in `README.md`, and, in the next ReMarkor version's entry, the same line in `res/raw/remarkor_changelog.md`.
6. See if upstream changed `res/xml/prefactions__more_information.xml`. ReMarkor does not use that file,
   so new entries have to be copied into `res/xml/remarkor_about_markor.xml` (or another `remarkor_*` page).

New editor tools added by upstream show up at the end of every toolbar preset, switched on, so they are not missed. Reorder or switch them off in the preset editor. If new installs should get them in the default presets, add them to `ReMarkorDefaultPresets` (`ORDER`, and the `OFF_*` lists where they should start switched off). After a sync, compare the tools in `format/*ActionButtons.java` with `ORDER`.

Small, frequent syncs are much easier than one big one.

### Files that will conflict first

These are changed most heavily, or hold build settings. Look at them first after a merge.

| File | Why |
| --- | --- |
| `app/build.gradle` | App ID `io.github.octy1003.remarkor`, signing for test builds and for the release build (same permanent key) |
| `app/src/main/AndroidManifest.xml` | One launcher entry per app icon, new activities and widget |
| `activity/SettingsActivity.java` | Color presets, app icon dialog, widget button, screen restore |
| `activity/MainActivity.java` | Onboarding start, bottom bar circle, Zen mode. Its manifest entry has `configChanges` (orientation, screen size and layout, keyboard), so rotating the phone does not remake the screen and open dialogs (file search and its results, Quick access) stay. Other changes, such as the theme or the language, still remake it. `layout/main__activity.xml` gives the tab pages a minimum height of 1dp: squeezed to nothing by the keyboard in landscape, the file list lost its header icons (an upstream weakness, which a rotation repairs only when the screen is remade) |
| `model/AppSettings.java` | New defaults and new settings |
| `opoc/frontend/base/GsPreferenceFragmentBase.java` | Remembering the open settings screen |
| `res/xml/preferences_master.xml` | New settings entries |

## Changed upstream files

| Feature | Files |
| --- | --- |
| **View mode keeps its place when rotated** (small option, on by default: `pref_key__view_keep_position_rotate`; the scroll position is saved as a fraction of the page and restored when the page has loaded) | `DocumentEditAndViewFragment`, `MarkorWebViewClient`, `AppSettings`, `preferences_master.xml` |
| **Links in the syntax color** (small option, View mode, every theme, on by default: `pref_key__links_syntax_color`) | `MarkdownTextConverter`, `AppSettings`, `preferences_master.xml` |
| **Colors and themes** (accent colors, AMOLED black, Material You, readable bar text) | `AppSettings`, `MarkorBaseActivity`, `TextConverterBase`, `MarkdownTextConverter`, `MarkdownSyntaxHighlighter`, `SyntaxHighlighterBase`, `TodoTxtBasicSyntaxHighlighter`, `Match`, `TextSearchHandler`, `TextSearchViewHolder` |
| **Top and bottom bars** (flat bars, shadow off, tinted icons, pill or circle behind the selected tab, a pill by default) | `MainActivity`, `MarkorBaseActivity`, `ActionButtonSettingsActivity`, `DocumentEditAndViewFragment`, `GsFileBrowserFragment`, `GsFileBrowserDialog` |
| **File browser** (favourites with a circle, header colors) | `GsFileBrowserListAdapter`, `GsFileBrowserFragment`, `GsFileBrowserDialog`, `MoreInfoFragment` |
| **Settings screens** (presets, app icon, remember the open screen) | `SettingsActivity`, `GsPreferenceFragmentBase`, `MoreInfoFragment` |
| **First start** (onboarding replaces the intro; the ReMarkor tour is opened from its last step; `IntroActivity` only keeps the "first start done" flag, its old Markor slides are no longer used) | `MainActivity`, `IntroActivity`, `GsBackupUtils` (a settings import that does not close the app), `BackupUtils` (backup file name) |
| **Quick access** (bookmark button above +, bookmark entries in the file and editor menus) | `MainActivity`, `GsFileBrowserFragment`, `DocumentEditAndViewFragment`, `main__activity.xml`, `filesystem__menu.xml`, `document__edit__menu.xml`, `preferences_master.xml`. The rest is new: `ReMarkorBookmarks`, `QuickAccessDialog` (a fixed wide window, not as wide as the longest file name), `remarkor-quick-access.xml` (+ hu, ro) |
| **File widget limits** (lines and characters, only the start of a file is read) | `AppSettings` |
| **Fully offline** (the preview blocks all network loads) | `DocumentEditAndViewFragment`, `AppSettings` |
| **Status bar and search icons** (dark icons on light bars) | `MarkorBaseActivity`, `DocumentEditAndViewFragment` |
| **Search progress** (files checked / all files, with a bar, colored like the menus) | `FileSearchEngine` |
| **Changelog popup** shows the ReMarkor changelog, once per version name | `MainActivity`, `AppSettings` |
| **Link long press in view mode** opens a small dialog | `DocumentEditAndViewFragment` |
| **Back ends the file selection** | `GsFileBrowserFragment` |
| **Search in the selected items** | `GsFileBrowserFragment`, `MarkorDialogFactory`, `FileSearchEngine`, `remarkor-features.xml` (+ hu, ro) |
| **Failed move or copy** keeps the original and says so; “Overwrite” goes to the Trash (fixes to upstream behavior; keep after a sync) | `WrMarkorSingleton` |
| **Backwards selection** no longer crashes cut and duplicate (fix to upstream behavior; keep after a sync) | `ActionButtonBase`, `AsciidocActionButtons` |
| **F11 and Esc** for Zen mode | `MarkorBaseActivity`, `ZenModeHost`, `MainActivity`, `DocumentActivity` |
| **APK and zip names** (GitHub Actions) | `.github/workflows` (both) |
| **Search in selection** keeps the selected area when the search changes | `TextSearchHandler` |
| **Keyboard shortcuts** (list and choices in the settings) | `ReMarkorShortcuts`, `remarkor-shortcuts.xml` (+ hu, ro); small edits in `MarkorBaseActivity`, `ZenModeHost`, `MainActivity`, `DocumentActivity`, `DocumentEditAndViewFragment`, `SettingsActivity`, `AppSettings`, `ReMarkorToolbarPresets`, `preferences_master.xml` |
| **Delayed notes and rotation steps** | `ReMarkorToast`, `ReMarkorRotation`; small edits in `ActionButtonBase`, `MarkorBaseActivity`, `DocumentEditAndViewFragment` |
| **Achievements** (on the statistics screen) | `ReMarkorAchievements`, `ReMarkorStats`, `ReMarkorStatsData`, `ReMarkorStatsActivity`, `remarkor-statistics.xml` (+ hu, ro); small edit in `NewFileDialog` |
| **No sliding rows when opening a folder** | `GsFileBrowserListAdapter` |
| **Backgrounds** (editor, own settings page) | `ReMarkorBackgrounds`, `ReMarkorBackgroundRules`, `ReMarkorBackgroundView`, `ReMarkorBackgroundBars`, `ReMarkorBackgroundDialogs`, `remarkor-backgrounds.xml` (+ hu, ro); small edits in `DocumentEditAndViewFragment`, `document__edit__menu.xml`, `AppSettings`, `SettingsActivity`, `preferences_master.xml`, `TextConverterBase` |
| **Statistics** (Others page, own settings page) | `ReMarkorStats`, `ReMarkorStatsData`, `ReMarkorStatsTracker`, `ReMarkorStatsActivity`, `ReMarkorStatsBackup`, `ReMarkorStatsChart`, `ReMarkorStatsDiagram`, `remarkor-statistics.xml` (+ hu, ro); small edits in `HighlightingEditor`, `DocumentEditAndViewFragment`, `MarkorBaseActivity`, `ReMarkorInfoFragment`, `remarkor_more.xml`, `AppSettings`, `SettingsActivity`, `preferences_master.xml`, `AndroidManifest.xml`, `WrRenameDialog`, `WrMarkorSingleton` |
| **Missing files** (ReMarkor settings); per-file settings and bookmarks follow renames and moves | `ReMarkorRemembered`, `ReMarkorPaths`, `ReMarkorMissingActivity`, `remarkor-missing-files.xml` (+ hu, ro); small edits in `AppSettings`, `ReMarkorTrash`, `SettingsActivity`, `preferences_master.xml`, `AndroidManifest.xml`, `WrRenameDialog`, `WrMarkorSingleton` |
| **Trash** (file list menu, own settings page) | `ReMarkorTrash`, `ReMarkorTrashNames`, `ReMarkorTrashDialog`, `ReMarkorTrashSearch`, `remarkor-trash.xml` (+ hu, ro); small edits in `GsFileBrowserFragment`, `filesystem__menu.xml`, `FileSearchEngine`, `SettingsActivity`, `AppSettings`, `preferences_master.xml` |
| **Markers** (Tools menu, format in settings) | `ReMarkorMarkers` (text rules), `ReMarkorMarkerDialog`, `ReMarkorMarkerFormats`, `ReMarkorDocumentReader`, `remarkor-markers.xml` (+ hu, ro), pin and pinboard icons (Material Symbols); small edits in `DocumentEditAndViewFragment`, `ActionButtonBase`, `TextSearchViewHolder`, `AppSettings`, `SettingsActivity`, `document__edit__menu.xml`, `preferences_master.xml` |
| **Zen mode** (hide the header while writing) | `MainActivity`, `DocumentActivity`, `DocumentEditAndViewFragment` |
| **Editor toolbar** (bar colors, one Toolbar entry in the editor menu for off and presets, toolbar presets) | `ActionButtonBase`, `DocumentEditAndViewFragment`, `AppSettings`, `document__edit__menu.xml`, `document__fragment__edit.xml` |
| **To-do.txt** (no automatic date: the "Don't add today's date automatically" switch is on by default; its key `pref_key__todotxt__no_auto_date_new_tasks` replaces upstream's `..._auto_date_new_tasks`) | `TodoTxtAutoTextFormatter`, `FormatRegistry`, `AppSettings` |
| **Windows** (a file already open in a window comes forward instead of opening again (or, if that window is in split screen, or both its normal and its read-only window are open, only a toast and nothing moves), read-only window with a raw syntax view, refresh button and search without replace; also touches `TextSearchViewHolder`) | `DocumentActivity`, `DocumentEditAndViewFragment`, `document__edit__menu.xml`, `preferences_master.xml` (marker setting) |
| **New file dialog** (own dialog style, FILE button, Cancel/Folder/File together on the right, can be switched back) | `NewFileDialog` |
| **Others tab** (short menu with sub pages) | `MoreFragment` (one line), `AndroidManifest.xml`. The rest is new |
| **No rating popup or rating entry** (ReMarkor is not on the Play Store) | `MainActivity` |
| **Version** `[Markor version]-R[ReMarkor version]` | `app/build.gradle` |

Most changes are marked with a `// ReMarkor` comment.

## New files

| Files | Purpose |
| --- | --- |
| `.github/workflows/release.yml` | The Release job: started by hand, builds the signed and minified Default flavor, makes a DRAFT GitHub release with the APK, the mapping file and the changelog text |
| `util/ReMarkorColors` | All color rules: accent colors, presets, readable text on a color |
| `util/ReMarkorIcons` | The app icons and switching between them |
| `util/ReMarkorMenus` | Tints the icons in popup menus |
| `util/ReMarkorUnlockPreference` | Hold the App icon entry for 1.5 seconds to unlock hidden icons and looks |
| `com/google/android/material/color/ReMarkorColorLoader` | Replaces color resources while the app runs, which is how the chosen colors reach the whole app. Lives in a Google package on purpose, to use a package-private part of the Material library |
| `frontend/BottomBarIndicator` | The circle behind the selected bottom bar tab |
| `activity/OnboardingActivity` | First start: features, settings import, notes folder |
| `activity/ReMarkorTourActivity`, `res/layout/remarkor_tour_*.xml`, `res/drawable-nodpi/remarkor_tour_*.webp`, `res/values*/remarkor-tour.xml` | The scrolling tour: a part with text and a screenshot for each feature, with a pill-shaped Continue button at the end. Opened from the onboarding and from About ReMarkor |
| `util/ReMarkorDefaultPresets` | The four toolbar presets every install starts with (one shared tool order, different tools on). Missing ones can be added again from the presets menu |
| `util/ReMarkorFileFinder` | Finds likely new places of a renamed or moved bookmark (Quick access "Not found" rows) |
| `util/ReMarkorFolderPath` | The "Copy path" entry of the folder menu: a switch in the settings (on by default), and the path escaped for a shell, ready to paste after `cd`. It used to be "Open in Termux" too; that and its permission are gone |
| `util/ReMarkorToolbarPresets`, `util/ToolbarPreset`, `activity/ToolbarPresetsActivity` | Toolbar presets: saved toolbar layouts shared by file types. Stored in the app settings. The toolbar settings of each file type are never changed. A new preset starts in ReMarkor's own tool order (`ReMarkorDefaultPresets.order()`) and the editor switches to it. Presets can be reordered and switched off (hidden from the picker, not deleted); the toolbar settings of the file types can be imported as a preset's order. Main switch "Toolbar presets" off = original behavior. `ToolbarPreset` has unit tests |
| `activity/ReMarkorInfoFragment`, `activity/ReMarkorInfoActivity`, `res/xml/remarkor_*.xml` (more, build, licenses, about, base build), `res/values*/remarkor-info.xml` | The Others tab and its sub pages. The fragment extends upstream's `MoreInfoFragment` and reuses its keys |
| `res/raw/remarkor_changelog.md` | The changelog users see |
| `util/ReMarkorCrashReporter` | All builds: saves a report on a crash and offers it (Share, Copy) on the next start. Also under ReMarkor > Last crash report. Hooked in with one line in upstream's `ApplicationObject` |
| `util/ReMarkorSearchFilter` | Search limited by file name and size. Hooked into `FileSearchEngine` and `FileSearchDialog`. Has unit tests |
| `util/ReMarkorThemeButton` | Optional menu entry: Light, Dark, AMOLED, System. Hooked into both menus, `GsFileBrowserFragment`, `DocumentEditAndViewFragment` and `MarkorBaseActivity` |
| `util/ReMarkorUltraZen` | Full screen Zen mode (the Zen setting is Off / Zen / Ultra Zen, see `AppSettings.getZenMode`). Hooked into `MainActivity`, `DocumentActivity`, `ApplicationObject` and `SettingsActivity` |
| `activity/ZenModeHost` | Small interface shared by the two screens that support Zen mode |
| `res/drawable/ic_remarkor_window_rw.xml`, `ic_remarkor_window_ro.xml` | Header icons of the normal / read-only window (Material Symbols `draft_orders`, `highlight_text_cursor`, outlined 400, Apache 2.0), shown in the toolbar logo slot before the title |
| Read-only window start mode | A read-only window opens in the raw text view (`_rawMode = _readOnly`); the menu still switches to the rendered view |
| Window marker mode `text` | Instead of icons the title gets a smaller accent-colored "rw" / "r-" after it (a span on the title, `DocumentEditAndViewFragment.updateWindowTitle`) |
| `util/ReMarkorViewSearch.java` | View-mode search painted like the editor's search (matches are marked in the page, the WebView's own find is fixed orange/yellow) |
| `res/values/remarkor-windows.xml` (+ hu, ro) | Texts of the read-only window (Tools > Open read-only window) |
| `widget/FileWidget*` | The custom file widget. `FileWidgetRules` holds the parsing rules and has unit tests |
| `res/...` | Launcher icons, backdrops, widget and onboarding layouts. Values are in `remarkor-flavor.xml` and `attrs-remarkor.xml` |

## Other changes

- `app/build.gradle`: new application IDs (`io.github.octy1003.remarkor` and `..._dev`), and test builds can be
  signed with a permanent key through the `REMARKOR_KEYSTORE_*` environment variables.
- `app/proguard-rules.pro`: keeps `ReMarkorUnlockPreference`, which is created by name from the settings XML.
- `.github/workflows/build-android-project.yml`: build and cache setup.
- `ReMarkorColors`: built-in palettes (Pastel green, Grayscale, Vivid blue, Cherry, Markor, and Blueprint in test builds), the secret Cutesy palette (shown once hidden looks are unlocked) and palettes saved by the user (a settings string, one per line). Each palette has two syntax colors, for the dark and the light theme (`pref_key__syntax_color`, `pref_key__syntax_color_light`). Any palette can be removed except the last one; built-in ones can be restored. On the first start, `applyDefaultsOnFirstRun` (called from `ApplicationObject`) saves the build's default palette, unless colors are already chosen.
- `TextConverterBase`: View mode `::selection` uses the editor's text highlight color.
- `DocumentActivity`: the file name is set as the task label (the name in recents) when separate windows are on. Whether it shows depends on the launcher. It was not visible in Lawnchair or Trebuchet (LineageOS, Android 16), so it is not promised in the README. To test on other phones.
- `README.md`, `res/raw/licenses_3rd_party.md`: ReMarkor texts.
- `.github/ISSUE_TEMPLATE/`: Markor's issue forms are removed and replaced by `remarkor_bug_report.yml` and its `config.yml` (problems that also happen in Markor are pointed to Markor). After a sync, git may say these files were "deleted by us" or changed: keep our version (`git rm` the upstream forms again). Issue forms only show on the default branch.
- `README.md`: download link, screenshots (`screenshots/`, plus the tour images from `res/drawable-nodpi`) and the issue link.
- Changed resources: `preferences_master.xml`, `strings.xml` (+ Hungarian and Romanian, new ReMarkor texts need adding to both), `styles.xml`, `colors.xml`, `arrays.xml`,
  `dimens.xml`, a few layouts, and the main launcher icon.

## Known issues

Accepted on purpose, not planned to be fixed.

- **The app closes shortly after setup if its storage was cleared while a non-default app icon was set.**
  Not a crash: Android remembers the switched-on launcher entry, but ReMarkor has forgotten the choice and
  switches back to the default. Disabling the entry the app was opened with makes Android close it (about
  10 seconds later). No crash report is written; `dumpsys activity exit-info` shows `REMOVE TASK`. Happens
  once, nothing is lost. A possible fix, if ever wanted: in `ReMarkorIcons.selected`, with no saved choice,
  keep the launcher entry that is switched on.
- Not tested, but may do the same for the same reason: picking another icon in the settings, and importing
  settings with a different icon during setup.

## Making a release

1. Raise the `R` number in `versionName` (`app/build.gradle`, the `[Markor version]` + `-R[ReMarkor version]` line) and add the entry on top of `res/raw/remarkor_changelog.md`. The changelog text is also the text of the GitHub release.
2. Pick the `R` number as REL-8 in `SPECS.md` says. Raise `versionCode` (same file) for every release. Android only installs an update over an existing install if the number is higher. After a sync with upstream the code can follow upstream's if it is higher.
3. Go through the parts of `SPECS.md` that were touched on a test build, then push.
4. On GitHub: Actions > Release > Run workflow. It builds the signed, minified Default flavor and makes a **draft** release with the APK, the mapping file (only if minify is on) and the changelog text. It needs two repository secrets: `KEYSTORE_BASE64` (the permanent key, base64) and `KEYSTORE_PASSWORD`. Without them the job stops before building.
5. Install the draft's APK on a phone and go through `SPECS.md` (first start defaults, hidden icons, settings, the app icon dialog). Then press Publish.
6. Keep the mapping file of every release. It is needed to read crash reports from the minified build.

## When changing things later

- For a new ReMarkor version, raise the `R` number in `app/build.gradle` and add an entry on top of
  `res/raw/remarkor_changelog.md`.
- `SPECS.md` says how ReMarkor should behave. A change that alters behavior changes the matching statements in the same commit, and it is also the list to test from (only the touched parts, plus everything after an upstream sync). It is one file for all versions: the git tag of a release keeps that release's copy.
- Prefer a new file over editing an upstream one. A new file never conflicts.
- When an upstream file has to change, keep the change small and mark it `// ReMarkor`.
- Do not reformat or reorder imports in upstream files, it only creates conflicts.
- Defaults live in two places: the getter in `AppSettings` and `android:defaultValue` in the settings XML.
  Change both together.
