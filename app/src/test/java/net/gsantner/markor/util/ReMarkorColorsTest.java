package net.gsantner.markor.util;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.Test;

public class ReMarkorColorsTest {

    private static final int FALLBACK = 0xFF123456;

    @Test
    public void parseAcceptsSixDigitHex() {
        assertThat(ReMarkorColors.parse("C1F7C1", FALLBACK)).isEqualTo(0xFFC1F7C1);
        assertThat(ReMarkorColors.parse("#C1F7C1", FALLBACK)).isEqualTo(0xFFC1F7C1);
        assertThat(ReMarkorColors.parse("c1f7c1", FALLBACK)).isEqualTo(0xFFC1F7C1);
        assertThat(ReMarkorColors.parse("  #263126 ", FALLBACK)).isEqualTo(0xFF263126);
    }

    @Test
    public void parseAlwaysReturnsOpaqueColors() {
        assertThat(ReMarkorColors.parse("000000", FALLBACK)).isEqualTo(0xFF000000);
        assertThat(ReMarkorColors.parse("FFFFFF", FALLBACK)).isEqualTo(0xFFFFFFFF);
    }

    @Test
    public void parseFallsBackOnInvalidInput() {
        assertThat(ReMarkorColors.parse(null, FALLBACK)).isEqualTo(FALLBACK);
        assertThat(ReMarkorColors.parse("", FALLBACK)).isEqualTo(FALLBACK);
        assertThat(ReMarkorColors.parse("#", FALLBACK)).isEqualTo(FALLBACK);
        assertThat(ReMarkorColors.parse("12345", FALLBACK)).isEqualTo(FALLBACK);
        assertThat(ReMarkorColors.parse("1234567", FALLBACK)).isEqualTo(FALLBACK);
        assertThat(ReMarkorColors.parse("##C1F7C1", FALLBACK)).isEqualTo(FALLBACK);
        assertThat(ReMarkorColors.parse("GGGGGG", FALLBACK)).isEqualTo(FALLBACK);
        assertThat(ReMarkorColors.parse("C1F7C1 C1F7C1", FALLBACK)).isEqualTo(FALLBACK);
    }
}
