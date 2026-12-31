# ReMarkor
<img src="/app/src/main/ic_launcher-web.png" align="left" width="128" hspace="10" vspace="10">
<b>A personal project based on <a href="https://github.com/gsantner/markor">Markor</a>, not affiliated with the original.</b>
<br/>It's ReMarkor as in reply and remark.<br/><br/>
<br clear="left"/>

> [!CAUTION]
> This fork is vibe-coded, so use it at your own risk and back up your notes. The changes are mostly cosmetic, plus a few quality-of-life features.

**For the Markor developers:** I've been using Markor for more than a year and I absolutely love it!! I spend a lot of time in it and have features I've wanted for a long time. I didn't want to submit code I don't fully understand to the main project, but if you see something here you'd like to implement, I'd love that!

**[Download the latest release](https://github.com/Octy1003/remarkor/releases/latest)** (an APK for Android). Found a bug? [Report it here](https://github.com/Octy1003/remarkor/issues/new/choose).

## Screenshots

<p align="center">
  <img src="screenshots/onboarding.webp" width="150" alt="First start">
  <img src="screenshots/settings-features.webp" width="150" alt="ReMarkor features settings">
  <img src="app/src/main/res/drawable-nodpi/remarkor_tour_folder.webp" width="150" alt="Files tab">
  <img src="app/src/main/res/drawable-nodpi/remarkor_tour_quick.webp" width="150" alt="Quick access">
  <img src="app/src/main/res/drawable-nodpi/remarkor_tour_search.webp" width="150" alt="Search">
  <img src="app/src/main/res/drawable-nodpi/remarkor_tour_zen.webp" width="150" alt="Zen mode">
  <img src="app/src/main/res/drawable-nodpi/remarkor_tour_colors.webp" width="150" alt="Colors">
  <img src="app/src/main/res/drawable-nodpi/remarkor_tour_toolbar.webp" width="150" alt="Toolbar presets">
  <img src="app/src/main/res/drawable-nodpi/remarkor_tour_readonly.webp" width="150" alt="Read-only window">
  <img src="app/src/main/res/drawable-nodpi/remarkor_tour_widget.webp" width="150" alt="File widget">
</p>

## ReMarkor Features

Everything added here lives in its own **ReMarkor** settings menu. The original Markor settings are left as they were.

### New Features
- **Setup screens:** import your settings and choose your notes folder before any files are created.
- **ReMarkor tour:** a scrolling tour of the new features with screenshots. It is offered at the end of the setup and can be opened any time from About ReMarkor.
- **Color selector:** use the Material You, or choose your own accent, secondary and syntax colors (with a second syntax color for the light theme). You can pick pre-made palettes or save your own. (Custom colors across the app need Android 11 or newer.)
- **Syntax highlighting in View mode:** optional setting, on by default.
- **Additional visibility:** adds a background to certain UI elements, can be turned off.
- **Bottom bar animation:** the circle behind the selected icon can slide, fade in, open or just appear. The default is a pill, and a switch turns it into a circle.
- **App icon selector:** Dark by default, Light, Monochrome dark and Monochrome light are available, and more can be unlocked. The icon also has a themed (monochrome) version for Android 13 or newer.
- **Custom file widget:** shows any text file you pick, and every widget remembers its own. The file name is optional, and to-do lists get separated rows. It reads only the start of a file, up to a changeable line limit or a character limit, so a huge file cannot break it.
- **Zen mode:** hides the header in any editor. Press back (or Esc) to bring it back, F11 switches it on a physical keyboard. Ultra Zen hides the system bars and fills the whole screen with the editor. The menu option can be turned off.
- **Quick access:** a bookmark button above the + button opens your bookmarked files and folders (drag to reorder, hold to remove) and your recently opened files. Bookmark from a file or folder's menu, or from the editor menu. If a bookmarked or recent file was moved or renamed, the app helps you find it again. Holding the button opens the file you opened last. A switch hides the whole thing and keeps your bookmarks.
- **Improved search:** search only in the selected files and folders, in files under a certain size, or in files that have a given extension or regex in their name. A progress bar is shown at the bottom of the screen during search.
- **Toolbar presets:** save several editor toolbar layouts and pick one from the editor's Toolbar menu, with a choice to turn the toolbar off or keep each file type's own. Four presets come ready to use (Default, Formatting and links, Editing and shortcuts, Power user). Presets keep the order of the tools too, can be reordered and switched off in the list of presets, and can take their order from your file types' toolbar settings. Presets can be used for some file types and not others, or remembered per file type. A main switch turns the whole thing off and restores the original toolbar behavior. The settings of each file type are never changed.
- **Read-only windows:** open a new read-only window next to a read-write window to copy parts of the file to another place, or to preview changes easily. Switch between the syntax and the View mode in the read-only window. Different header markers can be chosen for the windows to differentiate them: icon only on the read-only window, icons on both, `rw` and `r-`.
- **Markers:** mark places in a long text, then copy, save, search, select or delete what is between two of them, or paste a file after one. Markdown headers work the same way, and the marker format can be changed.
- **Trash:** deleted files and folders can be restored or deleted for good. It can be switched off.
- **Backgrounds:** your own pictures behind the editor, optionally in View mode and behind the bars, with a choice per file. Off by default.
- **My statistics:** a diagram of time or typing per file or category. Only file names and numbers are saved, never what you write, and they stay on your phone: not telemetry, not a keylogger. It has its own backup file and can be switched off.
- **Missing files:** point ReMarkor to files that another app renamed or moved.
- **Copy folder path:** a folder's menu (or the open folder's) copies its path, ready to use in a terminal. It can be switched off in the settings.
- **Easter eggs:** there *could* be some...
- **Fully offline:** a switch that stops the preview from loading anything from the internet. (This option is for edge case use. If you want to prevent the app from using the internet you should change the apps permission in the Android settings!)
- **Hungarian and Romanian translations** of the newer additions.

