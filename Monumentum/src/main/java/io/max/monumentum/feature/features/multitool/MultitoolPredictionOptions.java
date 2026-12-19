package io.max.monumentum.feature.features.multitool;

import io.max.monumentum.config.FeatureOptions;

public class MultitoolPredictionOptions extends FeatureOptions {
  public Trigger trigger = Trigger.RIGHT_CLICK;

  public boolean autoSwap = true;

  public int revertAfterTicks = 20;

  public enum Trigger {
    RIGHT_CLICK,
    SWAP_HANDS,
    DROP,
    DISABLED
  }
}
