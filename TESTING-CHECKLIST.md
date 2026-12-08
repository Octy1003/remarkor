# Manual test checklist

For things the automatic tests cannot see. Run through it after bigger changes and after syncing with upstream.
Tick the boxes on a copy of this file, or just walk through it.

Test on at least: **dark mode and light mode**, and once with **Material You on** (Android 12 or newer).

## First start (fresh install or "clear data")

- [ ] The onboarding opens before anything else, with logo and feature list
- [ ] Back goes one step back, and closes the app on the first page
- [ ] The vibe-code notice is white in dark mode and dark in light mode
- [ ] Choose a settings file (.json): it shows up on the page and the notes folder from the file is suggested
- [ ] Choose a notes folder: the page shows the chosen path
- [ ] "Take the tour" opens the ReMarkor tour: one scrolling page, nine parts, screenshots not stretched or cut off. Back returns to the last step and the setup is not ended
- [ ] Others tab > About ReMarkor > "ReMarkor tour" opens the same page and Back returns. Titles are readable in light, dark and AMOLED black; texts show in Hungarian and Romanian too
- [ ] Start: the app opens on the main screen, with no changelog popup
- [ ] Updating an existing install: the ReMarkor changelog pops up once, readable in light and dark, and not again after the next test build
- [ ] Notes folder, quick note and to-do files exist in the chosen folder
- [ ] Rotating the phone during onboarding keeps the page and the choices

## Main screen

- [ ] Fresh install: the selected tab has a pill, with the "Open" animation
- [ ] Bottom bar: the selected tab has a circle, switching tabs slides or fades it as set in settings
- [ ] With tab titles on there is no circle. Without titles the bar is tall enough that the circle and the pill do not touch its edges
- [ ] "Use a circle instead of a pill" off (default): the indicator is a wide pill, in all four animation modes (off, fade, open, slide). On: it is a circle
- [ ] "+" button: dialog shows Cancel, Folder, File together on the right. Switch off "Intuitive file/folder creation buttons" (Small quality of life options): Folder is on the left and File says OK again
- [ ] Share something into ReMarkor, create a new file: there is no Folder button
- [ ] Flat bars on/off: both look right and the text and icons can be read
- [ ] Header shadow off (Small quality of life options): no shadow under the top bar, the bottom bar and the editor toolbar
- [ ] Popup menus (three dots) have visible icons
- [ ] Quick access: a bookmark button in the highlight color sits above "+", only on the Notebook tab. With the switch off in settings it is gone and the Bookmark menu entries too, and the bookmarks are back when it is turned on again
- [ ] Bookmark a file and a folder from the file browser menu (select, three dots) and a file from the editor menu. The list shows them in that order, drag the handle to reorder (the order stays after closing), hold a row to remove
- [ ] A bookmarked file that was deleted or moved is dimmed and says Not found, tapping it does not crash. A folder opens in the Notebook tab, a file in the editor
- [ ] "Recently opened" lists as many files as set (Off hides it). Holding the button opens the last opened file, or the list if that setting is off
- [ ] Status bar icons (clock, battery) are dark on light bars and light on dark bars, on every screen
- [ ] The pill is about 3:2 (wider than high, not twice). The fade animation is slow enough to tell apart from "off"

## Settings

- [ ] Color preset: each entry changes the colors, then the settings screen stays open on the same page, scrolled to the same place
- [ ] Color pickers (accent, secondary, syntax): the app refreshes after picking, without a manual restart
- [ ] Changing a color or theme inside a nested settings screen does not crash; the app returns to the same screen (a brief flash of the parent screen is accepted)
- [ ] Open a nested settings screen, switch to another app and back, change a color: the same screen is open afterwards. Back still goes to the parent screen
- [ ] Settings backup file is named BACKUP_remarkor_...
- [ ] "Fully offline": a note with an online image shows the image with the switch off, and not with it on (open the note again after changing it)
- [ ] Hand-picked accent and secondary colors apply
- [ ] Material You on: presets, color pickers and both syntax color entries are greyed out
- [ ] Material You off, "separate syntax color" off: its color picker is greyed out
- [ ] ReMarkor settings: the Color list holds only color choices, and the Visuals list (AMOLED, app icon, additional visibility, bottom bar animation and circle, syntax in View mode) comes right after it, and "Small quality of life options" (header shadow, heading underlines, intuitive new file buttons, no automatic date) is the last list on the ReMarkor screen. Turning "additional visibility" off still greys out the animation and circle entries
- [ ] AMOLED black: pure black in dark mode, also in View mode
- [ ] App icon dialog before unlocking: Dark, Light, Monochrome dark and Monochrome light are listed (Blueprint too on a test build), without scrolling. The monochrome ones need no unlocking and look right in a round and a square launcher
- [ ] Android 13 or newer, themed icons on: the icon shows the Re and the pencil in the wallpaper colors, whichever app icon is chosen
- [ ] App icon dialog: pick Light, then Dark. The launcher shows the new icon (can take a few seconds)
- [ ] Hold the App icon entry for 1.5 seconds: hidden icons and looks appear
- [ ] "Add custom file widget" opens the pin dialog (or explains how to add it by hand)

