package io.max.monumentum.feature;

import io.max.monumentum.Monumentum;

public final class HideSpawnerEntitiesFeature extends Feature {
  public HideSpawnerEntitiesFeature() {
    super("hide_spawner_entities", () -> Monumentum.CONFIG.misc.hideSpawnerEntities);
    on(Hooks.HIDE_SPAWNER_ENTITIES, () -> true);
  }
}
