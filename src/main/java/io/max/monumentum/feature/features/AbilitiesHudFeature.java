package io.max.monumentum.feature.features;

import io.max.monumentum.api.MonumentumApi;
import io.max.monumentum.api.ability.AbilityChange.Kind;
import io.max.monumentum.api.ability.event.AbilityChangeCallback;
import io.max.monumentum.api.playerclass.AbilityInfo;
import io.max.monumentum.api.playerclass.event.ClassChangeCallback;
import io.max.monumentum.config.options.AbilitiesOptions;
import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.feature.type.GeneralGuiFeature;
import io.max.monumentum.hud.AbilityBar;
import io.wispforest.owo.ui.core.Component;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

@FeatureInfo(id = "abilities", options = AbilitiesOptions.class)
public final class AbilitiesHudFeature extends GeneralGuiFeature {
  private final Map<String, Long> readyAtNanos = new ConcurrentHashMap<>();
  private AbilityBar bar;
  private int lastLayout;

  @Override
  protected void listenForChanges() {
    ClassChangeCallback.EVENT.register((previous, current) -> requestRedraw());
    AbilityChangeCallback.EVENT.register(change -> {
      if (change.has(Kind.COOLDOWN_ENDED)) {
        readyAtNanos.put(change.name(), System.nanoTime());
      }
    });
    everyTickWhileInGame(
        "layout",
        player -> {
          AbilitiesOptions o = options();
          int layout = Objects.hash(shown().size(), o.iconSize, o.iconGap, o.horizontal);
          if (layout != lastLayout) {
            lastLayout = layout;
            requestRedraw();
          }
        });
  }

  @Override
  protected boolean hasSomethingToShow() {
    return !shown().isEmpty();
  }

  @Override
  public Component buildComponent() {
    bar = new AbilityBar(this::options, readyAtNanos);
    refresh();
    return bar;
  }

  @Override
  public void updateComponent(Component component) {
    refresh();
  }

  private void refresh() {
    bar.refresh(shown(), MonumentumApi.playerClass().current().name());
  }

  private List<AbilityInfo> shown() {
    AbilitiesOptions o = options();
    return MonumentumApi.playerClass().current().abilities().stream()
        .filter(a -> o.showPassives || a.cooldownTicks() > 0 || a.maxCharges() > 0)
        .toList();
  }
}
