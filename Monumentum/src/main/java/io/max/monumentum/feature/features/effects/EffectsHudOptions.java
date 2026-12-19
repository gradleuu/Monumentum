package io.max.monumentum.feature.features.effects;

import io.max.monumentum.config.HudFeatureOptions;
import io.max.monumentum.hud.HudBackground;
import java.util.LinkedHashMap;
import java.util.Map;

public class EffectsHudOptions extends HudFeatureOptions {
  public boolean combine = true;
  public boolean showStackCount = true;
  public boolean showVanillaEffects = false;
  public boolean hideHiddenVanillaEffects = true;
  public boolean alignRight = false;
  public HudBackground background = HudBackground.TRANSLUCENT;
  public int maxWidth = 200;

  public Map<String, CombineMode> combineModes = new LinkedHashMap<>();

  public EffectsHudOptions() {
    anchorX = 0f;
    anchorY = 0.45f;
    offsetX = 2;
    combineModes.put("Knockback Resistance", CombineMode.ADDITIVE);
    combineModes.put("Ability Cooldowns", CombineMode.INVERSE_MULTIPLICATIVE);
  }

  public enum CombineMode {
    // a + b
    ADDITIVE,
    // (1 + a)(1 + b) - 1
    MULTIPLICATIVE,
    // 1 - (1 - a)(1 - b)
    INVERSE_MULTIPLICATIVE
  }
}
