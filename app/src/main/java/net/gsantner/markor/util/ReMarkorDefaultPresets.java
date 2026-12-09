// Added for ReMarkor
package net.gsantner.markor.util;

import android.content.Context;

import net.gsantner.markor.R;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;

/**
 * The toolbar presets every install starts with. All of them share one tool order (the tools are
 * grouped by what they do), and differ in which tools are on.
 */
public final class ReMarkorDefaultPresets {
    private ReMarkorDefaultPresets() {
    }

    private static final String[] ORDER = {
            "ic_baseline_arrow_downward_24|move_text_one_line_down",
            "ic_baseline_arrow_upward_24|move_text_one_line_up",
            "ic_format_indent_increase_black_24dp|indent",
            "ic_format_indent_decrease_black_24dp|deindent",
            "ic_baseline_keyboard_double_arrow_right_24|indent_level",
            "ic_baseline_keyboard_double_arrow_left_24|deindent_level",
            "ic_duplicate_lines_black_24dp|duplicate_lines",
            "ic_delete_black_24dp|delete_lines",
            "ic_baseline_file_copy_24|insert_snippet",
            "ic_baseline_keyboard_return_24|start_new_line_below",
            "ic_access_time_black_24dp|date_and_time",
            "ic_format_text_case_black_24dp|text_case",
            "ic_keyboard_black_24dp|special_key",
            "ic_open_in_browser_black_24dp|open_link",
            "ic_rotate_left_black_24dp|rotate",
            "ic_vertical_align_center_black_24dp|jump_to_bottom",
            "ic_baseline_open_in_new_24|open_with",
            "ic_check_box_black_24dp|toggle_done",
            "ic_star_border_black_24dp|priority",
            "ic_sort_by_alpha_black_24dp|sort_by",
            "ic_archive_black_24dp|archive_completed_tasks",
            "ic_date_range_black_24dp|due_date",
            "gs_email_sign_black_24dp|add_context",
            "ic_new_label_black_24dp|add_project",
            "asciidoc_icon_black_24dp|asciidoc_special_key",
            "ic_baseline_subscript_24|subscript",
            "ic_baseline_superscript_24|superscript",
            "ic_highlight_black_24dp|highlighted",
            "ic_baseline_format_overline_24|overline",
            "ic_baseline_data_array_24|squarebrackets",
            "ic_format_italic_black_24dp|italic",
            "ic_format_bold_black_24dp|bold",
            "ic_format_underlined_black_24dp|underline",
            "ic_format_underlined_black_24dp|highlighted",
            "ic_format_strikethrough_black_24dp|strikeout",
            "ic_format_quote_black_24dp|quote",
            "ic_code_black_24dp|inline_code",
            "ic_more_horiz_black_24dp|horizontal_line",
            "ic_format_list_numbered_black_24dp|ordered_list",
            "ic_list_black_24dp|unordered_list",
            "ic_check_box_black_24dp|check_list",
            "format_header_1|heading_1",
            "format_header_2|heading_2",
            "format_header_3|heading_3",
            "format_header_4|heading_4",
            "format_header_5|heading_5",
            "ic_link_black_24dp|insert_link",
            "ic_image_black_24dp|insert_image",
            "ic_keyboard_voice_black_24dp|audio",
            "ic_view_module_black_24dp|table",
            "ic_arrow_drop_down_black_24dp|accordion"
    };

    /** ReMarkor's own tool order, the start of every new preset. (The file types' order is one menu entry away.) */
    public static java.util.List<String> order() {
        return new ArrayList<>(Arrays.asList(ORDER));
    }

    private static final String[] OFF_FORMATTING = {
            "ic_keyboard_black_24dp|special_key",
            "ic_open_in_browser_black_24dp|open_link",
            "ic_baseline_file_copy_24|insert_snippet",
            "ic_delete_black_24dp|delete_lines",
            "ic_format_indent_increase_black_24dp|indent",
            "ic_baseline_keyboard_double_arrow_left_24|deindent_level",
            "ic_format_text_case_black_24dp|text_case",
            "ic_duplicate_lines_black_24dp|duplicate_lines",
            "ic_vertical_align_center_black_24dp|jump_to_bottom",
            "ic_baseline_open_in_new_24|open_with",
            "ic_baseline_keyboard_return_24|start_new_line_below",
            "ic_baseline_arrow_upward_24|move_text_one_line_up",
            "ic_format_indent_decrease_black_24dp|deindent",
            "ic_access_time_black_24dp|date_and_time",
            "ic_rotate_left_black_24dp|rotate",
            "ic_baseline_keyboard_double_arrow_right_24|indent_level",
            "ic_baseline_arrow_downward_24|move_text_one_line_down"
    };

