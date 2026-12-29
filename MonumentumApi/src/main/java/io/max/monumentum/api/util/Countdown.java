package io.max.monumentum.api.util;

import org.jetbrains.annotations.ApiStatus;

/** Time left of something the server told us about once, which then runs out by itself. */
@ApiStatus.Internal
public final class Countdown {
  private static final long TICK_NANOS = 50_000_000L;

  /** Has already run out. */
  public static final Countdown NONE = new Countdown(0);

  private final long endsNanos;

  private Countdown(long endsNanos) {
    this.endsNanos = endsNanos;
  }

  public static Countdown of(int ticks, long nowNanos) {
    return ticks > 0 ? new Countdown(nowNanos + ticks * TICK_NANOS) : NONE;
  }

  /** Rounded up, so it is only {@code 0} when nothing is left. */
  public int ticks() {
    return ticksAt(System.nanoTime());
  }

  public int ticksAt(long nanos) {
    return (int) ((nanosLeft(nanos) + TICK_NANOS - 1) / TICK_NANOS);
  }

  public boolean isRunningAt(long nanos) {
    return nanosLeft(nanos) > 0;
  }

  /** How much is left of {@code fullTicks}, from 0 to 1. Not rounded to ticks. */
  public float fraction(int fullTicks) {
    return fullTicks <= 0
        ? 0
        : Math.min(1, (float) nanosLeft(System.nanoTime()) / (fullTicks * TICK_NANOS));
  }

  private long nanosLeft(long nanos) {
    return this == NONE ? 0 : Math.max(0, endsNanos - nanos);
  }
}
