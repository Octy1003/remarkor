// Added for ReMarkor
package net.gsantner.markor.util;

/** Which picture is shown, and how. Plain Java, so it can be tested. */
public final class ReMarkorBackgroundRules {
    public static final int MAX_DIM = 80; // Never fully black or white

    private ReMarkorBackgroundRules() {
    }

    // The four pictures of a set, in the order they are listed. Bit 0: light theme, bit 1: sideways
    public static final int DARK_PORTRAIT = 0;
    public static final int LIGHT_PORTRAIT = 1;
    public static final int DARK_LANDSCAPE = 2;
    public static final int LIGHT_LANDSCAPE = 3;

    /**
     * Which of the four is shown: the one for this theme and way of holding the phone, else the
     * same theme the other way, else the other theme. -1 if there is no picture at all
     */
    public static int choose(final String[] pictures, final boolean darkTheme, final boolean landscape) {
        final int wanted = (landscape ? DARK_LANDSCAPE : DARK_PORTRAIT) + (darkTheme ? 0 : 1);
        for (final int candidate : new int[]{wanted, wanted ^ 2, wanted ^ 1, wanted ^ 3}) {
            if (!pictures[candidate].isEmpty()) {
                return candidate;
            }
        }
        return -1;
    }

    /** Turned by 90 degrees: only sideways, when a portrait picture is used there, and when asked for */
    public static boolean turned(final int chosen, final boolean turn, final boolean landscape) {
        return turn && landscape && chosen < DARK_LANDSCAPE;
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
