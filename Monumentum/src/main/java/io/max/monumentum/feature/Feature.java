package io.max.monumentum.feature;

import static io.max.monumentum.Monumentum.LOGGER;

import io.max.monumentum.Monumentum;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.util.Identifier;

public abstract class Feature {
  private final FeatureInfo info =
      Objects.requireNonNull(
          getClass().getAnnotation(FeatureInfo.class),
          () -> getClass().getName() + " needs @FeatureInfo");
  private final Identifier id = new Identifier(Monumentum.MOD_ID, info.id());
  private final BooleanSupplier turnedOn = Monumentum.CONFIG.toggleOf(info.id());
  private volatile boolean brokenByError;

  public final Identifier id() {
    return id;
  }

  final FeatureInfo info() {
    return info;
  }

  public final boolean isTurnedOn() {
    return turnedOn.getAsBoolean();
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
}
