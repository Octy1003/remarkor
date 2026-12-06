// Added for ReMarkor
package net.gsantner.markor.util;

import android.text.TextUtils;

import net.gsantner.markor.R;

/**
 * The toolbar order Markdown and To-do.txt start with, before anyone has changed it.
 * Other file types keep upstream's order. Used by ActionButtonBase.
 */
public final class ReMarkorDefaultToolbars {
    private ReMarkorDefaultToolbars() {
    }

    // One action per line
    private static final String[] MARKDOWN_ORDER = {
            "abid_common_rotate_screen",
            "abid_common_ordered_list_number",
            "abid_common_unordered_list_char",
            "abid_common_view_file_in_other_app",
            "abid_common_special_key",
            "abid_common_time",
            "abid_markdown_bold",
            "abid_markdown_code_inline",
            "abid_common_web_jump_to_very_top_or_bottom",
            "abid_markdown_h3",
            "abid_markdown_horizontal_line",
            "abid_markdown_h1",
            "abid_markdown_h2",
            "abid_common_checkbox_list",
            "abid_common_accordion",
            "abid_common_change_case",
            "abid_common_duplicate_lines",
            "abid_common_indent",
            "abid_common_deindent",
            "abid_common_delete_lines",
            "abid_common_insert_link",
            "abid_common_insert_snippet",
            "abid_common_insert_audio",
            "abid_common_insert_image",
            "abid_common_new_line_below",
            "abid_common_open_link_browser",
            "abid_common_move_text_one_line_down",
            "abid_common_move_text_one_line_up",
            "abid_markdown_strikeout",
            "abid_markdown_table_insert_columns",
            "abid_markdown_italic",
            "abid_markdown_quote",
    };

    private static final String[] TODOTXT_ORDER = {
            "abid_common_rotate_screen",
            "abid_todotxt_toggle_done",
            "abid_todotxt_priority",
            "abid_todotxt_sort_todo",
            "abid_common_view_file_in_other_app",
            "abid_common_special_key",
            "abid_common_time",
            "abid_common_web_jump_to_very_top_or_bottom",
            "abid_common_change_case",
            "abid_common_duplicate_lines",
            "abid_common_delete_lines",
            "abid_common_insert_link",
            "abid_common_insert_snippet",
            "abid_common_insert_audio",
            "abid_common_insert_image",
            "abid_common_new_line_below",
            "abid_todotxt_archive_done_tasks",
            "abid_common_open_link_browser",
            "abid_todotxt_due_date",
            "abid_common_move_text_one_line_down",
            "abid_todotxt_add_context",
            "abid_common_move_text_one_line_up",
            "abid_todotxt_add_project",
    };

    /** The default order (action keys, comma separated) for the toolbar setting of a file type, or null to keep upstream's. */
    public static String orderFor(final int formatActionsKey) {
        if (formatActionsKey == R.string.pref_key__markdown__action_keys) {
            return TextUtils.join(",", MARKDOWN_ORDER);
        } else if (formatActionsKey == R.string.pref_key__todotxt__action_keys) {
            return TextUtils.join(",", TODOTXT_ORDER);
        }
        return null;
    }
}
