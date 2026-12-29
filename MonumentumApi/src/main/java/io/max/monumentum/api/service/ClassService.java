package io.max.monumentum.api.service;

import static io.max.monumentum.api.MonumentumApi.LOGGER;

import io.max.monumentum.api.ability.Ability;
import io.max.monumentum.api.ability.AbilityChange;
import io.max.monumentum.api.ability.AbilityChange.Kind;
import io.max.monumentum.api.ability.event.AbilityChangeCallback;
import io.max.monumentum.api.net.MessageRouter;
import io.max.monumentum.api.net.ServerMessage;
import io.max.monumentum.api.net.ServerMessage.AbilityState;
import io.max.monumentum.api.net.ServerMessage.AbilityUpdate;
import io.max.monumentum.api.net.ServerMessage.ClassUpdate;
import io.max.monumentum.api.playerclass.ClassApi;
import io.max.monumentum.api.playerclass.ClassInfo;
import io.max.monumentum.api.playerclass.event.ClassChangeCallback;
import io.max.monumentum.api.util.Countdown;
import io.max.monumentum.api.util.TickBatch;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

@ApiStatus.Internal
public final class ClassService implements ClassApi {
  private static final long GRACE_NANOS = 100_000_000L; // 2 ticks

  private record Pending(ServerMessage message, long atNanos) {}

  /** What {@link AbilityChange} reports. */
  private record Live(int charges, Optional<String> mode, boolean onCooldown, boolean active) {
    /** A little in the past, so that the server gets to say first that something has ended. */
    static Live of(Ability a, long now) {
      long t = now - GRACE_NANOS;
      return new Live(
          a.charges(), a.mode(), a.cooldown().isRunningAt(t), a.duration().isRunningAt(t));
    }
  }

  /** What {@link ClassChangeCallback} reports. */
  private record Fixed(String name, String className, int cooldownTicks, int maxCharges) {
    static List<Fixed> of(ClassInfo info) {
      return info.abilities().stream()
          .map(a -> new Fixed(a.name(), a.className(), a.cooldownTicks(), a.maxCharges()))
          .toList();
    }
  }

  private volatile ClassInfo info = ClassInfo.NONE;
  private Map<String, Live> published = Map.of();

  private ClassService() {}

  public static ClassService create(MessageRouter router) {
    ClassService service = new ClassService();
    TickBatch<Pending> batch = new TickBatch<>(service::onTick);
    batch.start();
    // a full class update replaces everything, including updates received earlier this tick
    router.subscribe(
        ClassUpdate.class, m -> batch.offerReplacing(new Pending(m, System.nanoTime())));
    router.subscribe(AbilityUpdate.class, m -> batch.offer(new Pending(m, System.nanoTime())));
    ClientPlayConnectionEvents.DISCONNECT.register(
        (handler, client) ->
            client.execute(
                () -> {
                  batch.clear();
                  service.publish(ClassInfo.NONE, System.nanoTime());
                }));
    return service;
  }

  private void onTick(List<Pending> batch) {
    ClassInfo next = info;
    for (Pending pending : batch) {
      if (pending.message() instanceof ClassUpdate update) {
        next = toClass(update.abilities(), pending.atNanos());
      } else if (pending.message() instanceof AbilityUpdate update) {
        next = with(next, update, pending.atNanos());
      }
    }
    long now = System.nanoTime();
    if (next != info || somethingEnded(now)) {
      publish(next, now);
    }
  }

  /** Whether a cooldown or duration ran out without the server saying so. */
  private boolean somethingEnded(long now) {
    for (Ability a : info.abilities()) {
      if (!Live.of(a, now).equals(published.get(a.name()))) {
        return true;
      }
    }
    return false;
  }

  private static ClassInfo toClass(List<AbilityState> states, long atNanos) {
    List<AbilityState> named = states.stream().filter(s -> !s.name().isBlank()).toList();
    if (named.isEmpty()) {
      return ClassInfo.NONE;
    }
    String className = className(named);
    Map<String, Ability> abilities = new LinkedHashMap<>();
    for (AbilityState s : named) {
      abilities.put(
          s.name(),
          new Ability(
              s.name(),
              s.className() == null || s.className().isBlank() ? className : s.className(),
              s.initialCooldown(),
              s.maxCharges(),
              orZero(s.initialDuration()),
              s.remainingCharges(),
              s.mode(),
              Countdown.of(s.remainingCooldown(), atNanos),
              Countdown.of(orZero(s.remainingDuration()), atNanos)));
    }
    return new ClassInfo(className, List.copyOf(abilities.values()));
  }

