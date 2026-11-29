package net.gsantner.markor.widget;

import static net.gsantner.markor.widget.FileWidgetRules.Kind;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.Test;

import java.util.regex.Matcher;

public class FileWidgetRulesTest {

    // ---------- to-do.txt ----------

    @Test
    public void stripTodoDatesRemovesDatesAtTheStart() {
        assertThat(FileWidgetRules.stripTodoDates("2024-05-01 buy milk")).isEqualTo("buy milk");
        assertThat(FileWidgetRules.stripTodoDates("2024-05-02 2024-05-01 buy milk")).isEqualTo("buy milk");
        assertThat(FileWidgetRules.stripTodoDates("2024-05-01")).isEqualTo("");
    }

    @Test
    public void stripTodoDatesKeepsDoneMarkAndPriority() {
        assertThat(FileWidgetRules.stripTodoDates("(A) 2024-05-01 call mom")).isEqualTo("(A) call mom");
        assertThat(FileWidgetRules.stripTodoDates("x 2024-05-02 2024-05-01 call mom")).isEqualTo("x call mom");
        assertThat(FileWidgetRules.stripTodoDates("x (B) 2024-05-01 call mom")).isEqualTo("x (B) call mom");
    }

    @Test
    public void stripTodoDatesLeavesOtherDatesAlone() {
        assertThat(FileWidgetRules.stripTodoDates("buy milk 2024-05-01")).isEqualTo("buy milk 2024-05-01");
        assertThat(FileWidgetRules.stripTodoDates("pay rent due:2024-05-01")).isEqualTo("pay rent due:2024-05-01");
        assertThat(FileWidgetRules.stripTodoDates("2024-05-03 2024-05-02 2024-05-01 task")).isEqualTo("2024-05-01 task");
    }

    @Test
    public void todoDoneNeedsAnXAndASpace() {
        assertThat(FileWidgetRules.isTodoDone("x finished")).isTrue();
        assertThat(FileWidgetRules.isTodoDone("x")).isFalse();
        assertThat(FileWidgetRules.isTodoDone("xylophone lesson")).isFalse();
        assertThat(FileWidgetRules.isTodoDone("X finished")).isFalse();
        assertThat(FileWidgetRules.isTodoDone("(A) x finished")).isFalse();
    }

    // ---------- Markdown lines ----------

    private static Kind[] scan(final String... lines) {
        final FileWidgetRules.MarkdownScanner scanner = new FileWidgetRules.MarkdownScanner();
        final Kind[] kinds = new Kind[lines.length];
        for (int i = 0; i < lines.length; i++) {
            kinds[i] = scanner.next(lines[i], lines[i].trim().isEmpty());
        }
        return kinds;
    }

    @Test
    public void underlinedTextBecomesAHeading() {
        assertThat(scan("Title", "=====")).containsExactly(Kind.TEXT, Kind.SETEXT_H1);
        assertThat(scan("Title", "-----")).containsExactly(Kind.TEXT, Kind.SETEXT_H2);
        assertThat(scan("Title", "--")).containsExactly(Kind.TEXT, Kind.SETEXT_H2);
    }

    @Test
    public void dashesWithoutTextAboveAreARule() {
        assertThat(scan("---")).containsExactly(Kind.RULE);
        assertThat(scan("text", "", "---")).containsExactly(Kind.TEXT, Kind.TEXT, Kind.RULE);
        assertThat(scan("# Heading", "---")).containsExactly(Kind.TEXT, Kind.RULE);
        assertThat(scan("- item", "---")).containsExactly(Kind.TEXT, Kind.RULE);
    }

    @Test
    public void otherRulesAreRecognized() {
        assertThat(scan("***", "___", "- - -", "* * *")).containsExactly(Kind.RULE, Kind.RULE, Kind.RULE, Kind.RULE);
        // Only dashes and equals signs underline a heading
        assertThat(scan("text", "***")).containsExactly(Kind.TEXT, Kind.RULE);
        // A single dash is just text
        assertThat(scan("text", "-")).containsExactly(Kind.TEXT, Kind.TEXT);
    }

    @Test
    public void aRuleOnlyUnderlinesOnce() {
        assertThat(scan("Title", "---", "---")).containsExactly(Kind.TEXT, Kind.SETEXT_H2, Kind.RULE);
    }

