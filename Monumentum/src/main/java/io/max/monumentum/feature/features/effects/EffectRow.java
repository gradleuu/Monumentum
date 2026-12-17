package io.max.monumentum.feature.features.effects;

import io.max.monumentum.api.effect.Effect;

record EffectRow(
    Kind kind,
    String name,
    double power,
    boolean percentage,
    boolean positive,
    int ticks,
    int level,
    int stacks) {

  static final int INFINITE = -1;

  enum Kind {
    MONUMENTA,
    VANILLA
  }

  static EffectRow of(Effect effect) {
    double strength = Math.abs(effect.power());
    return new EffectRow(
        Kind.MONUMENTA,
        effect.name(),
        effect.positive() ? strength : -strength,
        effect.percentage(),
        effect.positive(),
        effect.remainingTicks(),
        0,
        1);
  }

  static EffectRow vanilla(String name, int level, boolean positive, int ticks) {
    return new EffectRow(Kind.VANILLA, name, 0, false, positive, ticks, level, 1);
  }

  EffectRow toWholeSeconds() {
    int rounded = isInfinite() ? INFINITE : (ticks + 19) / 20 * 20;
    return new EffectRow(kind, name, power, percentage, positive, rounded, level, stacks);
  }

  boolean hasPower() {
    return power != 0;
  }

  boolean isInfinite() {
    return ticks == INFINITE;
  }
}
