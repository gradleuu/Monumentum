package io.max.monumentum.util;

import java.util.Locale;

public final class EffectFormat {
  private EffectFormat() {}

  public static String power(double power, boolean percentage) {
    double rounded = Math.round(power * 10) / 10.0;
    String number =
        rounded == Math.rint(rounded)
            ? String.valueOf((long) rounded)
            : String.format(Locale.ROOT, "%.1f", rounded);
    return percentage ? number + "%" : number;
  }

  public static String time(int ticks) {
    return ResetTimers.format((ticks + 19) / 20);
  }
}