    private static final String[] OFF_EDITING = {
            "ic_check_box_black_24dp|check_list",
            "format_header_4|heading_4",
            "ic_arrow_drop_down_black_24dp|accordion",
            "ic_highlight_black_24dp|highlighted",
            "ic_star_border_black_24dp|priority",
            "ic_list_black_24dp|unordered_list",
            "ic_format_list_numbered_black_24dp|ordered_list",
            "ic_baseline_data_array_24|squarebrackets",
            "ic_baseline_superscript_24|superscript",
            "ic_format_italic_black_24dp|italic",
            "gs_email_sign_black_24dp|add_context",
            "ic_check_box_black_24dp|toggle_done",
            "ic_code_black_24dp|inline_code",
            "ic_format_underlined_black_24dp|underline",
            "ic_link_black_24dp|insert_link",
            "ic_format_strikethrough_black_24dp|strikeout",
            "ic_new_label_black_24dp|add_project",
            "ic_baseline_subscript_24|subscript",
            "ic_view_module_black_24dp|table",
            "format_header_3|heading_3",
            "format_header_1|heading_1",
            "ic_baseline_format_overline_24|overline",
            "ic_image_black_24dp|insert_image",
            "asciidoc_icon_black_24dp|asciidoc_special_key",
            "ic_format_quote_black_24dp|quote",
            "ic_archive_black_24dp|archive_completed_tasks",
            "format_header_5|heading_5",
            "ic_format_underlined_black_24dp|highlighted",
            "ic_more_horiz_black_24dp|horizontal_line",
            "ic_sort_by_alpha_black_24dp|sort_by",
            "ic_format_bold_black_24dp|bold",
            "ic_date_range_black_24dp|due_date",
            "format_header_2|heading_2",
            "ic_keyboard_voice_black_24dp|audio"
    };

    private static final String[] OFF_POWER = {
            "ic_check_box_black_24dp|check_list",
            "ic_open_in_browser_black_24dp|open_link",
            "ic_keyboard_black_24dp|special_key",
            "format_header_4|heading_4",
            "ic_highlight_black_24dp|highlighted",
            "ic_star_border_black_24dp|priority",
            "ic_list_black_24dp|unordered_list",
            "ic_format_text_case_black_24dp|text_case",
            "ic_format_list_numbered_black_24dp|ordered_list",
            "ic_baseline_data_array_24|squarebrackets",
            "ic_baseline_superscript_24|superscript",
            "ic_format_italic_black_24dp|italic",
            "gs_email_sign_black_24dp|add_context",
            "ic_check_box_black_24dp|toggle_done",
            "ic_code_black_24dp|inline_code",
            "ic_format_underlined_black_24dp|underline",
            "ic_rotate_left_black_24dp|rotate",
            "ic_link_black_24dp|insert_link",
            "ic_format_strikethrough_black_24dp|strikeout",
            "ic_new_label_black_24dp|add_project",
            "ic_baseline_subscript_24|subscript",
            "ic_baseline_keyboard_double_arrow_right_24|indent_level",
            "ic_view_module_black_24dp|table",
            "format_header_3|heading_3",
            "format_header_1|heading_1",
            "ic_baseline_format_overline_24|overline",
            "ic_image_black_24dp|insert_image",
            "asciidoc_icon_black_24dp|asciidoc_special_key",
            "ic_baseline_keyboard_double_arrow_left_24|deindent_level",
            "ic_format_quote_black_24dp|quote",
            "ic_archive_black_24dp|archive_completed_tasks",
            "format_header_5|heading_5",
            "ic_format_underlined_black_24dp|highlighted",
            "ic_more_horiz_black_24dp|horizontal_line",
            "ic_sort_by_alpha_black_24dp|sort_by",
            "ic_baseline_keyboard_return_24|start_new_line_below",
            "ic_format_bold_black_24dp|bold",
            "ic_access_time_black_24dp|date_and_time",
            "ic_date_range_black_24dp|due_date",
            "format_header_2|heading_2",
            "ic_keyboard_voice_black_24dp|audio"
    };

    // The default presets are saved under these names, and shown in the language of the app
    private static final String[] NAMES = {"Default", "Formatting and Links", "Editing and Shortcuts", "Power User"};
    private static final int[] LABELS = {R.string.toolbar_preset_default_name, R.string.remarkor_preset_formatting,
            R.string.remarkor_preset_editing, R.string.remarkor_preset_power};

    /** What to show for a saved preset name. Names the user chose are shown as they are. */
    static String shownName(final Context context, final String saved) {
        for (int i = 0; i < NAMES.length; i++) {
            if (NAMES[i].equals(saved)) {
                return context.getString(LABELS[i]);
            }
        }
        return saved;
    }

    /** The reverse of {@link #shownName}. */
    static String savedName(final Context context, final String shown) {
        for (int i = 0; i < NAMES.length; i++) {
            if (context.getString(LABELS[i]).equals(shown)) {
                return NAMES[i];
            }
        }
        return shown;
    }

    /**
     * Adds the default presets that are missing, by name. Presets the user made or changed are left alone.
     * Returns the id of the preset called Default.
     */
    public static String addMissing(final Context context, final ReMarkorToolbarPresets presets) {
        final String[] names = new String[LABELS.length];
        for (int i = 0; i < names.length; i++) {
            names[i] = context.getString(LABELS[i]);
        }
        final String[][] off = {new String[0], OFF_FORMATTING, OFF_EDITING, OFF_POWER};
        String defaultId = null;
        for (int i = 0; i < names.length; i++) {
            String id = null;
            for (final ToolbarPreset existing : presets.all()) {
                if (existing.name.equalsIgnoreCase(names[i])) {
                    id = existing.id;
                    break;
                }
            }
            if (id == null) {
                id = presets.create(names[i], new ArrayList<>(Arrays.asList(ORDER)), new HashSet<>(Arrays.asList(off[i]))).id;
            }
            if (i == 0) {
                defaultId = id;
            }
        }
        return defaultId;
    }
}
