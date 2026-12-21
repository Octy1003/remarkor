# Manual test checklist

For things the automatic tests cannot see. Run through it before a release, after bigger changes and after syncing with upstream.
Tick the boxes on a copy of this file, or just walk through it. Every feature has its own section, so you can also test one area alone.

## How to test

- **Which build:** the release APK (signed, minified, Default flavor) is what people get, so the full list is run on it. Minifying can break things that work in the test build. Items marked **(test build only)** need the test build, items marked **(release only)** need the release APK.
- **Looks:** check every look item in **light mode, dark mode and AMOLED black**, and once with **Material You on** (Android 12 or newer).
- **Devices:** at least a phone. If you can, also try split screen or a tablet for the Windows section and a round and a square launcher for the icons.
- **Fresh state:** sections marked "fresh install" need **Clear data** (Android settings > Apps > ReMarkor > Storage) or an uninstall first. Do them first, because they change the state for everything else.
- **Languages:** one run with the phone in Hungarian and one in Romanian (see the last test section).

---

## 1. Installing and first start

**Install**
- [ ] The release APK installs next to the test build (different app ID, both icons exist) **(release only)**
- [ ] The release APK installs as an update over an earlier release of itself (same key, no "conflict" message) **(release only)**
- [ ] The app opens without a crash and the version reads `2026.10.0-R1.0` (the test build adds the build time) **(release only)**

**Onboarding (fresh install)**
- [ ] The onboarding opens before anything else, with logo and feature list
- [ ] Back goes one step back, and closes the app on the first page
- [ ] The vibe-code notice is white in dark mode and dark in light mode
- [ ] Choose a settings file (.json): it shows up on the page and the notes folder from the file is suggested
- [ ] Choose a notes folder: the page shows the chosen path
- [ ] Rotating the phone during onboarding keeps the page and the choices
- [ ] "Take the tour" opens the tour, and Back returns to the last step without ending the setup (the tour itself is in section 2)
- [ ] Start: the app opens on the main screen, with no changelog popup
- [ ] Notes folder, quick note and to-do files exist in the chosen folder

**Defaults on a fresh install**
- [ ] A release build starts in Pastel green with no separate syntax color. A test build starts in Blueprint with its syntax color **(test build only)**
- [ ] The default app icon is Dark (a release build) or Blueprint (a test build)
- [ ] The bottom bar indicator is a pill with the "Open" animation
- [ ] Toolbar presets exist already: the editor's Toolbar list has the four presets without ever opening the preset editor
- [ ] Recently opened files shows 3
- [ ] Markor's own settings have ReMarkor's default config (the way you like them out of the box)
- [ ] An install that already has colors keeps them after updating

**Changelog popup**
- [ ] Updating an existing install: the ReMarkor changelog pops up once, readable in light and dark, and not again after the next build with the same version name

---

## 2. ReMarkor tour

- [ ] Onboarding > "Take the tour": one scrolling page with nine parts. Screenshots are not stretched or cut off
- [ ] The page uses the normal app background and readable text in light, dark and AMOLED mode
- [ ] A pill-shaped Continue button at the end of the page, on the right, in the accent color with readable text. It returns to where the tour was opened from (the last onboarding step, or About ReMarkor)
- [ ] Others tab > About ReMarkor > "ReMarkor tour" opens the same page, and Back returns to About ReMarkor
- [ ] Titles and texts are readable in light, dark and AMOLED black, and the screenshots fit the page on a small and a big phone
- [ ] The texts show in Hungarian and Romanian too

---

## 3. Colors and themes

**Presets and palettes**
- [ ] Color preset: each entry changes the colors, then the settings screen stays open on the same page, scrolled to the same place
- [ ] Saving the current colors under a name adds it to the list. Holding any palette offers delete, except the last one left. "Restore default palettes" brings the built-in ones back
- [ ] Vivid blue: accent 09a0e0, secondary 133f57, syntax 286de0. Cherry: accent e00060, secondary 421a1a, syntax 249938. Both are listed after Grayscale, in the Hungarian and Romanian names too, and can be removed and restored like the others
- [ ] Blueprint: accent 64f0e2, secondary 2c4a5c, syntax 06ac7c. Check light mode readability too (the Blueprint palette is listed in test builds, or after unlocking)
- [ ] After unlocking hidden icons and looks (see section 5) the Cutesy palette appears (main ff1493, secondary 390769)
- [ ] Switching from the Markor palette to another leaves no orange anywhere

