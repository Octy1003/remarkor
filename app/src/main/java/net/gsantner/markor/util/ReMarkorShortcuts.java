// Added for ReMarkor
package net.gsantner.markor.util;

import android.view.KeyEvent;

import net.gsantner.markor.R;

/** The keyboard shortcuts ReMarkor adds, and the list of all of them for the settings */
public final class ReMarkorShortcuts {
    public enum Action {
        NONE, TEXT_BIGGER, TEXT_SMALLER, TEXT_DEFAULT, TOOLBAR, EDIT_VIEW, ROTATE, BACKGROUND, THEME
    }

    /** What Toolbar and Background can be set to */
    public static final String SHOW_HIDE = "show_hide";
    public static final String CYCLE = "cycle";
    public static final String OFF = "off";

    /** {what it does, keys} */
    public static final Object[][] OWN = {
            {R.string.remarkor_shortcut_text_bigger, "Ctrl + +"},
            {R.string.remarkor_shortcut_text_smaller, "Ctrl + −"},
            {R.string.remarkor_shortcut_text_default, "Ctrl + 0"},
            {R.string.toolbar, "Ctrl + Shift + T"},
            {R.string.remarkor_background, "Ctrl + Shift + B"},
            {R.string.remarkor_shortcut_edit_view, "Ctrl + Shift + E"},
            {R.string.rotate, "Ctrl + Shift + O"},
            {R.string.remarkor_shortcut_theme, "Ctrl + Shift + D"},
            {R.string.remarkor_shortcut_zen, "F11"},
            {R.string.remarkor_shortcut_leave_zen, "Esc"},
    };

    public static final Object[][] MARKOR = {
            {R.string.remarkor_shortcut_save, "Ctrl + S"},
            {R.string.remarkor_shortcut_undo, "Ctrl + Z"},
            {R.string.remarkor_shortcut_redo, "Ctrl + Y, Ctrl + Shift + Z"},
            {R.string.search, "Ctrl + F"},
            {R.string.remarkor_shortcut_goto, "Ctrl + G"},
            {R.string.remarkor_shortcut_edit_view, "Ctrl + /"},
            {R.string.special_key, "Ctrl + ,"},
            {R.string.remarkor_shortcut_menu, "Ctrl + ;"},
            {R.string.remarkor_shortcut_title, "Ctrl + '"},
            {R.string.remarkor_shortcut_focus, "Ctrl + ."},
            {R.string.remarkor_shortcut_print, "Ctrl + P"},
            {R.string.remarkor_shortcut_reload, "Ctrl + Shift + R"},
            {R.string.remarkor_shortcut_cut, "Ctrl + X"},
            {R.string.remarkor_shortcut_duplicate, "Ctrl + D, Ctrl + Alt + ↓"},
            {R.string.remarkor_shortcut_duplicate_up, "Ctrl + Alt + ↑"},
            {R.string.remarkor_shortcut_select_line, "Ctrl + L"},
            {R.string.remarkor_shortcut_select_lines, "Ctrl + Alt + L"},
            {R.string.remarkor_shortcut_select_word, "Ctrl + W"},
            {R.string.remarkor_shortcut_delete_line_end, "Ctrl + K"},
            {R.string.remarkor_shortcut_delete_line, "Ctrl + Alt + K"},
            {R.string.remarkor_shortcut_line_up, "Ctrl + ↑"},
            {R.string.remarkor_shortcut_line_down, "Ctrl + ↓"},
            {R.string.remarkor_shortcut_change_case, "Ctrl + Shift + U"},
            {R.string.remarkor_shortcut_new_line_below, "Shift + Enter"},
            {R.string.remarkor_shortcut_indent, "Tab, Shift + Tab"},
            {R.string.remarkor_shortcut_leave, "Esc"},
            {R.string.remarkor_shortcut_markdown, "Ctrl + B, I, U, M, T, 1, 2, 3; Ctrl + Shift + I, K, L, M, `"},
    };

    private ReMarkorShortcuts() {
    }

    /** Which of the added shortcuts a key press is */
    public static Action of(final KeyEvent event) {
        if (!event.isCtrlPressed() || event.isAltPressed() || event.isMetaPressed()) {
            return Action.NONE;
        }
        final int key = event.getKeyCode();
        // The character depends on the keyboard layout ("+" is Shift + 3 on a Hungarian one),
        // so the key itself only counts when it types nothing
        final int typed = event.getUnicodeChar(event.getMetaState() & ~KeyEvent.META_CTRL_MASK);
        if (typed == '+' || typed == '=' && !event.isShiftPressed() || typed == 0
                && (key == KeyEvent.KEYCODE_PLUS || key == KeyEvent.KEYCODE_EQUALS || key == KeyEvent.KEYCODE_NUMPAD_ADD)) {
            return Action.TEXT_BIGGER;
        }
        if (typed == '-' || typed == 0 && (key == KeyEvent.KEYCODE_MINUS || key == KeyEvent.KEYCODE_NUMPAD_SUBTRACT)) {
            return Action.TEXT_SMALLER;
        }
        if (typed == '0' || typed == 0 && (key == KeyEvent.KEYCODE_0 || key == KeyEvent.KEYCODE_NUMPAD_0)) {
            return Action.TEXT_DEFAULT;
        }
        if (!event.isShiftPressed()) {
            return Action.NONE;
        }
        switch (key) {
            case KeyEvent.KEYCODE_T:
                return Action.TOOLBAR;
            case KeyEvent.KEYCODE_E:
                return Action.EDIT_VIEW;
            case KeyEvent.KEYCODE_O:
                return Action.ROTATE;
            case KeyEvent.KEYCODE_B:
                return Action.BACKGROUND;
            case KeyEvent.KEYCODE_D:
                return Action.THEME;
            default:
                return Action.NONE;
        }
    }
}