    @Test
    public void codeBlocksHideTheirFencesAndKeepTheirContent() {
        assertThat(scan("before", "```", "code", "# not a heading", "---", "```", "after"))
                .containsExactly(Kind.TEXT, Kind.FENCE, Kind.CODE, Kind.CODE, Kind.CODE, Kind.FENCE, Kind.TEXT);
        assertThat(scan("~~~", "code", "~~~")).containsExactly(Kind.FENCE, Kind.CODE, Kind.FENCE);
        assertThat(scan("```kotlin", "val a = 1", "```")).containsExactly(Kind.FENCE, Kind.CODE, Kind.FENCE);
    }

    @Test
    public void nothingUnderlinesAcrossACodeBlock() {
        assertThat(scan("text", "```", "```", "---")).containsExactly(Kind.TEXT, Kind.FENCE, Kind.FENCE, Kind.RULE);
    }

    // ---------- Markdown inside a line ----------

    /** The kind of formatting the widget picks for the first match in the text, or null if there is none. */
    private static String firstStyle(final String text) {
        final Matcher m = FileWidgetRules.INLINE.matcher(text);
        if (!m.find()) {
            return null;
        }
        if (m.group(1) != null) return "code";
        if (m.group(2) != null) return "link";
        if (m.group(3) != null) return "bolditalic";
        if (m.group(5) != null) return "bold";
        if (m.group(6) != null) return "strike";
        return "italic";
    }

    @Test
    public void inlineStylesAreRecognized() {
        assertThat(firstStyle("`code`")).isEqualTo("code");
        assertThat(firstStyle("[text](https://example.com)")).isEqualTo("link");
        assertThat(firstStyle("![alt](image.png)")).isEqualTo("link");
        assertThat(firstStyle("***both***")).isEqualTo("bolditalic");
        assertThat(firstStyle("**bold**")).isEqualTo("bold");
        assertThat(firstStyle("__bold__")).isEqualTo("bold");
        assertThat(firstStyle("~~gone~~")).isEqualTo("strike");
        assertThat(firstStyle("*italic*")).isEqualTo("italic");
        assertThat(firstStyle("_italic_")).isEqualTo("italic");
    }

    @Test
    public void inlineTextInsideWordsAndMathIsLeftAlone() {
        assertThat(firstStyle("snake_case_name")).isNull();
        assertThat(firstStyle("2 * 3 * 4")).isNull();
        assertThat(firstStyle("a*b*c")).isNull();
        assertThat(firstStyle("plain text")).isNull();
    }

    @Test
    public void inlineGroupsHoldTheTextBetweenTheMarkers() {
        final Matcher bold = FileWidgetRules.INLINE.matcher("say **hello** now");
        assertThat(bold.find()).isTrue();
        assertThat(bold.group(5)).isEqualTo("hello");

        final Matcher link = FileWidgetRules.INLINE.matcher("[docs](https://example.com)");
        assertThat(link.find()).isTrue();
        assertThat(link.group(2)).isEqualTo("docs");
    }

    // ---------- Markdown line patterns ----------

    @Test
    public void listItemsAndCheckboxes() {
        final Matcher plain = FileWidgetRules.LIST_ITEM.matcher("  - item");
        assertThat(plain.matches()).isTrue();
        assertThat(plain.group(2)).isNull();
        assertThat(plain.group(3)).isEqualTo("item");

        final Matcher open = FileWidgetRules.LIST_ITEM.matcher("* [ ] open");
        assertThat(open.matches()).isTrue();
        assertThat(open.group(2).charAt(1)).isEqualTo(' ');

        final Matcher done = FileWidgetRules.LIST_ITEM.matcher("+ [x] done");
        assertThat(done.matches()).isTrue();
        assertThat(done.group(2).charAt(1)).isEqualTo('x');

        assertThat(FileWidgetRules.LIST_ITEM.matcher("-no space").matches()).isFalse();
    }

    @Test
    public void headingsNeedASpaceAfterTheHashes() {
        final Matcher h2 = FileWidgetRules.HEADING.matcher("## Title");
        assertThat(h2.matches()).isTrue();
        assertThat(h2.group(1)).isEqualTo("##");
        assertThat(h2.group(2)).isEqualTo("Title");
        assertThat(FileWidgetRules.HEADING.matcher("#hashtag").matches()).isFalse();
        assertThat(FileWidgetRules.HEADING.matcher("####### seven").matches()).isFalse();
    }

    @Test
    public void quotesKeepTheirMarkers() {
        final Matcher quote = FileWidgetRules.QUOTE.matcher("> > nested");
        assertThat(quote.matches()).isTrue();
        assertThat(quote.group(1)).isEqualTo("> > ");
        assertThat(quote.group(2)).isEqualTo("nested");
    }
}
