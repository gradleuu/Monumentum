package io.max.monumentum.util;

public final class ResetTimers {
  private static final long DAY_ANCHOR_EPOCH_SECONDS = 1797094800L;
  private static final long WEEK_ANCHOR_EPOCH_SECONDS = 1797613200L;
  private static final long DAY_SECONDS = 86_400L;
  private static final long WEEK_SECONDS = 7 * DAY_SECONDS;

  private ResetTimers() {}

  public static String untilNextDay() {
    return format(secondsUntilNext(DAY_ANCHOR_EPOCH_SECONDS, DAY_SECONDS));
  }

  public static String untilNextWeek() {
    return format(secondsUntilNext(WEEK_ANCHOR_EPOCH_SECONDS, WEEK_SECONDS));
  }

  private static long secondsUntilNext(long anchorEpochSeconds, long periodSeconds) {
    long nowSeconds = System.currentTimeMillis() / 1000L;
    long elapsed = nowSeconds - anchorEpochSeconds;
    long periodsElapsed = Math.floorDiv(elapsed, periodSeconds);
    long next = anchorEpochSeconds + (periodsElapsed + 1) * periodSeconds;
    return next - nowSeconds;
  }

  public static String format(long secondsUntil) {
    if (secondsUntil < 0) {
      secondsUntil = 0;
    }
    long days = secondsUntil / DAY_SECONDS;
    long hours = (secondsUntil % DAY_SECONDS) / 3600;
    long minutes = (secondsUntil % 3600) / 60;
    long seconds = secondsUntil % 60;

    if (days > 0) {
      return days + "d " + hours + "h";
    }
    if (hours > 0) {
      return hours + "h " + minutes + "m";
    }
    if (minutes > 0) {
      return minutes + "m " + seconds + "s";
    }
    return seconds + "s";
  }
}
