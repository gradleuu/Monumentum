package io.max.monumentum.feature;

import io.max.monumentum.Monumentum;

public final class TeamRemovalFixFeature extends Feature {
  public TeamRemovalFixFeature() {
    super("team_removal_fix", () -> Monumentum.CONFIG.misc.teamRemovalFix);
    on(Hooks.SKIP_TEAM_REMOVAL, (current, removedFrom) -> current != removedFrom);
  }
}
