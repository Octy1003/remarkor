package net.gsantner.markor.widget;

import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.StrikethroughSpan;
import android.text.style.StyleSpan;
import android.widget.RemoteViews;
import android.widget.RemoteViewsService;

import net.gsantner.markor.R;
import net.gsantner.markor.format.FormatRegistry;
import net.gsantner.markor.model.AppSettings;
import net.gsantner.markor.model.Document;
import net.gsantner.opoc.util.GsFileUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FileWidgetRemoteViewsFactory implements RemoteViewsService.RemoteViewsFactory {

    private static final int MAX_LINES = 500;
    private static final Pattern MD_HEADING = Pattern.compile("^#{1,6}\\s+(.*)$");
    private static final Pattern MD_LIST_ITEM = Pattern.compile("^(\\s*)[-*+]\\s+(\\[[ xX]\\]\\s+)?(.*)$");

    private static class Line {
        final int number;
        final CharSequence text;

        Line(final int number, final CharSequence text) {
            this.number = number;
            this.text = text;
        }
    }

    private final Context _context;
    private final int _appWidgetId;
    private final List<Line> _lines = new ArrayList<>();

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

        final boolean isMarkdown = FormatRegistry.CONVERTER_MARKDOWN.isFileOutOfThisFormat(file);
        final boolean isTodoTxt = FormatRegistry.CONVERTER_TODOTXT.isFileOutOfThisFormat(file);
        final String[] split = content.split("\n");
        for (int i = 0; i < split.length && _lines.size() < MAX_LINES; i++) {
            final String line = split[i].replace("\r", "");
            if (line.trim().isEmpty()) {
                continue;
            }
            if (isMarkdown) {
                _lines.add(new Line(i, formatMarkdown(line)));
            } else if (isTodoTxt && line.startsWith("x ")) {
                _lines.add(new Line(i, span(line, new StrikethroughSpan())));
            } else {
                _lines.add(new Line(i, line));
            }
        }
    }

    // Only light formatting: bold headings, bullets and checkboxes
    private static CharSequence formatMarkdown(final String line) {
        final Matcher heading = MD_HEADING.matcher(line);
        if (heading.matches()) {
            return span(heading.group(1), new StyleSpan(Typeface.BOLD));
        }
        final Matcher item = MD_LIST_ITEM.matcher(line);
        if (item.matches()) {
            final String box = item.group(2);
            final String mark = box == null ? "• " : (box.charAt(1) == ' ' ? "☐ " : "☑ ");
            return item.group(1) + mark + item.group(3);
        }
        return line;
    }

    private static CharSequence span(final String text, final Object what) {
        final SpannableString spannable = new SpannableString(text);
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
        final RemoteViews views = new RemoteViews(_context.getPackageName(), R.layout.file_widget_list_item);
        if (position >= 0 && position < _lines.size()) {
            final Line line = _lines.get(position);
            views.setTextViewText(R.id.file_widget_item_text, line.text);
            views.setTextColor(R.id.file_widget_item_text, AppSettings.get(_context).getEditorForegroundColor());
            views.setOnClickFillInIntent(R.id.file_widget_item_text,
                    new Intent().putExtra(Document.EXTRA_FILE_LINE_NUMBER, line.number));
        }
        return views;
    }

    @Override
    public RemoteViews getLoadingView() {
        return null;
    }

    @Override
    public int getViewTypeCount() {
        return 1;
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
