package io.max.monumentum.feature;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import org.jetbrains.annotations.Nullable;

/**
 * @param <L> what a listener looks like
 */
public final class Hook<L> {
  private record Listener<L>(Feature feature, L code) {}

  private final String name;
  private final List<Listener<L>> listeners = new ArrayList<>();

  Hook(String name) {
    this.name = name;
  }

  void add(Feature feature, L code) {
    listeners.add(new Listener<>(feature, code));
  }

  public void fire(Consumer<L> call) {
    for (Listener<L> listener : listeners) {
      ask(
          listener,
          code -> {
            call.accept(code);
            return null;
          });
    }
  }

  /** Whether any listener says yes */
  public boolean any(Function<L, Boolean> call) {
    boolean any = false;
    for (Listener<L> listener : listeners) {
      any |= Boolean.TRUE.equals(ask(listener, call));
    }
    return any;
  }

  /** The first answer that isn't null */
  public @Nullable <R> R first(Function<L, R> call) {
    for (Listener<L> listener : listeners) {
      R result = ask(listener, call);
      if (result != null) {
        return result;
      }
    }
    return null;
  }

  public <T> T chain(T value, BiFunction<L, T, T> call) {
    for (Listener<L> listener : listeners) {
      T current = value;
      T next = ask(listener, code -> call.apply(code, current));
      if (next != null) {
        value = next;
      }
    }
    return value;
  }

  private @Nullable <R> R ask(Listener<L> listener, Function<L, R> call) {
    Feature feature = listener.feature();
    if (!feature.isTurnedOnAndNotBroken()) {
      return null;
    }
    try {
      return call.apply(listener.code());
    } catch (RuntimeException e) {
      feature.disable(name, e);
      return null;
    }
  }
}
