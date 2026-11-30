package net.gsantner.markor.util;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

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

    @Test
    public void keepsPresetOrder() {
        assertThat(preset("c,a,b", "").keysFor(Arrays.asList("a", "b", "c"))).containsExactly("c", "a", "b");
    }

    @Test
    public void skipsDisabledTools() {
        assertThat(preset("a,b,c", "b").keysFor(Arrays.asList("a", "b", "c"))).containsExactly("a", "c");
    }

    @Test
    public void skipsToolsTheFormatDoesNotHave() {
        assertThat(preset("a,x,b", "").keysFor(Arrays.asList("a", "b"))).containsExactly("a", "b");
    }

    @Test
    public void addsUnknownToolsAtTheEnd() {
        assertThat(preset("b", "").keysFor(Arrays.asList("z", "a", "b"))).containsExactly("b", "a", "z");
    }

    @Test
    public void unknownToolsAreNotAddedWhenDisabled() {
        assertThat(preset("b", "a").keysFor(Arrays.asList("a", "b"))).containsExactly("b");
    }

    @Test
    public void duplicatesInOrderAreShownOnce() {
        assertThat(preset("a,a,b", "").keysFor(Arrays.asList("a", "b"))).containsExactly("a", "b");
    }

    @Test
    public void emptyPresetShowsEverything() {
        assertThat(preset("", "").keysFor(Arrays.asList("b", "a"))).containsExactly("a", "b");
        assertThat(preset("a", "").keysFor(Collections.<String>emptyList())).isEmpty();
    }
}