### QoL Improvements
- **Small changes:**
  - Popup menus (three-dot, long-press and sort menus) are dark gray in dark mode, even with AMOLED black on.
  - The toolbar and the bars use the chosen colors, and text and icons on them stay readable.
  - Long-pressing a link in View mode opens a small dialog.
  - Folders open without the rows sliding into place.
  - Bookmarks, favorites and file settings follow files renamed or moved in ReMarkor.
  - Back ends a file selection.
- **Default config:** The project aims to give Markor a modern look and additional useful features. This is complemented by a default config of the original Markor settings.
- **AMOLED black:** a switch separate from the Markor theme selector, so the app can follow the system theme and have its dark theme AMOLED black.
- **Theme switcher in the overflow menu:** optional entry in the file browser and editor menu that cycles between light, dark, black and system.
- **Improved multi-windows:** if a file is already open in the editor instead of opening another read-write window the existing one will be put in the foreground. A window that is in split screen is left where it is and a message says so.
- **No bar shadows** by default (they can be turned back on).
- **To-Do:** the date added to new lines can be turned off, and it is off by default.
- **H1 and H2 underlines** in View mode can be switched on or off (off by default), in the ReMarkor menu.
- **Keep the place when rotating:** View mode stays at the same place in the page when the phone is rotated (on by default).
- **Links in the syntax color:** an option to show links in View mode in the syntax highlight color (on by default).
- **New file/folder creation dialog:** the buttons read Cancel, Folder and File together on the right, so a folder is harder to create as a file by accident. The old layout is one switch away.
- **Improved More tab:** entries are organized into submenus (Licenses, About Markor, About ReMarkor). The last crash report can be copied from the app.

### Markor Fixes
- **Readable bars in light mode:** fixed text and icon visibility in light mode with "flat headers" turned on.

