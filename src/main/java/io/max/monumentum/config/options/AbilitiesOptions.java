package io.max.monumentum.config.options;

import io.max.monumentum.config.HudFeatureOptions;

public class AbilitiesOptions extends HudFeatureOptions {
    public boolean horizontal = true;
    public int iconSize = 32;
    public int tenthsBelowSeconds = 9;
    public int iconGap;
    public boolean showPassives = true;
    public boolean showCooldownText = true;
    public boolean resizeWhenReady = false;
    public float readyFlashIntensity = 0f;

    public AbilitiesOptions() {
        anchorX = 0.5f;
        anchorY = 1f;
        offsetY = -73;
    }
}