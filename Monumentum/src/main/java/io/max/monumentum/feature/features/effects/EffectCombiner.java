package io.max.monumentum.feature.features.effects;

import io.max.monumentum.config.MonumentumConfig.CombineMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

final class EffectCombiner {
  private static final double EPSILON = 1e-9;

  private EffectCombiner() {}

  static List<EffectRow> combine(List<EffectRow> rows, Map<String, ? extends CombineMode> overrides) {
    Map<String, List<EffectRow>> groups = new LinkedHashMap<>();
    for (EffectRow row : rows) {
      String key = row.name() + '\u0000' + row.percentage() + '\u0000' + row.hasPower();
      groups.computeIfAbsent(key, k -> new ArrayList<>()).add(row);
    }
    List<EffectRow> out = new ArrayList<>(groups.size());
    for (List<EffectRow> group : groups.values()) {
      EffectRow merged = group.size() == 1 ? group.get(0) : merge(group, overrides);
      if (merged != null) {
        out.add(merged);
      }
    }
    return out;
  }

  private static EffectRow merge(List<EffectRow> group, Map<String, ? extends CombineMode> overrides) {
    EffectRow first = group.get(0);
    if (!first.hasPower()) {
      // a status like Silence lasts as long as the longest one
      return copy(first, 0, first.positive(), longest(group), group.size());
    }

    CombineMode mode = modeFor(first.name(), first.percentage(), overrides);
    double scale = first.percentage() ? 100.0 : 1.0;
    double total = mode == CombineMode.ADDITIVE ? 0 : 1;
    for (EffectRow row : group) {
      double v = row.power() / scale;
      total =
          switch (mode) {
            case ADDITIVE -> total + v;
            case MULTIPLICATIVE -> total * (1 + v);
            case INVERSE_MULTIPLICATIVE -> total * (1 - v);
          };
    }
    double value =
        switch (mode) {
          case ADDITIVE -> total;
          case MULTIPLICATIVE -> total - 1;
          case INVERSE_MULTIPLICATIVE -> 1 - total;
        };
    value *= scale;
    if (Math.abs(value) < EPSILON) {
      return null;
    }
    // the total changes when the first part runs out
    return copy(first, value, value > 0, shortest(group), group.size());
  }

  static CombineMode modeFor(String name, boolean percentage, Map<String, ? extends CombineMode> overrides) {
    CombineMode override = overrides.get(name);
    if (override != null) {
      return override;
    }
    if (!percentage) {
      return CombineMode.ADDITIVE;
    }
    String lower = name.toLowerCase(Locale.ROOT);
    return lower.equals("resistance") || lower.endsWith(" resistance")
        ? CombineMode.INVERSE_MULTIPLICATIVE
        : CombineMode.MULTIPLICATIVE;
  }

  private static int shortest(List<EffectRow> group) {
    return group.stream()
        .filter(row -> !row.isInfinite())
        .mapToInt(EffectRow::ticks)
        .min()
        .orElse(EffectRow.INFINITE);
  }

  private static int longest(List<EffectRow> group) {
    return group.stream().anyMatch(EffectRow::isInfinite)
        ? EffectRow.INFINITE
        : group.stream().mapToInt(EffectRow::ticks).max().orElse(0);
  }

  private static EffectRow copy(
      EffectRow from, double power, boolean positive, int ticks, int stacks) {
    return new EffectRow(
        from.kind(),
        from.name(),
        power,
        from.percentage(),
        positive,
        ticks,
        from.level(),
        stacks);
  }
}
