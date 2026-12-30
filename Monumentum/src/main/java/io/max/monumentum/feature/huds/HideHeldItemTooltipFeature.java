package io.max.monumentum.feature.huds;

import io.max.monumentum.Monumentum;
import io.max.monumentum.feature.Feature;
import io.max.monumentum.feature.Hooks;

public final class HideHeldItemTooltipFeature extends Feature {
  public HideHeldItemTooltipFeature() {
    super("hide_held_item_tooltip", () -> Monumentum.CONFIG.misc.vanilla.hideHeldItemTooltip);
    on(Hooks.HIDE_HELD_ITEM_TOOLTIP, () -> true);
  }
}