## Editor and viewer

- [ ] Markdown editor: headings, links, lists and quotes use the theme colors
- [ ] Markdown view mode: headings are colored, no underline under headings unless turned on
- [ ] Search in a note: matches are highlighted and the search panel matches the editor background
- [ ] Search in view mode, light mode: the search icon, close icon and typed text are dark
- [ ] Zen mode: the header hides, a hint shows, back shows the header again
- [ ] Zen mode, then rotate the phone: it stays on
- [ ] Zen mode in the main screen, then switch tab: it ends
- [ ] To-do.txt: a new line has no date by default, and gets today's date when the setting is on
- [ ] Editor toolbar: Markdown and To-do toolbars are shown by default ("show toolbar" on in the tool order screen), in Markor's own order
- [ ] Editor toolbar color matches the top and bottom bars (flat and colored bars, light and dark), and the icons can be read
- [ ] Editor menu "Toolbar" (wrench): the list has Toolbar off, Own toolbar of the file type, and the presets. Off hides the toolbar in every file type and is kept after reopening a file
- [ ] Settings > ReMarkor > Toolbar presets: "Edit presets" opens on the Default preset. Toggle and drag tools, go back, reopen: it is kept
- [ ] Presets: new (empty, or a copy of the open one with the checkbox), rename, delete (the last one cannot be deleted), choose
- [ ] Choosing "Own toolbar of the file type" shows that file type's own toolbar, a preset shows the preset. The toolbar appears even for a file type with "show toolbar" off
- [ ] The preset editor lists every tool once (Bold, Italic, Headings ... appear one time, not once per file type)
- [ ] A preset only shows the tools the file type has (Markdown tools do not show in plain text), and a tool like Bold appears in each file type that has it, in the preset's place
- [ ] Turning a tool off in a preset turns it off in every file type
- [ ] "Remember preset for each file type" off: the choice applies to all file types. On: each file type keeps its own
- [ ] "Use presets for" off for a file type: it uses its own toolbar and the editor menu has no preset entry
- [ ] Main switch off: no Toolbar entry at all in the editor menu, every file type has exactly its old toolbar, even if the toolbar was set to off before. Per-file-type settings are unchanged after using presets

## File browser

- [ ] Favourite folders show the accent circle
- [ ] The file and folder selector dialog header has readable text on colored bars

## Widget

- [ ] Adding it asks for a file, and the file name can be shown or hidden
- [ ] Adding it and pressing Cancel (in the picker, with Back, or in the options dialog) leaves a widget saying to choose a file. Tapping it opens the picker again
- [ ] Editing a widget which shows a file (long press, reconfigure): the file picker has "Use current file" at the bottom, looking like Cancel. It opens the file name switch for that file. A new widget has no such button
- [ ] Markdown: headings, bold, italic, links, lists with checkboxes, code blocks and rules look right
- [ ] Markdown view mode: checked/unchecked checkboxes use the accent color (not red) in dark, AMOLED and light themes, with different accent colors
- [ ] To-do.txt: dates are hidden, done tasks are struck through, projects and contexts are colored
- [ ] A long file only shows the first part and the widget stays smooth
- [ ] Settings: line limit and character limit (500 lines or 10000 characters by default). A huge one-line file (JSONL) shows only its start and does not break the widget. Changing a limit updates the widget
- [ ] Tapping a line opens the file at that line
- [ ] After a file is moved or deleted, the widget asks to choose a file again

## Toolbar presets: list, order, palettes, folder path, window names

