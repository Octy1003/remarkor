package net.gsantner.markor.widget;

import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StrikethroughSpan;
import android.text.style.StyleSpan;
import android.text.style.TypefaceSpan;
import android.text.style.UnderlineSpan;
import android.widget.RemoteViews;
import android.widget.RemoteViewsService;

import net.gsantner.markor.R;
import net.gsantner.markor.format.FormatRegistry;
import net.gsantner.markor.format.todotxt.TodoTxtTask;
import net.gsantner.markor.model.AppSettings;
import net.gsantner.markor.model.Document;
import net.gsantner.markor.util.ReMarkorColors;
import net.gsantner.opoc.util.GsFileUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FileWidgetRemoteViewsFactory implements RemoteViewsService.RemoteViewsFactory {

    private static final int MAX_LINES = 500;
    private static final Pattern MD_HEADING = Pattern.compile("^(#{1,6})\\s+(.*)$");
    private static final Pattern MD_QUOTE = Pattern.compile("^(\\s{0,3}(?:>\\s?)+)(.*)$");
    private static final Pattern MD_LIST_ITEM = Pattern.compile("^(\\s*)[-*+]\\s+(\\[[ xX]\\]\\s+)?(.*)$");

    private static final Pattern TODO_DATES = Pattern.compile("^((?:x )?(?:\\([A-Z]\\) )?)(?:\\d{4}-\\d{2}-\\d{2}(?:\\s+|$)){1,2}");
    private static final float[] HEADING_SIZES = {1.6f, 1.4f, 1.2f};
    private static final Pattern MD_RULE = Pattern.compile("^\\s{0,3}([-*_])(\\s*\\1){2,}\\s*$");
    private static final Pattern MD_SETEXT = Pattern.compile("^(-{2,}|={2,})\\s*$");
    private static final Pattern MD_FENCE = Pattern.compile("^\\s{0,3}(```|~~~).*$");
    // Groups: 1 code, 2 link text, 3 bold italic, 4 bold marker, 5 bold, 6 strike, 7 italic *, 8 italic _
    private static final Pattern MD_INLINE = Pattern.compile("`([^`]+)`"
            + "|!?\\[([^\\]]*)\\]\\([^)]*\\)"
            + "|\\*\\*\\*(?=\\S)(.+?)(?<=\\S)\\*\\*\\*"
            + "|(\\*\\*|__)(?=\\S)(.+?)(?<=\\S)\\4"
            + "|~~(?=\\S)(.+?)(?<=\\S)~~"
            + "|(?<![\\w*])\\*(?=[^\\s*])(.+?)(?<=[^\\s*])\\*(?![\\w*])"
            + "|(?<!\\w)_(?=[^\\s_])(.+?)(?<=[^\\s_])_(?!\\w)");

    private static class Line {
        final int number;
        final CharSequence text; // null for a horizontal rule

        Line(final int number, final CharSequence text) {
            this.number = number;
            this.text = text;
        }
    }

    private final Context _context;
    private final int _appWidgetId;
    private final List<Line> _lines = new ArrayList<>();
    private boolean _isTodoList;
    private boolean _colored; // Syntax colors, like in the editor
    private int _highlight;
    private int _muted;
    private int _textColor;

    public FileWidgetRemoteViewsFactory(final Context context, final int appWidgetId) {
        _context = context;
        _appWidgetId = appWidgetId;
    }

    @Override
    public void onCreate() {
    }

    @Override
    public void onDataSetChanged() {
        _lines.clear();
        final File file = FileWidgetProvider.getFile(_context, _appWidgetId);
        if (!FileWidgetProvider.isReadable(file) || Document.isEncrypted(file)) {
            return;
        }

        // Read directly, so the widget does not count as having touched the document
        final String content = GsFileUtils.readTextFileFast(file).first;
        if (content == null) {
            return;
        }

        // To-do lists get separated rows. Everything else keeps its empty lines, like the editor.
        final AppSettings appSettings = AppSettings.get(_context);
        _textColor = appSettings.getEditorForegroundColor();
        _colored = appSettings.isSyntaxInViewEnabled();
        if (_colored) {
            _highlight = ReMarkorColors.highlightColor(appSettings);
            _muted = ReMarkorColors.mutedHighlightColor(appSettings);
        }
        final int format = appSettings.getDocumentFormat(file.getAbsolutePath(), new Document(file).getFormat());
        _isTodoList = format == FormatRegistry.FORMAT_TODOTXT
                || file.getAbsolutePath().equals(appSettings.getTodoFile().getAbsolutePath());

        final boolean isMarkdown = FormatRegistry.CONVERTER_MARKDOWN.isFileOutOfThisFormat(file);
        final String[] split = content.split("\n");
        boolean inCodeBlock = false;
        boolean afterText = false; // Whether a following --- or === makes the previous line a heading
        for (int i = 0; i < split.length && _lines.size() < MAX_LINES; i++) {
            String line = split[i].replace("\r", "");
            final boolean isEmpty = line.trim().isEmpty();
            if (isEmpty && _isTodoList) {
                continue;
            }

            boolean isDone = false;
            if (_isTodoList) {
                line = TODO_DATES.matcher(line).replaceFirst("$1");
                if (line.startsWith("x ")) {
                    isDone = true;
                    line = line.substring(2);
                }
            }

            CharSequence text = _isTodoList && _colored ? colorTodo(line) : line;
            if (isMarkdown) {
                if (MD_FENCE.matcher(line).matches()) {
                    inCodeBlock = !inCodeBlock;
                    afterText = false;
                    continue;
                }
                if (inCodeBlock) {
                    text = span(line, new TypefaceSpan("monospace"));
                } else if (afterText && MD_SETEXT.matcher(line).matches()) {
                    final Line previous = _lines.remove(_lines.size() - 1);
                    _lines.add(new Line(previous.number, heading(previous.text, line.startsWith("=") ? 1 : 2)));
                    afterText = false;
                    continue;
                } else if (MD_RULE.matcher(line).matches()) {
                    _lines.add(new Line(i, null));
                    afterText = false;
                    continue;
                } else {
                    text = formatMarkdown(line);
                }
                afterText = !inCodeBlock && !isEmpty
                        && !MD_HEADING.matcher(line).matches() && !MD_LIST_ITEM.matcher(line).matches();
            }
            _lines.add(new Line(i, isDone ? span(text, new StrikethroughSpan()) : text));
        }

        // Empty lines at the end add nothing
        while (!_lines.isEmpty() && isBlank(_lines.get(_lines.size() - 1))) {
            _lines.remove(_lines.size() - 1);
        }
    }

    private static boolean isBlank(final Line line) {
        return line.text != null && line.text.toString().trim().isEmpty();
    }

    // Projects and contexts, the way the editor colors them
    private CharSequence colorTodo(final String line) {
        final SpannableStringBuilder text = new SpannableStringBuilder(line);
        colorMatches(text, TodoTxtTask.PATTERN_PROJECTS, _highlight);
        colorMatches(text, TodoTxtTask.PATTERN_CONTEXTS, _muted);
        return text;
    }

    private static void colorMatches(final SpannableStringBuilder text, final Pattern pattern, final int color) {
        final Matcher m = pattern.matcher(text);
        while (m.find()) {
            text.setSpan(new ForegroundColorSpan(color), m.start(), m.end(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
    }

    // Only light formatting, line by line
    private CharSequence formatMarkdown(final String line) {
        final Matcher heading = MD_HEADING.matcher(line);
        if (heading.matches()) {
            return heading(formatInline(heading.group(2)), heading.group(1).length());
        }
        final Matcher quote = MD_QUOTE.matcher(line);
        if (_colored && quote.matches()) {
            return new SpannableStringBuilder(span(quote.group(1), new ForegroundColorSpan(_muted))).append(formatInline(quote.group(2)));
        }
        final Matcher item = MD_LIST_ITEM.matcher(line);
        if (item.matches()) {
            final String box = item.group(2);
            final String mark = box == null ? "\u2022 " : (box.charAt(1) == ' ' ? "\u2610 " : "\u2611 ");
            final CharSequence marker = _colored ? span(mark, new ForegroundColorSpan(_muted)) : mark;
            return new SpannableStringBuilder(item.group(1)).append(marker).append(formatInline(item.group(3)));
        }
        return formatInline(line);
    }

    // Hide the markdown symbols and style the text between them. Calls itself for nested styles.
    private CharSequence formatInline(final String text) {
        final SpannableStringBuilder result = new SpannableStringBuilder();
        final Matcher m = MD_INLINE.matcher(text);
        int end = 0;
        while (m.find()) {
            result.append(text.substring(end, m.start()));
            if (m.group(1) != null) {
                result.append(span(m.group(1), new TypefaceSpan("monospace")));
            } else if (m.group(2) != null) {
                final CharSequence link = span(formatInline(m.group(2)), new UnderlineSpan());
                result.append(_colored ? span(link, new ForegroundColorSpan(_highlight)) : link);
            } else if (m.group(3) != null) {
                result.append(span(formatInline(m.group(3)), new StyleSpan(Typeface.BOLD_ITALIC)));
            } else if (m.group(5) != null) {
                result.append(span(formatInline(m.group(5)), new StyleSpan(Typeface.BOLD)));
            } else if (m.group(6) != null) {
                result.append(span(formatInline(m.group(6)), new StrikethroughSpan()));
            } else {
                final String italic = m.group(7) != null ? m.group(7) : m.group(8);
                result.append(span(formatInline(italic), new StyleSpan(Typeface.ITALIC)));
            }
            end = m.end();
        }
        return result.append(text.substring(end));
    }

    private CharSequence heading(final CharSequence text, final int level) {
        final CharSequence styled = span(text, new StyleSpan(Typeface.BOLD));
        final CharSequence bold = _colored ? span(styled, new ForegroundColorSpan(_highlight)) : styled;
        return level <= HEADING_SIZES.length ? span(bold, new RelativeSizeSpan(HEADING_SIZES[level - 1])) : bold;
    }

    private static CharSequence span(final CharSequence text, final Object what) {
        final SpannableStringBuilder spannable = new SpannableStringBuilder(text);
        spannable.setSpan(what, 0, spannable.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return spannable;
    }

    @Override
    public void onDestroy() {
        _lines.clear();
    }

    @Override
    public int getCount() {
        return _lines.size();
    }

    @Override
    public RemoteViews getViewAt(final int position) {
        final Line line = position >= 0 && position < _lines.size() ? _lines.get(position) : null;
        final boolean isRule = line != null && line.text == null;
        final int layout = isRule ? R.layout.file_widget_rule_item
                : (_isTodoList ? R.layout.file_widget_todo_item : R.layout.file_widget_list_item);
        final RemoteViews views = new RemoteViews(_context.getPackageName(), layout);
        if (line != null) {
            final int clickTarget;
            if (isRule) {
                clickTarget = R.id.file_widget_rule_item;
            } else {
                views.setTextViewText(R.id.file_widget_item_text, line.text);
                views.setTextColor(R.id.file_widget_item_text, _textColor);
                clickTarget = _isTodoList ? R.id.file_widget_todo_item : R.id.file_widget_item_text;
            }
            views.setOnClickFillInIntent(clickTarget, new Intent().putExtra(Document.EXTRA_FILE_LINE_NUMBER, line.number));
        }
        return views;
    }

    @Override
    public RemoteViews getLoadingView() {
        return null;
    }

    @Override
    public int getViewTypeCount() {
        return 3;
    }

    @Override
    public long getItemId(final int position) {
        return position;
    }

    @Override
    public boolean hasStableIds() {
        return false;
    }
}
