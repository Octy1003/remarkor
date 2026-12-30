package net.gsantner.markor.activity;

/**
 * An activity which can hide its header around the editor. The back button, Esc or F11 brings it back.
 */
public interface ZenModeHost {
    void setZenMode(boolean enabled);

    boolean isZenMode();

    /** Whether an editor is on screen and the zen mode option is not off */
    boolean canZenMode();

    /** The editor on screen, or null. For the keyboard shortcuts */
    DocumentEditAndViewFragment shownEditor();
}
