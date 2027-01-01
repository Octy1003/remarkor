# ReMarkor R2.0 Behavior Specs

**v2026.10.0-R2.0 (165) / not released yet**

## 0. About this document

This document says how ReMarkor should behave, so that every manual test can be written from it. Anything not listed here behaves like Markor.

- **Numbering:** each statement has a short code (for example COL-3). Test results point at these codes, so a failed test says which promise was broken.
- **Wording:** “should” statements are what a tester checks. “Accepted” statements are things that look odd but were decided on purpose (see the last section).
- **Build types:** the **release build** (Default flavor: signed, minified, app ID `io.github.octy1003.remarkor`) is what people get. The **test build** (Atest flavor, app ID `io.github.octy1003.remarkor_dev`) starts in the Blueprint palette with the Blueprint icon and a date-based version. Both can be installed next to each other and next to Markor.
- **Looks:** every look statement holds in light mode, dark mode and AMOLED black, and with Material You on (Android 12 or newer).
- **Scope:** only ReMarkor’s own additions are specified in detail. Upstream Markor features are covered by one short list (section 19).

| Word | Meaning |
| --- | --- |
| Palette | A saved set of colors: accent, secondary, syntax, secondary syntax |
| Accent color | The main highlight color (bars, buttons, selected items) |
| Secondary color | The color of the bars and menus |
| Syntax color | The color used to highlight text in the editor and View mode |
| View mode | The rendered preview of a note (the eye button) |
| Raw view | The plain text view with syntax highlighting |
| Window | A separate editor window (Android task), used when “Open each file in a new window” is on |
| Quick access | The bookmark button above “+” and its list of bookmarks and recent files |
| Preset | A saved toolbar layout shared by file types |

## 1. Install, first start and onboarding

A fresh install opens the onboarding before anything else, and ends on the main screen with sensible defaults.

**Install**

- **INS-1** The release APK installs next to the test build and next to Markor (different app IDs, each with its own icon, settings and data).
- **INS-2** The release APK installs as an update over an earlier release of itself (same permanent key, no “conflict” message). The version code rises with every release.
- **INS-3** The app opens without a crash. The version matches with the one noted above (the test build adds the build time).

**Onboarding (fresh install)**

- **ONB-1** The onboarding opens first, with the logo and the feature list. It never shows Markor’s old intro slides.
- **ONB-2** Back goes one step back, and closes the app on the first page.
- **ONB-3** The vibe-code notice is readable in light and dark mode.
- **ONB-4** Choosing a settings file (.json) shows it on the page and suggests the notes folder stored in it. Importing does not close the app.
- **ONB-5** Choosing a notes folder shows the chosen path.
- **ONB-6** Rotating the phone keeps the page and the choices.
- **ONB-7** “Take the tour” opens the tour. Back from the tour returns to the last onboarding step without ending the setup.
- **ONB-8** Start opens the main screen with no changelog popup. The notes folder, quick note and to-do files exist in the chosen folder.

**Defaults on a fresh install**

- **DEF-1** Release build: Pastel green palette, no separate syntax color, Dark app icon. Test build: Blueprint palette with its syntax color and the Blueprint icon.
- **DEF-2** The bottom bar indicator is a pill with the “Open” animation.
- **DEF-3** Toolbar presets already exist (four of them), without ever opening the preset editor.
- **DEF-4** Recently opened files shows 3.
- **DEF-5** Markor’s own settings have ReMarkor’s default config.
- **DEF-6** An install that already has colors keeps them after an update.

**Changelog popup**

- **CHG-1** Updating an existing install shows the ReMarkor changelog once, readable in light and dark, and not again for the same version name. A fresh install shows none.

## 2. ReMarkor tour

The tour is one scrolling page with nine parts, each with text and (for most) a screenshot, and it can be opened from two places.

- **TOU-1** Onboarding > “Take the tour” and Others tab > About ReMarkor > “ReMarkor tour” open the same page.
- **TOU-2** The page has nine parts. Screenshots display properly.
- **TOU-3** A pill-shaped Continue button at the end of the page, on the right.
- **TOU-4** Continue and Back both return to where the tour was opened from.

## 3. Colors, palettes and themes

The chosen colors reach the whole app, and no screen keeps Markor’s red/orange once another palette is picked.

**Palettes**

| Palette | Accent | Secondary | Syntax | Secondary syntax | Where listed |
| --- | --- | --- | --- | --- | --- |
| Pastel green | c1f7c1 | 263126 | none (uses accent) | none (uses accent) | always, first in the release build |
| Grayscale | e0e0e0 | 474747 | none (uses accent) | none (uses accent) | always |
| One Bit | ffffff | 000000 | none (uses accent) | none (uses accent) | always, after Grayscale. In light mode, where the colors trade places, search matches are gray |
| Vivid blue | 09a0e0 | 133f57 | 286de0 | 286de0 | always, after One Bit |
| Cherry | e00060 | 421a1a | 249938 | 249938 | always, after Vivid blue |
| Markor | f04b4b | 1f1f36 | ef6d01 | ef6d01 | always, last of the built-in ones |
| Blueprint | 64f0e2 | 2c4a5c | 06ac7c | 06ac7c | first in the test build, after unlocking in the release build |
| Cutesy | ff1493 | 390769 | none (uses accent) | none (uses accent) | only after unlocking hidden looks |

- **COL-1** Picking a palette changes the colors, and the settings screen stays open on the same page at the same scroll place.
- **COL-2** The current colors can be saved under a name and appear in the list. Holding any palette offers delete, except the last one left. “Restore default palettes” brings the built-in ones back.
- **COL-3** Vivid blue and Cherry have the colors in the table, are named in Hungarian and Romanian, and can be removed and restored like the others.
- **COL-4** All palettes are readable in light mode too.
- **COL-5** Switching from the Markor palette to another leaves no orange anywhere.
- **COL-6** On the first start the build’s default palette is saved, unless colors are already chosen.

**Color pickers**

