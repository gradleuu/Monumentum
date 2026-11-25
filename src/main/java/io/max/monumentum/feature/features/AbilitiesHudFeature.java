package io.max.monumentum.feature.features;

import io.max.monumentum.Monumentum;
import io.max.monumentum.api.MonumentumApi;
import io.max.monumentum.api.ability.AbilityChange.Kind;
import io.max.monumentum.api.ability.event.AbilityChangeCallback;
import io.max.monumentum.api.playerclass.AbilityInfo;
import io.max.monumentum.api.playerclass.event.ClassChangeCallback;
import io.max.monumentum.config.options.AbilitiesOptions;
import io.max.monumentum.feature.HudFeature;
import io.max.monumentum.hud.AbilityBar;
import io.wispforest.owo.ui.core.Component;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public final class AbilitiesHudFeature extends HudFeature {
  private static final Supplier<AbilitiesOptions> OPTIONS = () -> Monumentum.CONFIG.get().abilities;

  private final Map<String, Long> readyAtNanos = new ConcurrentHashMap<>();
  private AbilityBar bar;
  private int lastLayout;

  public AbilitiesHudFeature() {
    super("abilities", OPTIONS);
  }

  @Override
  protected void listenForChanges() {
    ClassChangeCallback.EVENT.register((previous, current) -> requestRedraw());
    AbilityChangeCallback.EVENT.register(
        change -> {
          if (change.has(Kind.COOLDOWN_ENDED)) {
            readyAtNanos.put(change.name(), System.nanoTime());
          }
        });
    ClientTickEvents.END_CLIENT_TICK.register(
        client -> {
          AbilitiesOptions o = OPTIONS.get();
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
    bar = new AbilityBar(OPTIONS, readyAtNanos);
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
    boolean passives = OPTIONS.get().showPassives;
    return MonumentumApi.playerClass().current().abilities().stream()
        .filter(a -> passives || a.cooldownTicks() > 0 || a.maxCharges() > 0)
        .toList();
  }
}