  /** The class name most abilities share. A tie goes to the name that sorts first. */
  private static String className(List<AbilityState> states) {
    Map<String, Long> counts =
        states.stream()
            .map(AbilityState::className)
            .filter(Objects::nonNull)
            .filter(n -> !n.isBlank())
            .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
    return counts.entrySet().stream()
        .max(
            Map.Entry.<String, Long>comparingByValue()
                .thenComparing(Map.Entry.comparingByKey(Comparator.reverseOrder())))
        .map(Map.Entry::getKey)
        .orElse(ClassInfo.UNKNOWN_NAME);
  }

  /** The update only has the live numbers, the fixed ones stay as the class update said. */
  private static ClassInfo with(ClassInfo info, AbilityUpdate update, long atNanos) {
    Ability old = info.ability(update.name()).orElse(null);
    if (old == null) {
      LOGGER.debug("Ignoring update of '{}', the player does not have it", update.name());
      return info;
    }
    int duration = orZero(update.initialDuration());
    Ability fresh =
        new Ability(
            old.name(),
            old.className(),
            old.cooldownTicks(),
            old.maxCharges(),
            duration > 0 ? duration : old.durationTicks(),
            update.remainingCharges(),
            update.mode(),
            Countdown.of(update.remainingCooldown(), atNanos),
            Countdown.of(orZero(update.remainingDuration()), atNanos));
    return new ClassInfo(
        info.name(), info.abilities().stream().map(a -> a == old ? fresh : a).toList());
  }

  private void publish(ClassInfo next, long now) {
    ClassInfo previous = info;
    Map<String, Live> live = new HashMap<>();
    List<AbilityChange> changes = new ArrayList<>();
    for (Ability a : next.abilities()) {
      Live current = Live.of(a, now);
      live.put(a.name(), current);
      Optional<Ability> before = previous.ability(a.name());
      int reduced =
          before.map(b -> b.cooldown().ticksAt(now) - a.cooldown().ticksAt(now)).orElse(0);
      Set<Kind> kinds = diff(published.get(a.name()), current, reduced);
      if (!kinds.isEmpty()) {
        changes.add(
            new AbilityChange(a.name(), before, Optional.of(a), kinds, Math.max(0, reduced)));
      }
    }
    for (Ability gone : previous.abilities()) {
      if (!next.has(gone.name())) {
        changes.add(
            new AbilityChange(
                gone.name(), Optional.of(gone), Optional.empty(), EnumSet.of(Kind.REMOVED), 0));
      }
    }
    // everything is in place before the first listener looks
    published = live;
    info = next;

    if (!next.name().equals(previous.name()) || !Fixed.of(next).equals(Fixed.of(previous))) {
      tell("Class", () -> ClassChangeCallback.EVENT.invoker().onChange(previous, next));
    }
    for (AbilityChange change : changes) {
      tell(change.name(), () -> AbilityChangeCallback.EVENT.invoker().onChange(change));
    }
  }

  private static void tell(String what, Runnable listeners) {
    try {
      listeners.run();
    } catch (RuntimeException e) {
      LOGGER.error("{} listener failed", what, e);
    }
  }

  private static Set<Kind> diff(@Nullable Live old, Live now, int cooldownReducedTicks) {
    if (old == null) {
      return EnumSet.of(Kind.ADDED);
    }
    EnumSet<Kind> kinds = EnumSet.noneOf(Kind.class);
    if (old.charges() != now.charges()) {
      kinds.add(Kind.CHARGES);
    }
    if (!old.mode().equals(now.mode())) {
      kinds.add(Kind.MODE);
    }
    if (old.active() != now.active()) {
      kinds.add(now.active() ? Kind.ACTIVATED : Kind.DEACTIVATED);
    }
    if (old.onCooldown() != now.onCooldown()) {
      kinds.add(now.onCooldown() ? Kind.COOLDOWN_STARTED : Kind.COOLDOWN_ENDED);
    }
    if (cooldownReducedTicks > 0) {
      kinds.add(Kind.COOLDOWN_REDUCED);
    }
    return kinds;
  }

  private static int orZero(@Nullable Integer value) {
    return value == null ? 0 : value;
  }

  @Override
  public ClassInfo current() {
    return info;
  }
}
