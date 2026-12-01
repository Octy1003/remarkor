package net.gsantner.markor.util;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class ToolbarPresetTest {

    private static ToolbarPreset preset(final String order, final String disabled) {
        final ToolbarPreset p = new ToolbarPreset("p1", "Test");
        if (!order.isEmpty()) {
            p.order.addAll(Arrays.asList(order.split(",")));
        }
        if (!disabled.isEmpty()) {
            p.disabled.addAll(Arrays.asList(disabled.split(",")));
        }
        return p;
    }

    /** A file type whose tools have the signature of their key */
    private static Map<String, String> same(final String... keys) {
        final Map<String, String> map = new LinkedHashMap<>();
        for (final String key : keys) {
            map.put(key, key);
        }
        return map;
    }

    @Test
    public void keepsPresetOrder() {
        assertThat(preset("c,a,b", "").keysFor(same("a", "b", "c"))).containsExactly("c", "a", "b");
    }

    @Test
    public void skipsDisabledTools() {
        assertThat(preset("a,b,c", "b").keysFor(same("a", "b", "c"))).containsExactly("a", "c");
    }

    @Test
    public void skipsToolsTheFormatDoesNotHave() {
        assertThat(preset("a,x,b", "").keysFor(same("a", "b"))).containsExactly("a", "b");
    }

    @Test
    public void addsUnknownToolsAtTheEnd() {
        assertThat(preset("b", "").keysFor(same("z", "a", "b"))).containsExactly("b", "a", "z");
    }

    @Test
    public void unknownToolsAreNotAddedWhenDisabled() {
        assertThat(preset("b", "a").keysFor(same("a", "b"))).containsExactly("b");
    }

    @Test
    public void duplicatesInOrderAreShownOnce() {
        assertThat(preset("a,a,b", "").keysFor(same("a", "b"))).containsExactly("a", "b");
    }

    @Test
    public void emptyPresetShowsEverything() {
        assertThat(preset("", "").keysFor(same("b", "a"))).containsExactly("a", "b");
        assertThat(preset("a", "").keysFor(Collections.<String, String>emptyMap())).isEmpty();
    }

    @Test
    public void sameToolInDifferentFileTypesHasDifferentKeys() {
        final Map<String, String> markdown = new LinkedHashMap<>();
        markdown.put("abid_markdown_bold", "bold");
        markdown.put("abid_common_time", "time");
        final Map<String, String> orgmode = new LinkedHashMap<>();
        orgmode.put("abid_orgmode_bold", "bold");
        orgmode.put("abid_common_time", "time");

        final ToolbarPreset p = preset("time,bold", "");
        assertThat(p.keysFor(markdown)).containsExactly("abid_common_time", "abid_markdown_bold");
        assertThat(p.keysFor(orgmode)).containsExactly("abid_common_time", "abid_orgmode_bold");
    }

    @Test
    public void disablingATurnsItOffInEveryFileType() {
        final Map<String, String> markdown = new LinkedHashMap<>();
        markdown.put("abid_markdown_bold", "bold");
        final Map<String, String> wikitext = new LinkedHashMap<>();
        wikitext.put("abid_wikitext_bold", "bold");

        final ToolbarPreset p = preset("bold", "bold");
        assertThat(p.keysFor(markdown)).isEmpty();
        assertThat(p.keysFor(wikitext)).isEmpty();
    }
}