- **COL-7** A hand-picked accent or secondary color applies, and the app refreshes itself without a manual restart.
- **COL-8**  The app returns to the same nested screen after changing a color or theme, and Back still goes to its parent. A brief flash of the parent screen is accepted.
- **COL-9** Custom colors work across the whole app on Android 11 or newer.

**Syntax color**

- **SYN-1** “Separate syntax color” on, without ever picking one: highlighting uses the accent, also after opening the settings again.
- **SYN-2** “Separate syntax color” off: its color picker is greyed out.
- **SYN-3** Syntax highlighting in View mode is on by default and can be turned off. View mode selected text uses the editor’s selection color.
- **SYN-4** With the separate syntax color on there are two pickers. “Syntax color” is used in the dark theme, “Secondary syntax color” in the light theme (editor, View mode, widget).
- **SYN-5** Until a secondary syntax color is picked, the light theme uses the syntax color. This includes colors chosen and palettes saved in R1.0.
- **SYN-6** Picking a palette sets both, and saving the current colors keeps both.

**Material You**

- **MY-1** Material You on: presets, the color pickers and both syntax color entries are greyed out.
- **MY-2** Material You off: they work again and the chosen colors are back.

**Light, dark, AMOLED**

- **THM-1** AMOLED black is its own switch. Dark mode is pure black with it on, also in View mode.
- **THM-2** AMOLED works while the app follows the system theme: system dark is black, system light is light.

**Theme button**

- **THM-3** Off by default. Turned on, it is in the file browser and editor menus and cycles Light, Dark, AMOLED, System (with a toast), then Light again. The screens behind follow.

## 4. Bars, menus and other looks

Bars, menus and dialogs use the chosen colors, and text and icons on them can always be read.

**Bottom bar and indicator**

- **BAR-1** The selected tab has a pill (default). Switching tabs animates it as set in the settings: off, fade, open or slide.
- **BAR-2** “Use a circle instead of a pill” off (default): a wide pill, about 3:2, in all four animation modes. On: a circle.
- **BAR-3** With tab titles on there is no indicator. Without titles the bar is tall enough that the pill or circle does not touch its edges.
- **BAR-4** “Additional visibility” off: the animation and circle entries are greyed out. On: the extra backgrounds show. The favourites circle in the file browser follows this setting.

**Top and bottom bars**

- **TOP-1** Flat bars on and off both look right, and text and icons can be read, also in light mode.
- **TOP-2** Status bar icons (clock, battery) are dark on light bars and light on dark bars, on every screen.
- **TOP-3** The bar shadow is off by default. Turned on (Small quality of life options), there is a shadow under the top bar, the bottom bar and the editor toolbar.
- **TOP-4** The editor toolbar color matches the top and bottom bars (flat and colored, light and dark), and its icons can be read.

**Menus and dialogs**

- **MEN-1** Popup menus (three dots, long press, sort) have visible icons and the ReMarkor menu color.
- **MEN-2** The file and folder selector dialog header has readable text on colored bars.
- **MEN-3** The crash report dialog and the search progress message have the menu background and are readable in light, dark and AMOLED.

**Headings and links (View mode)**

- **HEA-1** Links are in the syntax color in every theme, also visited ones, while “Links use the syntax color” is on (default). With it off they keep the normal link color.
- **HEA-2** H1 and H2 have no underline by default and get one when the setting is on. Headings are colored in the accent color.

**Color rules**

The chosen colors are not always used as picked. In light mode the two chosen colors trade places, and Material You replaces both.

| Role | Dark mode | Light mode | Material You |
| --- | --- | --- | --- |
| Highlight color (text, icons, selected items) | chosen accent | chosen secondary | system accent 1 (shade 200 dark, 600 light) |
| Backdrop color (behind highlights, colored bars) | chosen secondary | chosen accent | system accent 2 (shade 800 dark, 100 light) |

