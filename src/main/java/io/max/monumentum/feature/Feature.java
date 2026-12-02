package io.max.monumentum.feature;

import static io.max.monumentum.Monumentum.LOGGER;

import io.max.monumentum.Monumentum;
import io.max.monumentum.config.FeatureOptions;
import io.max.monumentum.hud.MonumentumHud;
import io.max.monumentum.util.Ticker;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.Identifier;

public abstract class Feature {
  private final FeatureInfo info =
      Objects.requireNonNull(
          getClass().getAnnotation(FeatureInfo.class),
          () -> getClass().getName() + " needs @FeatureInfo");
  private final Identifier id = new Identifier(Monumentum.MOD_ID, info.id());
  private MonumentumHud hud;
  private Ticker ticker;
  private volatile boolean brokenByError;

  public final Identifier id() {
    return id;
  }

  private FeatureOptions raw() {
    return Monumentum.CONFIG.options(info.id(), info.options());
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

  protected final MonumentumHud hud() {
    return hud;
  }

  final void start(MonumentumHud hud, Ticker ticker) {
    this.hud = hud;
    this.ticker = ticker;
    try {
      hook();
    } catch (RuntimeException e) {
      disable("starting", e);
    }
  }

  protected abstract void hook();

  protected final boolean isTurnedOnAndNotBroken() {
    return !brokenByError && isTurnedOn();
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

  protected final void everyTickWhileInGame(String where, Consumer<ClientPlayerEntity> code) {
    everyNTicksWhileInGame(where, 1, code);
  }

  protected final void everyNTicksWhileInGame(
      String where, int everyTicks, Consumer<ClientPlayerEntity> code) {
    ticker.everyNTicks(everyTicks, player -> runOrDisableFeature(where, () -> code.accept(player)));
  }

  protected final void whenBecomesTrue(
      String where, Predicate<ClientPlayerEntity> condition, Runnable action) {
    ticker.whenBecomesTrue(
        player -> getOrDisableFeature(where, false, () -> condition.test(player)),
        () -> runOrDisableFeature(where, action));
  }

  // for hot paths that can't afford a lambda per call
  protected final void disable(String where, RuntimeException e) {
    brokenByError = true;
    LOGGER.error("Feature {} broke in {} and is switched off", id, where, e);
  }
}