- [ ] Menu > Manage presets: drag to reorder, switch a preset off. Off presets disappear from the editor's Toolbar picker; on again brings them back. A selected preset that is switched off acts as "Off"
- [ ] Menu > Take order from file types: the tool order and switches match your file types' own toolbar settings; leaving and returning keeps it
- [ ] A fresh install has four presets (Default, Formatting and Links, Editing and Shortcuts, Power User) with the shared tool order. Menu > Add the default presets re-adds deleted ones
- [ ] Fresh install, preset editor never opened: the editor menu "Toolbar" list already has the four presets
- [ ] The default preset names follow the app language, also after changing it; renamed presets keep their name
- [ ] Settings > ReMarkor > Features > "Copy folder path": on by default, shows "Copy path" in the folder menu. Off hides the entry. Widget is its own submenu with the add button and limits
- [ ] Dragging tools in a preset and reopening it keeps the order, in the editor toolbar too
- [ ] Color preset: saving current colors under a name adds it to the list; holding any palette offers delete, except the last one left. "Restore default palettes" brings the built-in ones back
- [ ] Blueprint: accent 64f0e2, secondary 2c4a5c, syntax 06ac7c (check light mode readability too)
- [ ] Fresh install (or clear data): a test build starts in Blueprint with its syntax color, a release build in Pastel green with no separate syntax color. An install that already has colors keeps them
- [ ] "Separate syntax color" on without ever picking one: highlighting uses the accent, not orange, also after opening the settings screen again. Switching from the Markor palette to another leaves no orange
- [ ] After unlocking hidden icons the Cutesy palette appears (main ff1493, secondary 390769)
- [ ] Settings > ReMarkor > Visuals contains the AMOLED switch and the App icon selector
- [ ] Folder menu (or nothing selected) > Copy path (the default): the path of that folder is in the clipboard, a toast says so. For a folder with spaces or brackets in its name, `cd ` plus a paste works in Termux
- [ ] Fresh install (or Quick access settings never changed): recently opened files shows 3
- [ ] Separate windows on: the recents entry of an open file shows its file name, the main window still says ReMarkor

## View mode selection and missing Quick access entries

- [ ] View mode: selected text is highlighted in the same color as in the editor, in light and dark
- [ ] Rename a bookmarked file outside the app: its Quick access row says "Not found, tap to find it". Tapping lists similar files (best match first, searchable); picking one swaps the bookmark in place, same position. Holding the row still removes it
- [ ] The same on a missing recent file opens the picked file; a missing folder lists folders

## Windows and read-only window

- [ ] "Open each file in a new window" on: open a file, go back to the file browser (or split screen) and open the same file again. The existing window comes forward, no second one appears. Opening it with a line number (search result, bookmark) jumps to that line
- [ ] Close that window with Back and open the file again: a new window opens. After rotating the phone the file is still found, not opened twice
- [ ] Rotate the phone in a read-only window showing the raw syntax view (and in one showing the rendered page): it stays in the same view
- [ ] Different files still get their own windows. With the setting off nothing changed
- [ ] Editor menu > Tools > Open read-only window: a new window opens (next to the current one in split screen) in view mode, the title says "(read-only)" and the recents entry has that name too. A hint shows once
- [ ] In the read-only window the Edit button is greyed out and does nothing. Swiping to change mode, search, undo and Save are not available. Ticking a Markdown checkbox in view mode does nothing
- [ ] Type something in the normal window: the read-only window shows the change after Reload or when it comes back to the front. Leaving the read-only window never changes the file, nor the remembered view mode or cursor position of the normal window
- [ ] Opening the read-only window twice brings the first one forward. A normal window and a read-only window of the same file can both be open
- [ ] A normal window and a read-only window of the same file side by side in split screen, then open the main screen and open that file from there: both windows come back (the pair), not the normal window next to the main screen. (Android decides how split screen is rearranged, check on the real device)
- [ ] Read-only window: there is no pencil, a "code" button instead. It shows the raw text with its syntax highlighting, the text can be selected and copied (formatting characters included) but no keyboard appears and nothing can be typed or pasted. No undo/redo/save/search/format entries, no formatting toolbar. The eye button goes back to the rendered page
- [ ] Read-only window: a refresh button, always visible in the header, loads the file again (after changes made in the normal window)
- [ ] Read-only window, raw syntax view: Search works (find, next/previous, result count), but there is no replace toggle, replace field or replace buttons, also not after picking something from the search history
- [ ] Normal and read-only window of a file are both open (no matter where they are on screen). Open that file from the main screen or another window: nothing opens or moves, a toast says it is already open in two windows. The "Open read-only window" entry inside the normal window still brings its read-only window to the front
- [ ] Only one window of a file is open and it is visible in split screen: opening the file again gives a toast, nothing moves. If it is not visible it comes to the front
- [ ] Settings > ReMarkor > Features > "Write/Read-Only marker visibility": Off = no icons. "Read-only window only" = the read-only window has a text-cursor icon before the title. "Both windows" (default) = the read-only window has the text-cursor icon, the normal window a pencil-in-circle icon, but only while that file has a read-only window open: it appears when the read-only window opens and goes away when it is closed. Other files' windows are not affected. The icons are in the accent color (or the header text color if the accent can not be read on the header), vertically centered with the title. The file name stays the same size and style in both windows, before and after the window opening animation, in the top and in the bottom half of split screen. Recent apps show "rw" / "r-" before the name
- [ ] Same setting, "Text marker: rw / r-": no icons; the title starts with a smaller, accent-colored "r-" in the read-only window, and "rw" in the normal window only while that file has a read-only window open. It goes away when the read-only window closes
- [ ] Read-only window header order: refresh comes before the eye / code button
- [ ] View-mode search (also in normal windows): matches look like in the editor's search (the same colors and square corners, the text keeps its color, the active match stronger) in dark and light mode. Next/previous/Enter go through them and scroll to them, the counter (e.g. 2/7) is right. Clearing the text or closing the search removes the marks. Matches over formatting (half bold word) are found too. Checkboxes and links on the page still work after a search
- [ ] The entry is not shown inside a read-only window, nor for Quick note and To-do on the main screen
- [ ] A read-only window opens in the raw text view (not the rendered page) for every file type; the menu still switches to the rendered view and back

