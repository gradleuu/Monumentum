package io.max.monumentum.util;

public final class Teal {
  private static final long DAY_ANCHOR_EPOCH_SECONDS = 1797094800L;
  private static final long WEEK_ANCHOR_EPOCH_SECONDS = 1797613200L;
  private static final long DAY_SECONDS = 86_400L;
  private static final long WEEK_SECONDS = 7 * DAY_SECONDS;

  private Teal() {}

  public static String untilNextDay() {
    return seconds(secondsUntilNext(DAY_ANCHOR_EPOCH_SECONDS, DAY_SECONDS));
  }

  public static String untilNextWeek() {
    return seconds(secondsUntilNext(WEEK_ANCHOR_EPOCH_SECONDS, WEEK_SECONDS));
  }

  public static String ticks(int ticks) {
    return seconds((ticks + 19) / 20);
  }

  public static String seconds(long seconds) {
    if (seconds < 0) {
      seconds = 0;
    }
    long days = seconds / DAY_SECONDS;
    long hours = (seconds % DAY_SECONDS) / 3600;
    long minutes = (seconds % 3600) / 60;
    long rest = seconds % 60;

    if (days > 0) {
      return days + "d " + hours + "h";
    }
    if (hours > 0) {
      return hours + "h " + minutes + "m";
    }
    if (minutes > 0) {
      return minutes + "m " + rest + "s";
    }
    return rest + "s";
  }

  private static long secondsUntilNext(long anchorEpochSeconds, long periodSeconds) {
    long now = System.currentTimeMillis() / 1000L;
    long periodsElapsed = Math.floorDiv(now - anchorEpochSeconds, periodSeconds);
    return anchorEpochSeconds + (periodsElapsed + 1) * periodSeconds - now;
  }
}
