package net.gsantner.markor.widget;

import java.util.regex.Pattern;

/**
 * The rules the file widget uses to read a line: Markdown line types and to-do.txt dates.
 * There are no Android classes in here, so the rules can be unit tested.
 */
final class FileWidgetRules {

    static final Pattern HEADING = Pattern.compile("^(#{1,6})\\s+(.*)$");
    static final Pattern QUOTE = Pattern.compile("^(\\s{0,3}(?:>\\s?)+)(.*)$");
    static final Pattern LIST_ITEM = Pattern.compile("^(\\s*)[-*+]\\s+(\\[[ xX]\\]\\s+)?(.*)$");
    static final Pattern RULE = Pattern.compile("^\\s{0,3}([-*_])(\\s*\\1){2,}\\s*$");
    static final Pattern SETEXT = Pattern.compile("^(-{2,}|={2,})\\s*$");
    static final Pattern FENCE = Pattern.compile("^\\s{0,3}(```|~~~).*$");

    // Groups: 1 code, 2 link text, 3 bold italic, 4 bold marker, 5 bold, 6 strike, 7 italic *, 8 italic _
    static final Pattern INLINE = Pattern.compile("`([^`]+)`"
            + "|!?\\[([^\\]]*)\\]\\([^)]*\\)"
            + "|\\*\\*\\*(?=\\S)(.+?)(?<=\\S)\\*\\*\\*"
            + "|(\\*\\*|__)(?=\\S)(.+?)(?<=\\S)\\4"
            + "|~~(?=\\S)(.+?)(?<=\\S)~~"
            + "|(?<![\\w*])\\*(?=[^\\s*])(.+?)(?<=[^\\s*])\\*(?![\\w*])"
            + "|(?<!\\w)_(?=[^\\s_])(.+?)(?<=[^\\s_])_(?!\\w)");

    private static final Pattern TODO_DATES = Pattern.compile("^((?:x )?(?:\\([A-Z]\\) )?)(?:\\d{4}-\\d{2}-\\d{2}(?:\\s+|$)){1,2}");

    private FileWidgetRules() {
    }

    /** Removes the dates at the start of a to-do line. A leading "x " and priority stay. */
    static String stripTodoDates(final String line) {
        return TODO_DATES.matcher(line).replaceFirst("$1");
    }

    static boolean isTodoDone(final String line) {
        return line.startsWith("x ");
    }

    enum Kind {
        /** A line that opens or closes a code block. It is not shown. */
        FENCE,
        /** A line inside a code block. */
        CODE,
        /** --- or === under a text line, which makes that line a heading. */
        SETEXT_H1, SETEXT_H2,
        /** A horizontal rule. */
        RULE,
        /** Any other line. */
        TEXT
    }

    /** Tells what each line of a Markdown file is. Lines have to be passed in order, one scanner per file. */
    static final class MarkdownScanner {
        private boolean _inCodeBlock = false;
        private boolean _afterText = false; // Whether a following --- or === makes the previous line a heading

        /** @param isEmpty whether the line is empty, judged before anything was removed from it */
        Kind next(final String line, final boolean isEmpty) {
            if (FENCE.matcher(line).matches()) {
                _inCodeBlock = !_inCodeBlock;
                _afterText = false;
                return Kind.FENCE;
            }
            if (_inCodeBlock) {
                _afterText = false;
                return Kind.CODE;
            }
            if (_afterText && SETEXT.matcher(line).matches()) {
                _afterText = false;
                return line.startsWith("=") ? Kind.SETEXT_H1 : Kind.SETEXT_H2;
            }
            if (RULE.matcher(line).matches()) {
                _afterText = false;
                return Kind.RULE;
            }
            _afterText = !isEmpty && !HEADING.matcher(line).matches() && !LIST_ITEM.matcher(line).matches();
            return Kind.TEXT;
        }
    }
}
