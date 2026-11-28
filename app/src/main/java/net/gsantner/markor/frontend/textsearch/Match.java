package net.gsantner.markor.frontend.textsearch;

import androidx.annotation.ColorInt;

import net.gsantner.markor.frontend.textview.SyntaxHighlighterBase;

public class Match {
    public SyntaxHighlighterBase.SpanGroup spanGroup;
    private final SyntaxHighlighterBase.HighlightSpan span;
    private final @ColorInt int matchColor;
    private final @ColorInt int activeMatchColor;

    public Match(final @ColorInt int matchColor, final @ColorInt int activeMatchColor) {
        this.matchColor = matchColor;
        this.activeMatchColor = activeMatchColor;
        spanGroup = SyntaxHighlighterBase.createBackgroundHighlight(0, 0, 0);
        span = (SyntaxHighlighterBase.HighlightSpan) spanGroup.span;
    }

    public void useMatchColor() {
        span.setBackColor(matchColor);
    }

    public void useActiveMatchColor() {
        span.setBackColor(activeMatchColor);
    }

    public int getStart() {
        return spanGroup.start;
    }

    public int getEnd() {
        return spanGroup.end;
    }

    public int getLength() {
        return spanGroup.end - spanGroup.start;
    }

    public void setStart(int start) {
        spanGroup.start = start;
    }

    public void setEnd(int end) {
        spanGroup.end = end;
    }

    public void shiftStart(int offset) {
        spanGroup.start += offset;
    }

    public void shiftEnd(int offset) {
        spanGroup.end += offset;
    }
}
