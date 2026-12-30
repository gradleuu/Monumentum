package io.max.monumentum.feature.huds;

import io.max.monumentum.Monumentum;
import io.max.monumentum.feature.Feature;
import io.max.monumentum.feature.Hooks;

public final class HideActionBarFeature extends Feature {
  public HideActionBarFeature() {
    super("hide_action_bar", () -> Monumentum.CONFIG.misc.vanilla.hideActionBar);
    on(Hooks.HIDE_ACTION_BAR, () -> true);
  }
}
