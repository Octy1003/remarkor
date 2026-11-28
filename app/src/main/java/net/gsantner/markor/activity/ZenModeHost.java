package net.gsantner.markor.activity;

/**
 * An activity which can hide its header around the editor. The back button brings it back.
 */
public interface ZenModeHost {
    void setZenMode(boolean enabled);
}
