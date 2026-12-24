package io.max.monumentum.feature.features.hidehud;

import static io.max.monumentum.feature.Trigger.HIDE_HELD_ITEM_TOOLTIP;

import io.max.monumentum.feature.Feature;
import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.feature.On;

@FeatureInfo(id = "hide_held_item_tooltip", enabledByDefault = false)
public final class HideHeldItemTooltipFeature extends Feature {
  @On(HIDE_HELD_ITEM_TOOLTIP)
  private boolean hide() {
    return true;
  }
}
