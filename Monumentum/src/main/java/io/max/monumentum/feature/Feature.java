package io.max.monumentum.feature;

import static io.max.monumentum.Monumentum.LOGGER;

import io.max.monumentum.Monumentum;
import io.max.monumentum.config.FeatureOptions;
import io.max.monumentum.config.HudFeatureOptions;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.util.Identifier;

public abstract class Feature {
  private final FeatureInfo info =
      Objects.requireNonNull(
          getClass().getAnnotation(FeatureInfo.class),
          () -> getClass().getName() + " needs @FeatureInfo");
  private final Identifier id = new Identifier(Monumentum.MOD_ID, info.id());
  private final Consumer<FeatureOptions> defaults = this::applyDefaults;
  private volatile boolean brokenByError;

  public final Identifier id() {
    return id;
  }

  final FeatureInfo info() {
    return info;
  }

  private FeatureOptions raw() {
    return Monumentum.CONFIG.options(info.id(), info.options(), defaults);
  }

  @SuppressWarnings("unchecked")
  protected final <O extends FeatureOptions> O options() {
    return (O) raw();
  }

  public final boolean isTurnedOn() {
    return raw().enabled;
  }

  public final void setTurnedOn(boolean turnedOn) {
    Monumentum.CONFIG.edit(() -> raw().enabled = turnedOn);
  }

  protected final boolean isTurnedOnAndNotBroken() {
    if (!isTurnedOn()) {
      brokenByError = false;
      return false;
    }
    return !brokenByError;
  }

  protected final void runOrDisableFeature(String where, Runnable code) {
    if (!isTurnedOnAndNotBroken()) {
      return;
    }
    try {
      code.run();
    } catch (RuntimeException e) {
      disable(where, e);
    }
  }

  protected final <T> T getOrDisableFeature(String where, T fallback, Supplier<T> code) {
    if (!isTurnedOnAndNotBroken()) {
      return fallback;
    }
    try {
      return code.get();
    } catch (RuntimeException e) {
      disable(where, e);
      return fallback;
    }
  }

  // for hot paths that can't afford a lambda per call
  protected final void disable(String where, RuntimeException e) {
    brokenByError = true;
    LOGGER.error("Feature {} broke in {} and is switched off", id, where, e);
  }

  private void applyDefaults(FeatureOptions fresh) {
    fresh.enabled = info.enabledByDefault();
    if (fresh instanceof HudFeatureOptions hud) {
      hud.anchorX = info.anchor().x();
      hud.anchorY = info.anchor().y();
      hud.offsetX = info.anchor().offsetX();
      hud.offsetY = info.anchor().offsetY();
    }
  }
}