**Color pickers**
- [ ] Hand-picked accent and secondary colors apply
- [ ] The app refreshes after picking a color, without a manual restart
- [ ] Changing a color or theme inside a nested settings screen does not crash. The app returns to the same screen (a brief flash of the parent screen is accepted)
- [ ] Open a nested settings screen, switch to another app and back, change a color: the same screen is open afterwards, and Back still goes to the parent screen
- [ ] Custom colors work across the whole app on Android 11 or newer

**Syntax color**
- [ ] "Separate syntax color" on, without ever picking one: highlighting uses the accent, not orange, also after opening the settings screen again
- [ ] "Separate syntax color" off: its color picker is greyed out
- [ ] Syntax highlighting in View mode is on by default and can be turned off

**Material You**
- [ ] Material You on: presets, color pickers and both syntax color entries are greyed out
- [ ] Material You off again: they work again and the colors are back

**Light, dark, AMOLED**
- [ ] AMOLED black is its own switch: pure black in dark mode, also in View mode
- [ ] AMOLED works while the app follows the system theme (system dark = black, system light = light)
- [ ] Popup menus are dark gray even with AMOLED on, not black

**Theme button**
- [ ] Off by default. Turned on, it is in the file browser and editor menus and goes Light, Dark, AMOLED, System (with a toast), Light. The screens behind follow
- [ ] Switching the theme repeatedly and quickly in a large folder does not crash

---

## 4. Bars, menus and other looks

**Bottom bar and indicator**
- [ ] The selected tab has a pill (default). Switching tabs animates it as set in settings: off, fade, open, slide. The fade is slow enough to tell apart from "off"
- [ ] "Use a circle instead of a pill" off (default): a wide pill, about 3:2, in all four animation modes. On: a circle
- [ ] With tab titles on there is no indicator. Without titles the bar is tall enough that the pill and the circle do not touch its edges
- [ ] "Additional visibility" off: the animation and circle entries are greyed out. On: the extra backgrounds show. The favourites circle follows this setting

**Top and bottom bars**
- [ ] Flat bars on and off: both look right, and text and icons can be read, also in light mode
- [ ] Status bar icons (clock, battery) are dark on light bars and light on dark bars, on every screen
- [ ] The bar shadow is off by default. Turned on in Small quality of life options, there is a shadow under the top bar, the bottom bar and the editor toolbar
- [ ] The editor toolbar color matches the top and bottom bars (flat and colored, light and dark), and the icons can be read

**Menus and dialogs**
- [ ] Popup menus (three dots, long press) have visible icons and the ReMarkor menu color
- [ ] The file and folder selector dialog header has readable text on colored bars
- [ ] The crash report dialog and the search progress message have the menu background and are readable in light, dark and AMOLED

**Headings (View mode)**
- [ ] Links in View mode are in the syntax color, in every theme (light, dark, AMOLED) when "Links use the syntax color" is on (the default), also visited ones, and keep the normal link color when it is off
- [ ] H1 and H2 have no underline by default and get one when the setting is on. Headings are colored in the accent color

---

## 5. App icons

- [ ] App icon dialog before unlocking: Dark, Light, Monochrome dark and Monochrome light are listed, without scrolling (and Blueprint on a test build). The monochrome ones need no unlocking
- [ ] Pick Light, then Dark, then Monochrome dark, then Monochrome light. The launcher shows the new icon each time (it can take a few seconds) and only one ReMarkor icon exists at a time
- [ ] The icons look right in a round and a square launcher: nothing important is clipped at the edges
- [ ] Android 13 or newer, themed icons on: the icon shows the Re and the pencil in the wallpaper colors, whichever app icon is chosen
- [ ] The icon in the Others tab follows the chosen icon
- [ ] Hold the App icon entry for 1.5 seconds: hidden icons and looks appear (the release build creates this entry by name, so minify could break it) **(release only)**
- [ ] The hidden icons all show and work, and Blueprint is not listed on a release build **(release only)**

---

## 6. Settings screen