- **RC-1** In light mode the chosen secondary color highlights text and icons, and the chosen accent color is the backdrop behind them. In dark mode it is the other way round.
- **RC-2** “Additional visibility” on: highlighted elements sit on the backdrop color. Off: the backdrop is transparent.
- **RC-3** The add (+) button: with the backdrop on it is filled with the backdrop color and its icon has the highlight color. With it off it is filled with the highlight color and its icon is black or white, whichever can be read.
- **RC-4** The main button of a dialog: with the backdrop on it is filled with the highlight color and its text has the backdrop color. With it off it has no fill and its text has the highlight color.
- **RC-5** Colored (not flat) top and bottom bars use the backdrop color. Text and icons on them are black or white, whichever has more contrast. Flat bars use the screen background.
- **RC-6** Syntax highlighting uses the separate syntax color (in light mode the secondary one, see SYN-4) when it is on, a color is set and Material You is off. Otherwise it uses the highlight color if that is readable on the editor background (contrast at least 2.5, or better than the backdrop color), and the backdrop color if not.
- **RC-7** List markers, quotes and the widget’s checkboxes use a quieter version of the highlight color (65 percent highlight, 35 percent editor background).
- **RC-8** Search matches in the editor and in View mode: in dark mode the highlight color at about 25 percent (other matches) and 50 percent (active match). In light mode the backdrop color, solid, with the active match 20 percent darker.
- **RC-9** Menu background: small menus use the app background color, with 4 dp rounded corners. In dark mode without AMOLED they are darker than the screen (about #090909 against #171717). With AMOLED the screen is pure black and the menus are dark gray (#171717), never black.
- **RC-10** Icons inside popup menus use the normal text color of the theme. Icons on the toolbar itself follow the bar color.
- **RC-11** Custom colors reach the whole app only on Android 11 or newer. On older versions the app keeps its default colors.

## 5. App icons

One ReMarkor icon exists in the launcher at a time, and the Others tab shows the chosen one.

- **ICO-1** The app icon dialog lists Dark, Light, Monochrome dark and Monochrome light without scrolling (plus Blueprint in the test build).
- **ICO-2** Picking each icon changes the launcher icon within a few seconds, and only one ReMarkor icon exists at a time.
- **ICO-3** Icons look right in a round and a square launcher: nothing important is clipped.
- **ICO-4** Android 13 or newer with themed icons on: the icon shows the Re and the pencil in the wallpaper colors, whichever app icon is chosen.
- **ICO-5** The icon in the Others tab follows the chosen icon.
- **ICO-6** Holding the “App icon” entry for 1.5 seconds unlocks the hidden icons and looks (the Cutesy palette too). This works in the release build (minify must not break it).
- **ICO-7** All hidden icons show and work. Blueprint is not listed in the release build.
- **ICO-8** Accepted: if the app’s storage is cleared while a non-default icon is set, the app closes once shortly after setup (see the last section).

## 6. Settings screen

All ReMarkor settings live in their own ReMarkor menu, and Markor’s own settings are untouched.

**Structure**

- **SET-1** The ReMarkor menu has these lists in this order: Color (only color choices), Visuals (AMOLED, app icon, additional visibility, bottom bar animation and circle, syntax in View mode), Features (Quick access, toolbar presets, copy folder path, window markers, Zen mode, theme button, fully offline, widget and the rest; Trash comes right after Toolbar presets) and, last, Small quality of life options (header shadow, heading underlines, intuitive new file buttons, no automatic date, links use the syntax color, keep place when rotating).
- **SET-2** The original Markor settings are unchanged.
- **SET-3** Every ReMarkor default exists both in code and in the settings screen, and they agree (a fresh install shows each switch in the state this document says).

**Behavior**

- **SET-4** “Add custom file widget” opens the pin dialog, or explains how to add the widget by hand.
- **SET-5** Every switch in Small quality of life options does what it says.
- **SET-6** The settings backup file is named `BACKUP_remarkor_...`. Restoring a backup brings back the ReMarkor settings too (colors, presets, bookmarks if they are part of it).
- **SET-7** The open settings screen is remembered: after leaving the app and coming back, or after a color or theme change, the same (nested) screen is open and Back goes to its parent.

## 7. Main screen and new file dialog

The main screen keeps Markor’s tabs, and rotating the phone does not remake it.

- **MAIN-1** The Quick note and To-do tabs work as before (type, save, reopen).
- **MAIN-2** Rotating the phone keeps everything: each tab (Files, To-Do, More) in landscape and back, the file list, the Quick access button, the keyboard and the bottom bar all look right. MainActivity handles orientation, screen size, layout and keyboard changes itself, so open dialogs stay (file search, its results, Quick access).
- **MAIN-3** Other changes (theme, language, colors) still remake the screen as before.
- **MAIN-4** No rating popup appears, however often the app is opened, and there is no rating entry.
- **MAIN-5** In landscape, open the file search, tap its text box so the keyboard opens, then close both: the header icons are still there and tapping the title still works (also with the bottom bar titles on, and after rotating to landscape).

**New file dialog**

- **NEW-1** The “+” button opens a dialog with Cancel, Folder and File together on the right.
- **NEW-2** “Intuitive file/folder creation buttons” off: Folder is on the left and File says OK again, as in Markor.

## 8. Quick access

Quick access is a list of bookmarked files and folders plus recently opened files, opened from a button above “+”.

**The button**

- **QA-1** A bookmark button in the highlight color sits above “+”, only on the Notebook tab.
- **QA-2** With the switch off in the settings, the button and the Bookmark menu entries are gone, and the bookmarks are back when it is turned on again (nothing is deleted).
- **QA-3** Holding the button opens the last opened file when “Long press opens the last file” is on, and the list when it is off.

**Bookmarks**

- **QA-4** A file or folder can be bookmarked from the file browser menu (select, three dots), and a file from the editor menu. The list shows them in the order they were added.
- **QA-5** Dragging the handle reorders them and the order stays after closing the list. Holding a row removes it.
- **QA-6** A folder opens in the Notebook tab, a file in the editor.

**Recents**

- **QA-7** “Recently opened” lists as many files as set (3 by default). Off hides it.

**Window**

- **QA-8** The dialog is wide by default, also with only short file names (not as wide as the longest name). Long names are cut in the middle. It fits a small phone and landscape.
- **QA-9** Rotating the phone with the dialog open keeps it open.

**Missing files**

- **QA-10** A bookmarked file or folder that was deleted or moved is dimmed and says “Not found”. Tapping it does not crash, also when the phone is rotated during the search.
- **QA-11** A renamed bookmarked file says “Not found, tap to find it”. Tapping lists similar files (best match first, searchable). Picking one swaps the bookmark in place, same position. Holding the row still removes it.
- **QA-12** A recent file that no longer exists is not listed at all: the recents only keep files that still exist, so renamed or moved files simply disappear from it. The “tap to find it” help is for bookmarks only. A missing bookmarked folder lists similar folders the same way as QA-11.
- **QA-13** Renaming or moving in ReMarkor keeps the bookmark, also for what is inside a renamed folder. “Not found” is for changes made by other apps.

## 9. File browser

The file browser is Markor’s, with a few ReMarkor additions.

- **FB-1** Favourite folders show the accent circle, only with “additional visibility” on.
- **FB-2** With files selected, Back ends the selection and does not leave the app or the folder.
- **FB-3** The folder menu (or the menu with nothing selected) has “Copy path”, below “Settings” where that is shown. The path of that folder goes to the clipboard and a toast says so.
- **FB-4** The copied path is escaped for a shell, so ` cd  ` plus a paste works in Termux even with spaces or brackets in the name.
- **FB-5** “Copy folder path” off in Settings > ReMarkor > Features hides the entry.
- **FB-6** The file menu has bookmark entries (see Quick access) and, when turned on, the theme button entry.
- **FB-7** Opening a folder (also going back, and in the file and folder pickers) shows the rows in their places right away, also with names that take two lines or more. Nothing slides. Rows may still move when something changes inside the open folder (delete, sort).
- **FB-8** When a move or copy fails, a short message says so. The original stays and no half-copied file is left behind.
- **FB-9** “Overwrite” when moving or copying sends the replaced file to the Trash, and brings it back if the move or copy fails. With the Trash off it is deleted. A folder cannot be replaced by a file from inside it.

## 10. Editor

The editor is Markor’s, recolored, with Zen mode and a few menu additions.

**Looks**

- **ED-1** Markdown headings, links, lists and quotes use the theme colors.
- **ED-2** Search in a note highlights matches, and the search panel matches the editor background.
- **ED-3** In light mode the search icon, close icon and typed text are dark.
- **ED-4** The editor menu has a Toolbar entry (see Toolbar presets), a Bookmark entry (see Quick access), the theme button entry when turned on, and Tools > Open read-only window (see Windows).
- **ED-5** Cut and Duplicate work the same when the text was selected backwards.
- **ED-6** “Search in selection” keeps searching the text that was selected, also after jumping through matches, typing another search or replacing.

**Zen modes**

- **ZEN-1** “Zen mode option in the editor menu” has three choices: Off, Zen, Ultra Zen. Off hides the menu entry. The entry says “Ultra Zen” when that is chosen. An earlier Zen choice is kept after updating.
- **ZEN-2** Zen: the header hides, a hint shows, and Back shows the header again.
- **ZEN-3** Zen mode stays on after rotating the phone.
- **ZEN-4** Zen mode on the main screen ends when the tab is switched.
- **ZEN-5** Ultra Zen hides both system bars, also after closing a dialog. It leaves no empty strip at the top, and the keyboard does not cover the text. Leaving it brings the normal layout back.
- **ZEN-6** With a physical keyboard, F11 starts the chosen zen mode in an editor and ends it. Esc ends it too, before doing anything else. With the option off, F11 does nothing.

**Keyboard shortcuts**

- **KB-1** Ctrl + and Ctrl − change the text size of the open file by one step, in Edit and in View mode, within the limits of the font size list. Ctrl + 0 makes the file follow the size in the settings again.
- **KB-2** Ctrl + Shift + T goes through hidden, the file type’s own toolbar and the presets, naming each, or (by choice) only shows and hides the toolbar. With toolbar presets switched off it only says that they are needed.
- **KB-3** Ctrl + Shift + B goes through none and each set for the file, or (by choice) only shows and hides its background. It does nothing where the menu has no Background entry.
- **KB-4** Ctrl + Shift + E switches between Edit and View mode. Ctrl + Shift + O does what the Rotate tool does; on the main screen it ends when the tab is switched.
- **KB-5** Ctrl + Shift + D does what the theme button does, on every screen, also when the button is not shown in the menus.
- **KB-6** Settings > ReMarkor > Shortcuts lists all shortcuts, ReMarkor’s and Markor’s apart. Toolbar and Background can be “go through” (the default), “show or hide” or “off”.
- **KB-7** While stepping through toolbars or backgrounds, the name is shown a second after the last press. The Rotate tool goes landscape, portrait, following the phone’s setting; it says nothing for the first two, and names the last after a second.

**To-do.txt**

- **TD-1** A new line has no date by default (“Don’t add today’s date automatically” is on). With that switch off, a new line gets today’s date.
- **TD-2** Projects and contexts are colored, and done tasks are struck through.

## 11. Toolbar presets

A preset is a saved toolbar layout (which tools, in which order) shared by all file types. A file type’s own toolbar settings are never changed by presets.

**In the editor**

- **TB-1** On a fresh install every file type’s own toolbar settings are Markor’s defaults. ReMarkor’s own order exists only in the presets.
- **TB-2** The editor menu’s “Toolbar” (wrench) lists: Toolbar off, Own toolbar of the file type, and the presets.
- **TB-3** Off hides the toolbar in every file type and is kept after reopening a file.
- **TB-4** “Own toolbar of the file type” shows that file type’s own toolbar. A preset shows the preset, even for a file type with “show toolbar” off.
- **TB-5** A preset shows only the tools the file type has (Markdown tools do not show in plain text). A tool like Bold appears in every file type that has it, in the preset’s place.
- **TB-6** “Remember preset for each file type” off: one choice for all file types. On: each file type keeps its own.
- **TB-7** “Use presets for” off for a file type: it uses its own toolbar, and the editor menu has no preset entry for it.

**Preset editor**

- **TB-8** Settings > ReMarkor > Toolbar presets > “Edit presets” opens on the Default preset. Toggling and dragging tools is kept after going back and reopening.
- **TB-9** The editor lists every tool once (not once per file type). Turning a tool off turns it off in every file type. Dragged order is kept, also in the editor toolbar.
- **TB-10** A new preset (every tool on in ReMarkor’s own order, or a copy of the open one) can be created, renamed, deleted (the last one cannot be deleted) and chosen. Creating one switches the editor to it right away: the title shows its name and a “Now editing” message appears. Later changes go to the new preset, and the one open before keeps its tools.
- **TB-11** Rotating the phone keeps the same preset open (not Default), and the next switch changes that preset.
- **TB-12** “Take order from file types” gives the file types’ (Markor’s) order and switches, and leaving and returning keeps it.

**Preset list**

- **TB-13** Manage presets: drag to reorder, switch a preset off. Off presets disappear from the editor’s Toolbar picker, on brings them back. A selected preset that is switched off acts as “Off”.
- **TB-14** A fresh install has four presets: Default, Formatting and links, Editing and shortcuts, Power user, all with the shared tool order. “Add the default presets” re-adds deleted ones.
- **TB-15** Default preset names follow the app language, also after changing it. Renamed presets keep their name.

**Main switch**

- **TB-16** Main switch off: no Toolbar entry in the editor menu, and every file type has exactly its old toolbar, even if the toolbar was set to off before.
- **TB-17** After using presets, the per-file-type settings are unchanged.

## 12. View mode

View mode renders the note, in the chosen colors, fully offline if asked, and keeps its place when the phone is rotated.

**Rendering** (also the minify check, so run it on the release build)

- **VW-1** Markdown preview shows headings, bold, italic, lists, tables, code blocks, links and images.
- **VW-2** Math (KaTeX) shows, and a dollar sign inside a code block is not broken.
- **VW-3** Syntax highlighting in View mode shows colors when on.
- **VW-4** To-do.txt and other file types preview without errors.

**Keeping the place when rotated** (on by default, Small quality of life options)

- **VW-5** Scroll a long note to the middle and rotate the phone (both ways): the same part of the page is shown, not the top. With the setting off it starts at the top.
- **VW-6** Scroll View mode to the middle, switch to the editor, rotate, and switch back: the same part is shown. Rotating twice in the editor changes nothing.
- **VW-7** The editor still keeps its place when rotated.

**Selection and search**

- **VW-8** Selected text uses the same color as in the editor, in light and dark.
- **VW-9** Search matches look like the editor’s search (same colors, square corners, text keeps its color, active match stronger). Next, previous and Enter go through the matches and scroll to them. The counter (for example 2/7) is right and readable.
- **VW-10** Clearing the text or closing the search removes the marks. Matches over formatting (half a bold word) are found. Checkboxes and links still work after a search.

**Checkboxes and links**

- **VW-11** Checked and unchecked checkboxes use the accent color.
- **VW-12** Long press on a link opens a small dialog with the address, Cancel and Copy, the message at the top.

**Offline**

- **VW-13** “Fully offline” off: a note with an online image shows the image. On: it does not (open the note again after changing the switch). The switch is for the preview only; it does not block the app’s network access.

## 13. Windows and the read-only window

With “Open each file in a new window” on (the ReMarkor default), a file is never open twice for editing, and any file can also get a read-only window next to its normal one.

**Opening files in windows**

- **WIN-1** Opening a file that already has a window brings that window forward, and no second one appears. Opening it with a line number (search result, bookmark) jumps to that line.
- **WIN-2** After closing that window with Back, opening the file makes a new window. After rotating the phone the file is still found, not opened twice.
- **WIN-3** Different files get their own windows. With the setting off nothing changes from Markor.
- **WIN-4** If the file’s window is in split screen (with another app or with ReMarkor), opening the file again shows the “open in split screen” message and nothing moves. The file list is not pulled into the split screen. Without split screen the window comes to the front.
- **WIN-5** The window of a file is found by its real path, so two paths to the same file count as one window.

**Opening a read-only window**

- **RO-1** Editor menu > Tools > Open read-only window opens a new window (next to the current one in split screen) in the raw view. The title says “(read-only)”, the recents entry has that name too, and a hint shows once.
- **RO-2** The read-only window starts in the raw view for every file type. The eye button switches to the rendered page and back.
- **RO-3** Opening the read-only window twice brings the first one forward. A normal and a read-only window of the same file can both be open.
- **RO-4** The “Open read-only window” entry is not shown inside a read-only window, nor for Quick note and To-do on the main screen.
- **RO-5** When both a normal and a read-only window of a file are open (anywhere on screen), opening that file from the main screen or another window moves nothing and shows a toast that it is already open in two windows. The entry inside the normal window still brings its read-only window forward.
- **RO-6** A normal and a read-only window of a file are both open, one or both of them in split screen: opening the file from the main screen shows the “already open in two windows” toast and nothing moves. No window is brought back and split screen is not rearranged.
- **RO-7** Accepted: a read-only window of a new file that does not exist on disk yet does nothing.

**Inside the read-only window**

- **RO-8** There is no pencil, but a “code” button. The raw text has its syntax highlighting. Text can be selected and copied (formatting characters included). No keyboard appears and nothing can be typed or pasted.
- **RO-9** There are no undo, redo, save, search-and-replace or format entries and no formatting toolbar. Swiping to change mode does nothing. Ticking a Markdown checkbox in View mode does nothing.
- **RO-10** A refresh button is always visible in the header, before the eye / code button, and loads the file again. On the rendered page it keeps the scroll place.
- **RO-11** Search works in the raw view (find, next, previous, count), with no replace toggle, field or buttons, also not after picking from the search history.
- **RO-12** Rotating keeps the same view (raw or rendered).
- **RO-13** Share > PDF or Image from a new read-only window works, and the window shows the rendered page afterwards. A normal window shares as before.

**Staying in sync with the normal window**

- **RO-14** Typing in the normal window shows in the read-only window after Reload or when it comes back to the front.
- **RO-15** Leaving the read-only window never changes the file, nor the remembered view mode, View mode position or cursor position of the normal window.

**Window markers** (Settings > ReMarkor > Features > “Write/Read-Only marker visibility”)

| Setting | Read-only window | Normal window |
| --- | --- | --- |
| Off | no marker | no marker |
| Read-only window only | text-cursor icon before the title | none |
| Both windows (default) | text-cursor icon | pencil-in-circle icon, only while that file has a read-only window open |
| Text marker | small accent “r-” before the title | small accent “rw” before the title, only while a read-only window is open |

- **MRK-1** Markers follow the table. A marker appears when the read-only window opens and goes away when it closes. Other files’ windows are not affected.
- **MRK-2** Icons are in the accent color (or the header text color if the accent cannot be read on the header) and vertically centered with the title. The file name keeps its size and style, before and after the opening animation, in the top and bottom half of split screen.
- **MRK-3** Markers sit before the file name. Recent apps show “rw” / “r-” before the name.
- **MRK-4** With separate windows on, the recents entry of an open file shows its file name and the main window still says ReMarkor. Accepted: whether the name shows depends on the launcher (see the last section).

## 14. File search

Search in the file browser can be limited by file name and size, shows its progress, and survives rotating the phone.

- **FS-1** A name filter such as “2026, .md, .txt” only finds files matching one of the parts, and no folders. An empty filter finds everything.
- **FS-2** Files over the size limit (default 1 MB) are not searched inside, but are still found by name. The fields keep their values.
- **FS-3** The progress message shows files checked of all files and the matches so far, with a bar that fills up. It has the menu background and is readable in light, dark and AMOLED.
- **FS-4** The Cancel button in the progress message is readable and stops the search.
- **FS-5** Rotating the phone with the search dialog open keeps the dialog, its typed text and options.
- **FS-6** Rotating during a search keeps it running, and the progress message stays.
- **FS-7** Rotating with the results open keeps the list, the filter text and the scroll place. Tapping a result still opens the file.
- **FS-8** Accepted: the file picker inside the editor (hosted by the editor window, not the main screen) still closes on rotation.
- **FS-9** With files or folders selected, the search button stays, and the dialog says it searches the selected items. Only those are searched, selected folders with everything inside (and their own names can be results).
- **FS-10** A selected item is searched even if search normally skips it (such as a .git folder). Skipped folders inside a selected folder stay skipped.
- **FS-11** The selection is still there after closing the results. There is no search in Favourites and Recent.

## 15. File widget

The custom widget shows the start of any text file the user picks, and every widget remembers its own file and options.

**Adding and configuring**

- **WID-1** Adding the widget asks for a file, and the file name can be shown or hidden.
- **WID-2** Pressing Cancel while adding (in the picker, with Back, or in the options dialog) leaves a widget that asks to choose a file. Tapping it opens the picker again.
- **WID-3** Reconfiguring a widget that shows a file: the picker has “Use current file” at the bottom, looking like Cancel, and it opens the file name switch for that file. A new widget has no such button.
- **WID-4** Every widget remembers its own file and options.

**Content**

- **WID-5** Markdown shows headings, bold, italic, links, lists with checkboxes, code blocks and rules.
- **WID-6** Checkboxes use the muted syntax color (in color only when “Syntax in View mode” is on) in light, dark and AMOLED, with different accent colors.
- **WID-7** To-do.txt: dates are hidden, done tasks are struck through, projects and contexts are colored, and tasks are separate rows.
- **WID-8** Tapping a line opens the file at that line.

**Limits and safety**

- **WID-9** A long file shows only its first part, and the widget stays smooth (only the start of the file is read).
- **WID-10** The line limit (500 by default) and the character limit (10000 by default) can be changed in the settings, and changing one updates the widget. A huge one-line file (for example JSONL) shows only its start and does not break the widget.
- **WID-11** After the file is moved or deleted, the widget asks to choose a file again.

## 16. Others tab and About pages

The Others tab is a short menu with sub pages, all with a readable header and a working Back.

- **OTH-1** The tab has five entries: ReMarkor (icon, package, version), Licenses, Settings, About Markor, About ReMarkor.
- **OTH-2** The version reads like v[base Markor version]-R[N].[M] (test builds add the build time).
- **OTH-3** ReMarkor opens the build information, and Copy puts it in the clipboard. The ReMarkor changelog opens and is readable in light and dark.
- **OTH-4** Licenses: the Markor license, the ReMarkor notice and the open source licenses all open.
- **OTH-5** About Markor: every link and dialog works, the project team lists Gregor, and the base build information and the Markor changelog open.
- **OTH-6** About ReMarkor: the whole description is visible (the fork specifics too), the developer and GitHub entries open the browser, and the tour entry opens the tour.
- **OTH-7** Every sub page keeps a readable header and a working Back, also after rotating.
- **OTH-8** Changing the app icon or colors is reflected in the tab.

## 17. Crash reports

After a crash, the next start offers the report to share or copy. This works in every build.

- **CR-1** ReMarkor > Last crash report, with no report yet: “Test crash” closes the app.
- **CR-2** Opening the app again shows the report dialog once, with version, commit, device and the error.
- **CR-3** The dialog is wide. Cancel, Share and Copy are on the right in that order, with Share and Copy highlighted.
- **CR-4** Copy and Share both give the whole report, and it can be opened again from Last crash report.

## 18. Translations

All new ReMarkor texts exist in English, Hungarian and Romanian.

- **TR-1** Phone in Hungarian: the ReMarkor settings, the tour, About ReMarkor, the icon names (monochrome ones too), the palette names, the new file dialog and the Toolbar menu are Hungarian. Nothing is cut off or overlapping, and no raw string names show.
- **TR-2** Phone in Romanian: the same list is Romanian.
- **TR-3** Another language (for example German): the ReMarkor texts fall back to English and nothing crashes.
- **TR-4** Changing the phone language while the app is open: the app picks it up when reopened.
- **TR-5** Accepted: a few hard-coded English texts remain on the build information page.

## 19. Markor basics that must keep working

A short smoke test that the original app is untouched.

- **MK-1** A note can be created, edited, saved and reopened.
- **MK-2** A folder can be created, a file renamed, moved and deleted (with the trash or confirmation as set).
- **MK-3** Undo and redo work in the editor.
- **MK-4** Quick note and To-do on the main screen keep their text.
- **MK-5** Text shared into ReMarkor from another app can be made into a new file.
- **MK-6** An encrypted note can be created and opened (release build, if used).

## 20. Syncing with upstream and releasing

After a merge from Markor or before a release, the app must build, start and behave as this document says.

- **REL-1** After a sync the app builds and starts, `REMARKOR-CHANGES.md` shows the new upstream commit at the top (now `8bb06aa`, 2026-11-18), and the base version appears in the `remarkor_base_*` values, the README and the changelog.
- **REL-2** New upstream editor tools appear at the end of every preset, switched on. `ReMarkorDefaultPresets.ORDER` is compared with the tools in `format/*ActionButtons.java`.
- **REL-3** Upstream changes to `prefactions__more_information.xml` are copied into the ReMarkor About pages.
- **REL-4** A release raises the `R` number in `versionName` and the `versionCode`, and adds the changelog entry on top (it is also the release text).
- **REL-8** The `R` number is `major.minor`. The minor number goes up by one for a release with only bug fixes, a sync with Markor, or a few smaller features. The major number goes up (and the minor one starts at 0) when the release adds one or more bigger features. The part before `-R` is the Markor version.
- **REL-5** The Release workflow (started by hand) builds the signed, minified Default flavor and makes a draft GitHub release with the APK, the mapping file and the changelog text. The draft APK is tested before it is published.
- **REL-6** The signing key lives in the GitHub secrets `KEYSTORE_BASE64` and `KEYSTORE_PASSWORD`, and a copy is kept outside GitHub.
- **REL-7** Keeping this document true: a change that alters behavior changes the matching statements here in the same step, and a patch is not finished until it does. A new feature gets its own statements before it is tested. Before a release, a copy of this document is marked up locally (which items were checked, which were not delivered).

## 21. Known issues and accepted decisions

These look odd but were decided on purpose, so a tester should not report them as bugs.

- **KI-1** If storage is cleared while a non-default app icon is set, the app closes once after the setup. No crash, no report, nothing lost. Picking another icon in the settings, or importing settings with a different icon during setup, may do the same (not tested).
- **KI-2** A read-only window of a new file that is not saved to disk yet does nothing.
- **KI-3** The file picker inside the editor window closes when the phone is rotated (only the main screen keeps its dialogs).
- **KI-4** The file name in recents depends on the launcher. It shows on Android 7. It was not visible in Lawnchair or Trebuchet on Android 16, so it is not promised.
- **KI-5** On Android 16 (LineageOS, Trebuchet) the recents screen sometimes shows empty headers and blank previews, for other apps’ cards too. Clicking a card fixes it. No cause was found in ReMarkor’s code. If it keeps happening, removing the task label update on pause is the first experiment.
- **KI-6** Changing a color or theme in a nested settings screen briefly shows the parent screen.
- **KI-7** Windows in split screen are rearranged by Android, so the exact result can differ between devices.
- **KI-8** A file restored from the Trash under a numbered name (because its old name is in use again) starts without its statistics, favorite mark, bookmark and file settings. Those stay with the old name.

## 22. Markers

- **PIN-1** Tools has “Marker actions” (pinboard icon) and “Add marker” (pin icon), only where the text can be edited (not in View mode or a read-only window).
- **PIN-2** “Add marker” asks for a name and writes `@@@name@@@` (the chosen format) on its own line at the cursor. Left empty, the name is `marker N`, shown in the empty field: N counts the `marker N`s already there and never repeats one. Markers already written are not changed when the format changes.
- **PIN-3** “Marker actions” has the width of Quick access and is as high as its content, a long list scrolls. Ticking does not move or resize anything. It lists “Start of file”, every marker with its line, and “End of file” with the number of lines. At most two can be picked. A marker name used more than once cannot be picked: tapping it jumps there.
- **PIN-4** With two picked: Delete, Copy, Copy to file / Search in, Select (three rows if the first does not fit). They work on the text between the two, and the markers stay.
- **PIN-5** Delete asks first and can be undone.
- **PIN-6** Copy has no limit. Above 100,000 characters a message says to use “Copy to file” if pasting fails.
- **PIN-7** “Copy to file” suggests the first marker’s name or header title, saves next to the file with the same extension (an encrypted note stays encrypted), and never overwrites a file.
- **PIN-8** With one picked: “Paste from file” inserts the chosen text file on its own lines after the marker, or at the very start or end.
- **PIN-9** After an action that stays in the editor the keyboard comes up, and a selection stays.
- **PIN-10** Settings has a “Markers” page: the marker format, and switches to list H1, H2 and H3 headers (all on at first). One format is in use at a time: `@@@{name}@@@` (default) or an own one. Own ones are saved and can be deleted. A format needs `{name}` once with something on both sides, otherwise it is refused.
- **PIN-11** Headers are listed only in Markdown files, `#` style only, not from code blocks or the block between `---` lines at the top. A header can be picked even if its title repeats.
- **PIN-12** A header picked first belongs to the text (its title is copied or deleted with it). A header picked second stays untouched. “Paste from file” inserts below the header’s line.
- **PIN-13** If the text changes while “Marker actions” or its delete question is open (for example the file was changed by another app), it closes and says so. “Paste from file” then inserts nothing.
- **PIN-14** With one point ticked, “Jump to marker” (“Jump there” for a header or an end of the document) puts the list away and goes there.
- **PIN-15** The list has a row where the cursor is, which can be ticked like a marker (to paste there, or as one end of a range). It can be switched off in the marker settings.

## 23. Trash

- **TRS-1** Settings > ReMarkor has a “Trash” page, after Toolbar presets, with the switch, on by default. Off, “Delete” works as in Markor.
- **TRS-2** On, “Delete” in the file list asks “Move to Trash?” and renames the item to `.trashbin-name` in the same folder (`.trashbin~2-name` and so on if taken). There is no second button for deleting for good. Trashed items are kept until deleted from the Trash.
- **TRS-3** The file list menu (nothing selected) has “Trash” below “Settings”, also while the setting is off as long as items are listed. It lists trashed items with their folder, newest first, with Select all (again: none), Restore and Delete forever.
- **TRS-4** Restore gives back the old name, with a number if that name is in use again. Delete forever asks first.
- **TRS-5** A trashed folder is renamed as a whole. What was trashed inside it stays trashed, is listed again once the folder is restored, and is deleted with the folder.
- **TRS-6** The “Trash” page has two buttons that search all of the internal storage, or all of the SD card, for trashed items, for example after a folder was renamed or moved. A message says how many were added.
- **TRS-7** With hidden files shown, deleting something that is in the Trash deletes it for good.
- **TRS-8** Trashed items are left out of file search and of the snippet list. If renaming fails, nothing is deleted and a message says so.

## 24. Backgrounds

- **BG-1** Settings > ReMarkor has a “Backgrounds” page. The switch is off by default. Off, there is no menu entry and every file has the plain background; sets and choices are kept.
- **BG-2** A set has a name and four images: dark portrait, dark landscape, light portrait, light landscape. At least one is required. Each has its own brightness, from 80% darker to 80% lighter. “Turn portrait images when the phone is sideways” is off by default. Holding the text of a brightness slider resets it to 0.
- **BG-3** Images are read from where they are, nothing is copied. A set with a missing file says “image missing”, and the plain color shows instead. The set’s editor marks which image is missing.
- **BG-4** The image for the theme and orientation is used; if missing, the same theme in the other orientation, then the other theme. Sideways, a portrait image is turned or cropped as set. Images fill the area and keep their proportions.
- **BG-5** There is a default background (none until a set exists; the first set becomes it).
- **BG-6** “Background”, last under File settings in the three-dot menu (not in a read-only window; in View mode only with “Show in View mode”), picks Default, None or a set. The file remembers it by its path; a deleted set falls back to the default.
- **BG-7** Backgrounds show behind the editor text, and in View mode with “Show in View mode” (off by default). Shared and printed pages never have them. Opening the keyboard does not resize the image.
- **BG-8** “Show behind bars” (off by default): in a file window the image continues behind the status bar, header and toolbar, which get the set’s bar brightness for the dark or light theme. QuickNote and To-Do have normal bars.

## 25. Statistics

- **STA-1** Settings > ReMarkor > Statistics (after Trash). “Count statistics” is on by default. Off, nothing is counted and the entry on the Others page is hidden; what was counted stays.
- **STA-2** Only file paths and numbers are saved, per day and file, in a private file of the app. No text. “Delete statistics” asks first and removes all of it.
- **STA-3** Edit and view time are counted separately, only for the window in use (the one with focus), including QuickNote, To-Do and read-only windows (read-only counts as view).
- **STA-4** Time stops after nothing happened for the limit: 1 minute while editing, 5 in View mode, both can be changed. The quiet time up to the limit counts.
- **STA-5** Counted: the keyboard, a real keyboard, paste, cut, and toolbar tools with their dialogs. Not counted: loading a file, undo and redo, list formatting done by itself, and sorting in To-Do.
- **STA-6** Added text is “pasted” if it came from Paste or is 30 characters or more at once, else “typed”. Removed text is “in bulk” from 30 characters. In a replaced word only the part that differs counts.
- **STA-7** History follows files and folders renamed or moved in ReMarkor. Trashed files keep their old path. For changes made by other apps see Missing files.
- **STA-8** “Statistics” below “About ReMarkor” on the Others page opens the diagram (STA-11 to STA-17).
- **STA-9** A tool counts only by how much longer (“pasted”) or shorter (“removed”) it makes the text, so moving, indenting or changing case adds nothing.
- **STA-10** “Save a copy” and “Restore from a copy” use a file of their own, not the settings backup. Restoring asks: replace, or combine (the higher number per day and file wins). A copy with a date which is not a real one is refused.

- **STA-11** The diagram has seven bars, a day or a week (Monday to Sunday) each, with arrows to earlier ones. Tapping a bar lists its files below. “Totals” instead shows one lying bar per file or category.
- **STA-12** It shows time or typed characters, by file or by category. By file, if there are more than six, the smaller ones are “Other” (not in totals).
- **STA-13** A file can have one category and an own color. Categories can be added, renamed, colored and deleted. A file’s own color goes before its category’s, also by category, where such a file is a part of its own next to its category.
- **STA-14** Without a chosen color, files and categories get colors around the accent color: the hue moves by 40° at most, brightness and saturation change. Files get theirs in the order they first appeared among the shown days.
- **STA-15** Files open for less than the minimum (1 minute, can be changed) on a day are hidden from the list and the diagram. Their numbers are kept.
- **STA-16** A file row shows edit and view time, the change in characters and the typed characters. Tapping it shows typed, pasted and removed characters and the path, with category and color below.
- **STA-17** Categories and colors are part of the statistics copy, follow renamed and moved files and stay when statistics are deleted.
- **STA-18** The “Diagram” row opens one dialog for what is shown, the bars (per day, per week, totals), the days (all history or a custom range) and the average line.
- **STA-19** The average line is off, or the average of the shown period, this month or all time, per day or per week. Only days with a file open for the minimum count. Not in the totals view.
- **STA-20** A file’s category is written after its name, in the list and the totals. Above the files, the same numbers are added up per category, if any listed file has one. Tapping a category edits it.
- **STA-21** The name is “My statistics”. At the top of its settings page it says what is counted: file names and numbers only, never the text, nothing sent anywhere.
- **STA-22** A row below Categories, “Achievements”, opens a list of the unlocked ones with emoji, name, how and the day it was noticed. Below it: none yet, more to collect, or all collected. Locked ones are not shown. All builds: 🐙 Cutesy (the hidden icons are unlocked). Test app only, to try things with: 50 typed characters, and a new file with “test” in its name from the new file dialog. Kept with the statistics, also in saved copies. “Delete statistics” locks only the test ones again.
- **STA-23** Opening My statistics after something new was unlocked shows it in a dialog by itself, once, with a way to the full list.

## 26. Missing files

- **MIS-1** Settings > ReMarkor > Missing files (after Statistics) lists files which are no longer at their path and have statistics, a favorite mark, or their own background or font size, and pictures used in background sets.
- **MIS-2** Not listed: files in the Trash, files deleted in ReMarkor, and those answered with “Don’t ask again”. Nothing remembered is deleted by this. A file which exists again, or is opened again, can be listed again. Changing favorites does not drop missing ones.
- **MIS-3** Tapping one offers files of the same name in the notebook (up to 5), choosing any file (or a folder, if the name has no extension), or “Don’t ask again”.
- **MIS-4** The chosen file takes over statistics, favorite mark, bookmark and the settings of the old one (cursor position, background, format, font sizes and the like).
- **MIS-5** If other missing files of the same folder are in the new folder under their names, it asks whether to move them too.
- **MIS-6** Renaming or moving in ReMarkor does the same by itself.
- **MIS-7** A moved background picture is updated in every set which uses it.
