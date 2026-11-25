package io.max.monumentum.feature;

import static io.max.monumentum.Monumentum.LOGGER;

import io.max.monumentum.api.MonumentumApi;
import io.max.monumentum.feature.features.AbilitiesHudFeature;
import io.max.monumentum.feature.features.CrimsonContractSwitchReminderFeature;
import io.max.monumentum.feature.features.MultiloadHudFeature;
import io.max.monumentum.feature.features.StrikeChestsHudFeature;
import io.max.monumentum.hud.MonumentumHud;
import io.max.monumentum.util.Ticker;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;

public final class Features {
  private final MonumentumHud hud;
  private final Ticker ticker;
  private final Set<String> usedNames = new HashSet<>();

  private Features(MonumentumHud hud, Ticker ticker) {
    this.hud = hud;
    this.ticker = ticker;
  }

  public static void startAll(MonumentumHud hud, Ticker ticker) {
    Features all = new Features(hud, ticker);

    all.start(AbilitiesHudFeature::new);
    all.start(CrimsonContractSwitchReminderFeature::new);
    all.start(() -> new StrikeChestsHudFeature(MonumentumApi.strikes()));
    all.start(MultiloadHudFeature::new);
  }

  private void start(Supplier<Feature> createFeature) {
    Feature feature;
    try {
      feature = createFeature.get();
    } catch (RuntimeException | LinkageError e) {
      LOGGER.error("A feature can't be created", e);
      return;
    }
    try {
      if (!usedNames.add(feature.name)) {
        throw new IllegalStateException("the name " + feature.name + " is used twice");
      }
      feature.startFeature(hud, ticker);
    } catch (RuntimeException | LinkageError e) {
      LOGGER.error("Feature {} can't be started", feature.name, e);
    }
  }
}
