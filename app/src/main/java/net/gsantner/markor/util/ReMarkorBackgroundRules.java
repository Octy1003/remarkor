// Added for ReMarkor
package net.gsantner.markor.util;

/** Which picture is shown, and how. Plain Java, so it can be tested. */
public final class ReMarkorBackgroundRules {
    public static final int MAX_DIM = 80; // Never fully black or white

    private ReMarkorBackgroundRules() {
    }

    /** The horizontal picture when sideways, else the dark one in the dark theme, else the main one */
    public static String picture(final String main, final String dark, final String wide,
                                 final boolean darkTheme, final boolean landscape) {
        if (landscape && !wide.isEmpty()) {
            return wide;
        }
        return darkTheme && !dark.isEmpty() ? dark : main;
    }

    /** Turned by 90 degrees: only sideways, without a horizontal picture, and when asked for */
    public static boolean turned(final String wide, final boolean turn, final boolean landscape) {
        return turn && landscape && wide.isEmpty();
    }

    /** Laid over the picture: black below zero, white above, nothing at zero */
    public static int dimColor(final int dim) {
        final int amount = Math.min(MAX_DIM, Math.abs(dim));
        final int alpha = amount * 255 / 100;
        return alpha == 0 ? 0 : (alpha << 24) | (dim < 0 ? 0 : 0xFFFFFF);
    }

    private static final long MAX_PIXELS = 12_500_000; // Android cannot draw much bigger ones

    /** How much a big picture is shrunk while loading: to about the screen's size, and always to a drawable one */
    public static int sampleSize(final int width, final int height, final int screenLongSide) {
        int sample = 1;
        while ((screenLongSide > 0 && Math.max(width, height) / (sample * 2) >= screenLongSide)
                || (long) (width / sample) * (height / sample) > MAX_PIXELS) {
            sample *= 2;
        }
        return sample;
    }
}
