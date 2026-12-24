package io.max.monumentum.feature.features.hidehud;

import static io.max.monumentum.feature.Trigger.HIDE_ACTION_BAR;

import io.max.monumentum.feature.Feature;
import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.feature.On;

@FeatureInfo(id = "hide_action_bar", enabledByDefault = false)
public final class HideActionBarFeature extends Feature {
  @On(HIDE_ACTION_BAR)
  private boolean hide() {
    return true;
  }
}
