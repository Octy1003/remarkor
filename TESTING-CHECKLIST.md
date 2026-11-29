# Manual test checklist

For things the automatic tests cannot see. Run through it after bigger changes and after syncing with upstream.
Tick the boxes on a copy of this file, or just walk through it.

Test on at least: **dark mode and light mode**, and once with **Material You on** (Android 12 or newer).

## First start (fresh install or "clear data")

- [ ] The onboarding opens before anything else, with logo and feature list
- [ ] Back goes one step back, and closes the app on the first page
- [ ] Choose a settings file (.json): it shows up on the page and the notes folder from the file is suggested
- [ ] Choose a notes folder: the page shows the chosen path
- [ ] "Tour" opens the intro slides and returns
- [ ] Start: the app opens on the main screen, with no changelog popup
- [ ] Notes folder, quick note and to-do files exist in the chosen folder
- [ ] Rotating the phone during onboarding keeps the page and the choices

## Main screen

- [ ] Bottom bar: the selected tab has a circle, switching tabs slides or fades it as set in settings
- [ ] With tab titles on there is no circle
- [ ] Flat bars on/off: both look right and the text and icons can be read
- [ ] Header shadow off: no shadow under the top bar, the bottom bar and the editor toolbar
- [ ] Popup menus (three dots) have visible icons

## Settings

- [ ] Color preset: each entry changes the colors, then the settings screen stays open on the same page
- [ ] Hand-picked accent and secondary colors apply
- [ ] Material You on: presets, color pickers and both syntax color entries are greyed out
- [ ] Material You off, "separate syntax color" off: its color picker is greyed out
- [ ] AMOLED black: pure black in dark mode, also in View mode
- [ ] App icon dialog: pick Light, then Dark. The launcher shows the new icon (can take a few seconds)
- [ ] Hold the App icon entry for 3 seconds: hidden icons and looks appear
- [ ] "Add custom file widget" opens the pin dialog (or explains how to add it by hand)

## Editor and viewer

- [ ] Markdown editor: headings, links, lists and quotes use the theme colors
- [ ] Markdown view mode: headings are colored, no underline under headings unless turned on
- [ ] Search in a note: matches are highlighted and the search panel matches the editor background
- [ ] Zen mode: the header hides, a hint shows, back shows the header again
- [ ] Zen mode, then rotate the phone: it stays on
- [ ] Zen mode in the main screen, then switch tab: it ends
- [ ] To-do.txt: a new line gets today's date, and not when the setting is off
- [ ] Editor toolbar: Markdown and To-do toolbars start hidden, and the order is as expected when turned on

## File browser

- [ ] Favourite folders show the accent circle
- [ ] The file and folder selector dialog header has readable text on colored bars

## Widget

- [ ] Adding it asks for a file, and the file name can be shown or hidden
- [ ] Markdown: headings, bold, italic, links, lists with checkboxes, code blocks and rules look right
- [ ] To-do.txt: dates are hidden, done tasks are struck through, projects and contexts are colored
- [ ] A long file only shows the first part and the widget stays smooth
- [ ] Tapping a line opens the file at that line
- [ ] After a file is moved or deleted, the widget asks to choose a file again

## After syncing with upstream

- [ ] The app builds and starts
- [ ] Skim every section above once
- [ ] `REMARKOR-CHANGES.md` has the new upstream commit at the top