### Fork Specifics
Changes that exist because ReMarkor is a separate app.
- **Based on Markor 2026.10.0** (version code 164).
- **Own app ID:** ReMarkor installs next to Markor, with its own settings and data. Nothing is shared or changed in Markor.
- **No rating popup or rating entry:** ReMarkor is not on the Play Store.
- **Own version name:** `[Markor version]-R[ReMarkor version]`.
- **Own about page:** an About ReMarkor entry with the tour, the changelog and the credits.

## About the original
Markor is a TextEditor for Android.
The Markor project aims to make an editor that is versatile, flexible, and lightweight.
Markor utilizes simple markup formats like Markdown and todo.txt for note-taking and list management.
It is versatile at working with text; it can also be used for keeping bookmarks, copying to clipboard, fast opening a link from text and lots more.
Created files are interoperable with any other plaintext software on any platform.
Markor is openly developed free software that accepts community contributions.

The features, FAQ and other information below come from Markor's README.

## Features
📝 Create notes and manage your to-do list using simple markup formats
<br/>🌲 Work completely offline -- whenever, wherever
<br/>👌 Compatible with any other plaintext software on any platform -- edit with notepad or vim, filter with grep, convert to PDF or create a zip archive
<br/>
<br/>🖍 Syntax Highlighting and format related actions -- quickly insert pictures and to-dos
<br/>👀 Convert, preview, and share documents as HTML and PDF
<br/>
<br/>📚 Notebook: Store all documents on a common filesystem folder
<br/>📓 QuickNote: Fast accessible for keeping notes
<br/>☑️ To-Do: Write down your to-do
<br/>🖍 Formats: Markdown, todo.txt, Zim/WikiText, Plaintext, [csv](doc/2023-06-02-csv-readme.md), ics, ini, json, toml, vcf, yaml
<br/>📋 Copy to clipboard: Copy any text, including text shared into Markor
<br/>💡 Notebook is the root folder of documents and can be changed to any location on the filesystem. QuickNote and To-Do are textfiles
<br/>
<br/>🎨 Highly customizable, dark theme available
<br/>💾 Auto-Save with options for undo/redo
<br/>👌 No ads or unnecessary permissions
<br/>🌎 Language selection -- use other language than on the system
<br/>
<br/>🔃 Markor is an offline app. It works with sync apps, but they have to do syncing respectively.
<br/>🔒 Can encrypt your textfiles with AES256. You need to set a password at the settings and use Android device with version Marshmallow or newer. You can use [jpencconverter](https://gitlab.com/opensource21/jpencconverter) to encrypt/decrypt on desktop. Be aware that only the text is encrypted not pictures or attachments.

### Navigation
* [**README**](README.md)
  * [Features](README.md#features)
  * [Contribute](README.md#contribute)
  * [Develop](README.md#develop)
  * [Privacy](README.md#privacy)
  * [License](README.md#license)
* [**FAQ**](README.md#FAQ)
  * [File browser, file management](README.md#file-browser--file-management)
  * [Format: Markdown](README.md#format-markdown)
  * [Format: todo.txt](README.md#format-todotxt)
* [**More**](doc)
  * [Synced plaintext TODO and notes - Vim / Vimwiki, Markor Android, Syncthing, GTD (Pitt)](doc/2020-09-26-vimwiki-sync-plaintext-to-do-and-notes-todotxt-markdown.md)
  * [Markor: How to synchronize files with Syncthing (wmww,tengucrow)](doc/2020-04-04-syncthing-file-sync-setup-how-to-use-with-markor.md)
  * [Using Markor to Write (and More) on an Android Device (The Plain Text Project)](doc/2019-07-16-using-markor-to-write-on-an-android-device-plaintextproject.md)
  * [How I Take Notes With Vim, Markdown, and Pandoc (Vaughan)](doc/2018-05-15-pandoc-vim-markdown-how-i-take-notes-vaughan.md)
* [**NEWS**](NEWS.md)
  * [Markor v2026.10 - Deep links, keyboard shortcuts, ViewMode improvements](NEWS.md#markor-v202610---deep-links-keyboard-shortcuts-viewmode-improvements)
  * [Markor v2.16 - ViewMode enhancements, Search & Replace, AsciiDoc fixes](NEWS.md#markor-v216---viewmode-enhancements-search--replace-asciidoc-fixes)
  * [Markor v2.11 - AsciiDoc, CSV and Org-Mode, Todo.txt advanced search](NEWS.md#markor-v211---asciidoc-csv-and-org-mode-todotxt-advanced-search-line-numbers) 
  * [Markor v2.10 - Custom file templates, Share Into automatically remove URL tracking parameters](NEWS.md#markor-v210---custom-file-templates-share-into-automatically-remove-url-tracking-parameters)
  * [Markor v2.9 - Snippets, Templates, Graphs, Charts, Diagrams, YAML front-matter, Chemistry](NEWS.md#markor-v29---snippets-templates-graphs-charts-diagrams-yaml-front-matter-chemistry)
  * [Markor v2.8 - Multi-selection for todo.txt dialogs](NEWS.md#markor-v28---multi-selection-for-todotxt-dialogs)
  * [Markor v2.7 - Search in content, Backup & Restore settings](NEWS.md#markor-v27---search-in-content-backup--restore-settings)
  * [Markor v2.6 - Zim Wiki, Newline = New Paragraph, Save Format](NEWS.md#markor-v26---zim-wiki-newline--new-paragraph-save-format)
  * [Markor v2.5 - Zim Wiki - Search & Replace - Zettelkasten](NEWS.md#markor-v25---zim-wiki---search--replace---zettelkasten)
  * [Markor v2.4 - All new todo.txt - Programming language syntax highlighting](NEWS.md#markor-v24---all-new-todotxt---programming-language-syntax-highlighting)
  * [Markor v2.3 - Table of Contents, Custom Action Order](NEWS.md#markor-v23---table-of-contents-custom-action-order)
  * [Markor v2.2 - Presentations, Voice notes, Markdown table editor](NEWS.md#markor-v22---presentations-voice-notes-markdown-table-editor)
  * [Markor v2.1 - Key-Value highlighting (json/ini/yaml/csv), improved performance](NEWS.md#markor-v21---key-value-highlighting-jsoniniyamlcsv-improved-performance)
  * [Markor v2.0 - Search, dotFiles, PDF export](NEWS.md#markor-v20---search-dotfiles-pdf-export)
  * [Markor v1.8 - All new file browser, favourites and faster Markdown preview](NEWS.md#markor-v18---all-new-file-browser-favourites-and-faster-markdown-preview)
  * [Markor v1.7 - Custom Fonts, LinkBox with Markdown](NEWS.md#markor-v17---custom-fonts-linkbox-with-markdown)
  * [Markor v1.6 - DateTime dialog - Jekyll and KaTex improvements](NEWS.md#markor-v16---datetime-dialog---jekyll-and-katex-improvements)
  * [Markor v1.5 - Multiple windows, Markdown tasks, theming](NEWS.md#markor-v15---multiple-windows-markdown-tasks-theming)
  * [Markor v1.2 - Markdown with KaTex/Math - Search in current document](NEWS.md#markor-v12---markdown-with-katexmath---search-in-current-document)
  * [Markor v1.1 - Markdown picture import from gallery and camera](NEWS.md#markor-v11---markdown-picture-import-from-gallery-and-camera)
  * [Markor v1.0 - Widget shortcuts to LinkBox, ToDo, QuickNote](NEWS.md#markor-v10---widget-shortcuts-to-linkbox-todo-quicknote)
  * [Markor v0.3 - Faster loading, LinkBox added, Open link in browser TextAction](NEWS.md#markor-v03---faster-loading-linkbox-added-open-link-in-browser-textaction)


## Contribute
To contribute to the original project, visit [Markor on GitHub](https://github.com/gsantner/markor). Please don't report ReMarkor problems to the Markor developers. Report them in the [ReMarkor issues](https://github.com/Octy1003/remarkor/issues/new/choose) instead.

## Develop
Clone the project using git. Then open the project in [Android Studio](https://developer.android.com/studio) (recommended), install required Android SDK dependencies where required.
You may also use any other plaintext editor of your preference.

There is a Makefile in the project which makes it easy to test, lint, build, install & run the application on your device. See the Makefile for reference.
You can find binaries (.apk), logs, test results & other outputs in the dist/ directory.  
Example: `make all install run`.

The project code style is the [AOSP Java Code Style](https://source.android.com/source/code-style#follow-field-naming-conventions). Use the _auto reformat_ menu option of Android Studio before commiting or before you create the pull request.

### Technologies / Dependencies
* Java, Android SDK, AndroidX
* No dependency on NDK, 1 APK = all Android supported Architectures
* Editor: Advanced component based on Android EditText
* Preview: Android WebView
* Editor syntax highlighting: Custom implementation for all supported formats
* Markdown parser: [flexmark-java](https://github.com/vsch/flexmark-java/wiki/Extensions)
* Zim/WikiText parser: Custom implementation, transpiling to Markdown
* todo.txt parser: Custom implementation
* Binary support: WebView html img/audio/video with support for most common formats
* CI/CD: GitHub Actions
* Build system: Gradle, Makefile

### Resources
* [Changelog](CHANGELOG.md) | [Markor Issues](https://github.com/gsantner/markor/issues?q=is%3Aissue+is%3Aopen) | [Markor Discussions](https://github.com/gsantner/markor/discussions) | [License](/LICENSE.txt) | [Makefile](Makefile)


## Privacy<a name="privacy"></a>
Markor does not use your internet connection unless your own user-generated content references external resources (for example, when you reference an external image by URL).
The app works completely offline, no internet connection required!
No personal data is shared with the author or any third parties.
Files can be shared to other apps from inside the app by pressing the share button.
Files are stored locally in a user selectable folder, defaulting to the internal storage "Documents" directory.

#### Android Permissions
* WRITE_EXTERNAL_STORAGE, READ_EXTERNAL_STORAGE  
  Read from and write files to storage.
* INTERNET  
  In user-generated content data can be loaded from the internet.
* INSTALL_SHORTCUT  
  Install a shortcut to launchers to open a file/folder in Markor.

## License
The code of the app is licensed Apache 2.0.  
Localization & translation files (string\*.xml) as well samples are licensed CC0 1.0 (public domain).  
Markor is based on the unmaintained projects writeily and writeily-pro.  
ReMarkor is a modified version of [Markor](https://github.com/gsantner/markor).


# FAQ

## File browser & file management

#### How do I save a file?
Markor automatically saves text when you leave Markor or close a file. Additionally there is save button in the top menu.

#### How do I save files to SD Cards?
Browse to the start folder of your SD Card and press the + button (using file browser or the menu option). Now press the plus button and follow the steps in the dialog. Afterwards Markor's file browser won't strike out filenames anymore and files are writable.

![sdcard-mount](doc/assets/2019-05-06-sdcard-mount.webp)

#### How to synchronize files?
Markor is and will stay an offline focused application. It works with sync synchronization apps, they have to do syncing respectively.
Sync clients known to work in combination include BitTorrent Sync, Dropbox, FolderSync, OwnCloud, NextCloud, Seafile, Syncthing, Syncopoli and others.  
The project recommendation is Syncthing. [-> Guide for Syncthing](doc/2020-04-04-syncthing-file-sync-setup-how-to-use-with-markor.md)

#### What is Notebook?
The root folder of your files! Markor starts with this folder at the main screen and allows you to browse files. You can work at any (accessible) file & location with Markor.

#### What is ToDo?
Your main to-do list file in todo.txt format. You can access it by swiping once at the main screen, by selecting todo.txt at Notebook, or by using the dedicated launcher. You can also open it from Notebook or other apps! You will also have the option to create a to-do task when sharing text into Markor when the text is just one line. The location of this file is freely choosable and independent from the Notebook directory.

#### What is QuickNote?
The fastest and easiest way to take notes! QuickNote is a file in Markdown format with a freely choosable file location. You can access it by swiping twice at the main screen, by selecting QuickNote at Notebook, or by using the dedicated launcher. The location of this file is freely choosable and independent from the Notebook directory.

#### How can I encrypt my notes?
You have to set a master password in Settings/General/File encryption password and toggle "Encrypt file content" when you create a note that you want encrypted.
If you want to use a different password for a different file you will have to change the master password before you create that file.
Markor remembers locally only the last used password and automatically decrypts only the content of the files that use the most recent password, if you don't want markor to automatically decrypt any file you can set the master password to some random string. 

#### Launchers
A launcher is a "start menu option" in your devices launcher (=appdrawer / start menu). When Markor is installed you have the start menu option for Markor. When the Markor settings option "Launcher (Special Documents)" is enabled, you get the additional start menu options for ToDo and QuickNote. Note that a device restart is required when you change this option.

## Format: Markdown
#### What is Markdown?
A general purpose markup format for documents of all kinds. As Markdown gets converted to HTML prior displaying a rendered view, you can also include HTML in the text, thus you can do everything web browsers can do.

CommonMark is the specification that the markdown parser used in Markor implements.

| **Resources** | |
|-----------------------------------------------------------------------|------------------------------|
| [CommonMark tutorial](http://commonmark.org/help/tutorial/)           | Learn Markdown in 10 minutes |
| [CommonMark help](http://commonmark.org/help/)                        | Quick reference and interactive tutorial for learning Markdown. |
| [CommonMark Spec](http://spec.commonmark.org/)                        | CommonMark Markdown Specification |
| [daringfireball](https://daringfireball.net/projects/markdown/syntax) | Syntax documentation the Markdown creator |


#### Links to files that contains spaces
Most Markdown applications use URL encoding for links, so does Markor. This means replace every space` ` with `%20`. This ensures that your Markdown content is compatible with most other Markdown applications.<br/><br/>

Markor has a dedicated button for adding links and file references, which automatically applies this appropiate format.  Take a look at this [video](https://user-images.githubusercontent.com/6735650/63089879-e6aa9400-bf48-11e9-87c1-78a1ba1c444f.gif) to find out where the file reference button is located and how to use it.<br/><br/>

Example: `[alt](my cool file.md)` ⮕ `[alt](my%20cool%20file.md)`.

#### Can I use Markor in class to write down equations? (Math)
Yes, Markor has advanced functionalities for math! Enable the feature by checking Settings»Format»Markdown»Math.<br/><br/>

Markor's [markdown-reference.md](samples/markor-markdown-reference.md) template (available from new file dialog) showcases some examples.  
Learn more about available functions and symbols here: [1](https://katex.org/docs/supported.html), [2](https://katex.org/docs/support_table.html)


## Format: todo.txt
#### What is todo.txt?
Todo.txt is a simple text format for todo. Each line of text is a task. The idea comes from [Gina Trapani](https://github.com/ginatrapani).

| **Resources** | |
|---------------------------------------------------------------------------------------|----------------------|
| [Homepage](http://todotxt.org/)                                                       | Todo.txt's home      |
| [Format](https://github.com/todotxt/todo.txt/blob/master/README.md)                   | Syntax documentation |
| [User Documentation](https://github.com/todotxt/todo.txt-cli/wiki/User-Documentation) | User documentation   |


![todotxt](doc/assets/todotxt-format-dark.png#gh-dark-mode-only)
![todotxt](doc/assets/todotxt-format.png#gh-light-mode-only)

#### How to mark a task done?
Done tasks are marked by a `x ` in begining of the line and can optionally be moved to a done/archive file.

#### What is a context (@)?
  With contexts you can mark a situation or place. You may use it to categorize your todos. Context is part of todo.txt format, add `@` in front of a word to create one.  
  Examples: @home @work

#### What is a project (+)?
  With projects you can group tasks by a specific project. You may use it to tag your todos with recognizable meta information. Context is part of todo.txt format, add `+` in front of a word to create one.  
  Examples: +video +download +holidayPlanning

