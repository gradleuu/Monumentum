package io.max.monumentum.feature;

import static io.max.monumentum.Monumentum.LOGGER;

import io.max.monumentum.Monumentum;
import io.max.monumentum.util.Orasomn;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

public abstract class Feature {
  private final Identifier id;
  private final BooleanSupplier turnedOn;
  private final List<Runnable> subscriptions = new ArrayList<>();
  private volatile boolean brokenByError;

  protected Feature(String id, BooleanSupplier turnedOn) {
    this.id = new Identifier(Monumentum.MOD_ID, id);
    this.turnedOn = turnedOn;
  }

  /** The mod that must be loaded for the feature to start, if any. */
  protected @Nullable String requiredMod() {
    return null;
  }

  /** Runs once, even when the feature is off, so that it still works when turned on later. */
  protected void start() {}

  protected final <L> void on(Hook<L> hook, L listener) {
    subscriptions.add(() -> hook.add(this, listener));
  }

  protected final void onTick(Consumer<ClientPlayerEntity> code) {
    onTick(1, code);
  }

  protected final void onTick(int everyTicks, Consumer<ClientPlayerEntity> code) {
    subscriptions.add(
        () ->
            Orasomn.everyNTicks(
                everyTicks, player -> runOrDisableFeature("tick", () -> code.accept(player))));
  }

  /** Makes the subscriptions live. Not done in the constructor, as the feature may not start. */
  final void bind() {
    subscriptions.forEach(Runnable::run);
    try {
      start();
    } catch (RuntimeException e) {
      disable("start", e);
    }
  }

  public final Identifier id() {
    return id;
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

  // for hot paths that can't afford a lambda per call
  protected final void disable(String where, RuntimeException e) {
    brokenByError = true;
    LOGGER.error("Feature {} broke in {} and is switched off", id, where, e);
  }
}