**Structure**
- [ ] The ReMarkor settings are organized in this order: the Color list holds only color choices. The Visuals list (AMOLED, app icon, additional visibility, bottom bar animation and circle, syntax in View mode) comes right after it. Then the Features list (Quick access, toolbar presets, copy folder path, window markers, zen mode, theme button, fully offline, widget and the other ReMarkor features). "Small quality of life options" (header shadow, heading underlines, intuitive new file buttons, no automatic date, links use the syntax color, keep place when rotating) is the last list
- [ ] The original Markor settings are untouched

**Behavior**
- [ ] "Add custom file widget" opens the pin dialog (or explains how to add it by hand)
- [ ] Every switch in Small quality of life options does what it says and keeps its value after restarting the app
- [ ] The settings backup file is named BACKUP_remarkor_...
- [ ] Restoring a backup brings back the ReMarkor settings too (colors, presets, bookmarks if they are part of it)

---

## 7. Main screen and new file dialog

**New file dialog**
- [ ] "+" button: the dialog shows Cancel, Folder, File together on the right
- [ ] "Intuitive file/folder creation buttons" off: Folder is on the left and File says OK again

**Main screen**
- [ ] The Quick note and To-do tabs work as before (type, save, reopen)
- [ ] The tabs and the bottom bar look right after rotating the phone. The screen is not remade on rotation, so also check each tab (Files, To-Do, More) in landscape and back, the file list, the Quick access button and the keyboard

---

## 8. Quick access (bookmarks and recents)

**The button**
- [ ] A bookmark button in the highlight color sits above "+", only on the Notebook tab
- [ ] With the switch off in settings, the button and the Bookmark menu entries are gone, and the bookmarks are back when it is turned on again

**Bookmarks**
- [ ] Bookmark a file and a folder from the file browser menu (select, three dots) and a file from the editor menu. The list shows them in that order
- [ ] Drag the handle to reorder: the order stays after closing the list. Hold a row to remove it
- [ ] A folder opens in the Notebook tab, a file in the editor

**Recents**
- [ ] "Recently opened" lists as many files as set (Off hides it)
- [ ] Holding the button opens the last opened file when "Long press opens the last file" is on, and the list when it is off
- [ ] The Quick access dialog is wide by default, also with only short file names (not as wide as the longest name). Long names are cut in the middle, and it fits on a small phone and in landscape

**Missing files**
- [ ] A bookmarked file that was deleted or moved is dimmed and says "Not found". Tapping it does not crash, also when the phone is rotated during the search
- [ ] Rename a bookmarked file outside the app: its row says "Not found, tap to find it". Tapping lists similar files (best match first, searchable). Picking one swaps the bookmark in place, same position. Holding the row still removes it
- [ ] The same on a missing recent file opens the picked file. A missing folder lists folders

---

## 9. File browser

- [ ] Favourite folders show the accent circle (and only with "additional visibility" on)
- [ ] With files selected, Back ends the selection and does not leave the app or the folder
- [ ] Copy folder path: the folder menu (or nothing selected) has "Copy path". The path of that folder is in the clipboard and a toast says so
- [ ] A folder with spaces or brackets in its name: `cd ` plus a paste works in Termux
- [ ] "Copy folder path" off in Settings > ReMarkor > Features hides the entry

---

## 10. Editor

**Looks**
- [ ] Markdown editor: headings, links, lists and quotes use the theme colors
- [ ] Search in a note: matches are highlighted and the search panel matches the editor background
- [ ] Search in light mode: the search icon, close icon and typed text are dark

**Zen modes**
- [ ] "Zen mode option in the editor menu" Off / Zen / Ultra Zen: Off hides the menu entry. The entry says "Ultra Zen" when that is chosen. An earlier Zen choice is kept after updating
- [ ] Zen mode: the header hides, a hint shows, back shows the header again
- [ ] Zen mode, then rotate the phone: it stays on
- [ ] Zen mode on the main screen, then switch tab: it ends
- [ ] Ultra Zen hides both system bars, also after closing a dialog. It leaves no empty strip at the top and the keyboard does not cover the text. Leaving brings the normal layout back

**To-do.txt**
- [ ] A new line has no date by default, and gets today's date when the "automatic date" setting is on
- [ ] Projects and contexts are colored, done tasks are struck through

---