## Others tab

- [ ] The tab has five entries: ReMarkor (icon, package, version), Licenses, Settings, About Markor, About ReMarkor
- [ ] Version reads like 2026.10.0-R1.0 (test builds add the build time)
- [ ] ReMarkor opens the build information; Copy puts it in the clipboard; the ReMarkor changelog opens and is readable in light and dark
- [ ] Licenses: the Markor license, ReMarkor notice and open source licenses all open
- [ ] About Markor: every link and dialog works, the project team only lists Gregor, base build information and the Markor changelog open
- [ ] About ReMarkor: the whole description is visible, the developer and GitHub entries open the browser
- [ ] Every sub page has a readable header and a working Back, also after rotating
- [ ] Changing the app icon or colors is reflected in the tab
- [ ] No rating popup appears after opening the app several times

## Crash reports (test builds)

- [ ] ReMarkor > Last crash report, with no report yet: "Test crash" closes the app
- [ ] Open the app again: the report dialog appears once, with version, commit, device and the error
- [ ] Copy and Share both give the whole report, and it can be opened again from Last crash report

## Search, theme button, Ultra Zen, Back, offline

- [ ] Search: "2026, .md, .txt" only finds files matching one of them, no folders; empty finds everything
- [ ] Search: files over the size limit are not searched inside (still found by name); the default is 1 MB; the fields keep their values
- [ ] Theme button (off by default): turned on, it is in the file browser and editor menus and goes Light, Dark, AMOLED, System (with a toast), Light. Screens behind follow
- [ ] "Zen mode option in the editor menu" Off / Zen / Ultra Zen: Off hides the menu entry; Ultra Zen hides both system bars, also after closing a dialog; leaving brings them back. An earlier Zen choice is kept after updating
- [ ] The search progress message has the menu background and is readable in light, dark and AMOLED
- [ ] With "Zen mode option in the editor menu" on Ultra Zen, the menu entry says "Ultra Zen"
- [ ] With files selected, Back ends the selection and does not leave the app or folder
- [ ] Crash report dialog is wide; Cancel, Share, Copy are on the right in that order, Share and Copy highlighted
- [ ] Search shows files checked / all files and matches so far, with a bar that fills up; the Cancel button is readable and works
- [ ] View mode search: the counter and arrows are readable in light and dark
- [ ] Long press a link in view mode: a small dialog with the address, Cancel and Copy
- [ ] Ultra Zen leaves no empty strip at the top; the keyboard does not cover the text; leaving restores the normal layout
- [ ] Window text markers are before the file name, also with a very long name

- [ ] Switching the theme repeatedly and quickly in a large folder does not crash

## Release APK (signed, minified, Default flavor)
Run the whole list above on the release APK, because minifying can break things that work in the test build. Extra points:
- [ ] The APK installs next to the test build (different app ID) and as an update over an earlier release (same key)
- [ ] Opens without a crash, default colors are the Green preset, Blueprint icon is not listed
- [ ] Hold the App icon entry for 1.5 seconds: hidden icons and looks unlock (this is created by name, so minify could break it)
- [ ] Color presets, palettes, toolbar presets, tour, Quick access, widget and the read-only window all work
- [ ] Crash report screen, Others tab and the changelog popup open
- [ ] Preview shows (Markdown, syntax highlighting, math), todo.txt and the file search work
- [ ] The version name reads 2026.10.0-R1.0

## After syncing with upstream

- [ ] The app builds and starts
- [ ] Skim every section above once
- [ ] `REMARKOR-CHANGES.md` has the new upstream commit at the top