## 11. Toolbar presets

**In the editor**
- [ ] On a fresh install every file type's own toolbar settings (shown or hidden, tool order, tool switches) are Markor's defaults. ReMarkor's own order only exists in the presets
- [ ] Editor menu "Toolbar" (wrench): the list has Toolbar off, Own toolbar of the file type, and the presets
- [ ] Off hides the toolbar in every file type and is kept after reopening a file
- [ ] Choosing "Own toolbar of the file type" shows that file type's own toolbar. A preset shows the preset. The toolbar appears even for a file type with "show toolbar" off
- [ ] A preset only shows the tools the file type has (Markdown tools do not show in plain text). A tool like Bold appears in each file type that has it, in the preset's place
- [ ] "Remember preset for each file type" off: the choice applies to all file types. On: each file type keeps its own
- [ ] "Use presets for" off for a file type: it uses its own toolbar and the editor menu has no preset entry

**Preset editor**
- [ ] Settings > ReMarkor > Toolbar presets: "Edit presets" opens on the Default preset. Toggle and drag tools, go back, reopen: it is kept
- [ ] The preset editor lists every tool once (Bold, Italic, Headings ... one time, not once per file type)
- [ ] Turning a tool off in a preset turns it off in every file type
- [ ] Dragging tools and reopening keeps the order, in the editor toolbar too
- [ ] New preset (every tool on in ReMarkor's own order, or a copy of the open one with the checkbox), rename, delete (the last one cannot be deleted), choose
- [ ] Rotating the phone in the preset editor keeps the same preset open (not Default), and the next switch changes that preset
- [ ] Creating a new preset switches the editor to it right away: the title shows its name and a "Now editing" message appears. Changes after that go to the new preset, and the one that was open before keeps its tools
- [ ] A new empty preset has ReMarkor's own tool order, the same as the Default preset. The "Take order from file types" menu entry still gives the file types' (Markor's) order

**Preset list**
- [ ] Menu > Manage presets: drag to reorder, switch a preset off. Off presets disappear from the editor's Toolbar picker, and on again brings them back. A selected preset that is switched off acts as "Off"
- [ ] Menu > Take order from file types: the tool order and switches match your file types' own toolbar settings, and leaving and returning keeps it
- [ ] A fresh install has four presets (Default, Formatting and Links, Editing and Shortcuts, Power User) with the shared tool order. Menu > Add the default presets re-adds deleted ones
- [ ] The default preset names follow the app language, also after changing it. Renamed presets keep their name

**Main switch**
- [ ] Main switch off: no Toolbar entry in the editor menu, and every file type has exactly its old toolbar, even if the toolbar was set to off before
- [ ] The per-file-type settings are unchanged after using presets

---

## 12. View mode (preview)

**Rendering** (also a good minify check) **(release only)**
- [ ] Markdown preview shows: headings, bold, italic, lists, tables, code blocks, links, images
- [ ] Math (KaTeX) shows, and a note with a dollar sign in a code block is not broken
- [ ] Syntax highlighting in View mode shows colors when on
- [ ] To-do.txt and other file types preview without errors

**Rotating**
- [ ] View mode of a long note: scroll to the middle, rotate the phone (both ways): the same part of the page is shown, not the top. With the setting off (Small quality of life options) it starts at the top again
- [ ] Scroll View mode to the middle, switch to the editor, rotate the phone, switch back to View mode: the same part of the page is shown
- [ ] The same, but rotate the phone twice (there and back) in the editor before switching to View mode: still the same part of the page
- [ ] The editor still keeps its place when rotated

**Selection and search**
- [ ] Selected text is highlighted in the same color as in the editor, in light and dark
- [ ] View-mode search matches look like in the editor's search (the same colors and square corners, the text keeps its color, the active match stronger) in dark and light mode
- [ ] Next/previous/Enter go through the matches and scroll to them. The counter (e.g. 2/7) is right and readable in light and dark
- [ ] Clearing the text or closing the search removes the marks. Matches over formatting (half a bold word) are found too. Checkboxes and links still work after a search

**Checkboxes and links**
- [ ] Checked and unchecked checkboxes use the accent color (not red) in dark, AMOLED and light themes, with different accent colors
- [ ] Long press a link in view mode: a small dialog with the address, Cancel and Copy (the message is at the top)

**Offline**
- [ ] "Fully offline": a note with an online image shows the image with the switch off, and not with it on (open the note again after changing it)

---

## 13. Windows and read-only window

**Opening files in windows**
- [ ] "Open each file in a new window" on: open a file, go back to the file browser (or split screen) and open the same file again. The existing window comes forward and no second one appears. Opening it with a line number (search result, bookmark) jumps to that line
- [ ] Close that window with Back and open the file again: a new window opens. After rotating the phone the file is still found, not opened twice
- [ ] Different files still get their own windows. With the setting off nothing changed
- [ ] The file's window is in split screen (with another app, with ReMarkor, or visible or not): opening the file again gives the "open in split screen" message and nothing moves, and the file list is not pulled into the split screen. Without split screen the window comes to the front

**Opening a read-only window**
- [ ] Editor menu > Tools > Open read-only window: a new window opens (next to the current one in split screen) in the raw text view. The title says "(read-only)" and the recents entry has that name too. A hint shows once
- [ ] A read-only window opens in the raw text view (not the rendered page) for every file type. The eye button switches to the rendered page and back
- [ ] Opening the read-only window twice brings the first one forward. A normal window and a read-only window of the same file can both be open
- [ ] The "Open read-only window" entry is not shown inside a read-only window, nor for Quick note and To-do on the main screen
- [ ] A normal and a read-only window of a file are both open (anywhere on screen). Open that file from the main screen or another window: nothing opens or moves, and a toast says it is already open in two windows. The entry inside the normal window still brings its read-only window to the front
- [ ] A normal and a read-only window side by side in split screen, then open the main screen and open that file from there: both windows come back (the pair). Android decides how split screen is rearranged, so check on the real device

**Inside the read-only window**
- [ ] There is no pencil, a "code" button instead. It shows the raw text with its syntax highlighting. The text can be selected and copied (formatting characters included), but no keyboard appears and nothing can be typed or pasted
- [ ] No undo/redo/save/search-and-replace/format entries and no formatting toolbar. Swiping to change mode does nothing. Ticking a Markdown checkbox in view mode does nothing
- [ ] A refresh button, always visible in the header and before the eye / code button, loads the file again
- [ ] Search works in the raw view (find, next/previous, result count), but there is no replace toggle, field or buttons, also not after picking something from the search history
- [ ] Rotate the phone in a read-only window showing the raw view (and one showing the rendered page): it stays in the same view
- [ ] Scroll the rendered page of a read-only window to the middle and press refresh: the same part of the page is shown, not the top
- [ ] Open a new read-only window (raw view) and use Share > PDF or Image right away: it works, and the window shows the rendered page afterwards. A normal window shares as before

**Staying in sync with the normal window**
- [ ] Type something in the normal window: the read-only window shows the change after Reload or when it comes back to the front
- [ ] Leaving the read-only window never changes the file, nor the remembered view mode, View mode position or cursor position of the normal window (scroll the read-only window's rendered page, close it, open the normal window in View mode: it is not moved)

**Window markers**
- [ ] Settings > ReMarkor > Features > "Write/Read-Only marker visibility" Off: no icons
- [ ] "Read-only window only": the read-only window has a text-cursor icon before the title
- [ ] "Both windows" (default): the read-only window has the text-cursor icon, and the normal window a pencil-in-circle icon, but only while that file has a read-only window open. It appears when the read-only window opens and goes away when it closes. Other files' windows are not affected
- [ ] The icons are in the accent color (or the header text color if the accent cannot be read on the header) and vertically centered with the title. The file name keeps its size and style in both windows, before and after the opening animation, in the top and the bottom half of split screen. Recent apps show "rw" / "r-" before the name
- [ ] "Text marker: rw / r-": no icons. The title starts with a smaller, accent-colored "r-" in the read-only window, and "rw" in the normal window only while that file has a read-only window open. It goes away when the read-only window closes
- [ ] The markers sit before the file name, also with a very long name
- [ ] Separate windows on: the recents entry of an open file shows its file name, and the main window still says ReMarkor

---

## 14. File search

- [ ] Search: "2026, .md, .txt" only finds files matching one of them, no folders. Empty finds everything
- [ ] Files over the size limit are not searched inside (still found by name). The default is 1 MB. The fields keep their values
- [ ] The progress message shows files checked / all files and matches so far, with a bar that fills up. It has the menu background and is readable in light, dark and AMOLED
- [ ] The Cancel button in the progress message is readable and works
- [ ] Rotate the phone with the search dialog open (the typed text and options stay), during a search (it keeps running, the progress message stays) and with the results open (the list, the filter text and the scroll position stay). Tapping a result still opens the file
- [ ] Rotate the phone with the Quick access dialog open: it stays open

---

## 15. Widget

**Adding and configuring**
- [ ] Adding it asks for a file, and the file name can be shown or hidden
- [ ] Adding it and pressing Cancel (in the picker, with Back, or in the options dialog) leaves a widget saying to choose a file. Tapping it opens the picker again
- [ ] Editing a widget which shows a file (long press, reconfigure): the file picker has "Use current file" at the bottom, looking like Cancel. It opens the file name switch for that file. A new widget has no such button
- [ ] Every widget remembers its own file and options

**Content**
- [ ] Markdown: headings, bold, italic, links, lists with checkboxes, code blocks and rules look right
- [ ] Checked and unchecked checkboxes use the muted syntax color (the widget shows them in color only when "Syntax in View mode" is on) in dark, AMOLED and light themes, with different accent colors
- [ ] To-do.txt: dates are hidden, done tasks are struck through, projects and contexts are colored, and the tasks are separated rows
- [ ] Tapping a line opens the file at that line

**Limits and safety**
- [ ] A long file only shows the first part and the widget stays smooth
- [ ] Settings: line limit and character limit (500 lines or 10000 characters by default). A huge one-line file (JSONL) shows only its start and does not break the widget. Changing a limit updates the widget
- [ ] After a file is moved or deleted, the widget asks to choose a file again

---

## 16. Others tab and About pages

- [ ] The tab has five entries: ReMarkor (icon, package, version), Licenses, Settings, About Markor, About ReMarkor
- [ ] The version reads like 2026.10.0-R1.0 (test builds add the build time)
- [ ] ReMarkor opens the build information. Copy puts it in the clipboard. The ReMarkor changelog opens and is readable in light and dark
- [ ] Licenses: the Markor license, ReMarkor notice and open source licenses all open
- [ ] About Markor: every link and dialog works, the project team only lists Gregor, and the base build information and the Markor changelog open
- [ ] About ReMarkor: the whole description is visible (the fork specifics too), the developer and GitHub entries open the browser, and the tour entry opens the tour
- [ ] Every sub page has a readable header and a working Back, also after rotating
- [ ] Changing the app icon or colors is reflected in the tab
- [ ] No rating popup appears after opening the app several times

---

## 17. Crash reports

- [ ] ReMarkor > Last crash report, with no report yet: "Test crash" closes the app
- [ ] Open the app again: the report dialog appears once, with version, commit, device and the error
- [ ] The dialog is wide. Cancel, Share, Copy are on the right in that order, with Share and Copy highlighted
- [ ] Copy and Share both give the whole report, and it can be opened again from Last crash report

---

## 18. Translations

- [ ] Phone in **Hungarian**: the ReMarkor settings, the tour, the About ReMarkor page, the icon names (including the monochrome ones), the new file dialog and the Toolbar menu are Hungarian. Nothing is cut off or overlapping, and there are no raw string names
- [ ] Phone in **Romanian**: the same list is Romanian
- [ ] Another language (for example German): the ReMarkor texts fall back to English and nothing crashes
- [ ] Changing the phone language while the app is open: the app picks it up when reopened

---

## 19. Markor basics still work

A short smoke test, to be sure the original app is untouched.
- [ ] Create a note, edit it, save it, reopen it
- [ ] Create a folder, rename a file, move and delete a file (with the trash/confirmation as set)
- [ ] Undo and redo in the editor
- [ ] Quick note and To-do on the main screen keep their text
- [ ] Share text into ReMarkor from another app, and create a new file from it
- [ ] An encrypted note can be created and opened, if you use that **(release only)**

---

## 20. After syncing with upstream

- [ ] The app builds and starts
- [ ] Skim every section above once
- [ ] `REMARKOR-CHANGES.md` has the new upstream commit at the top
