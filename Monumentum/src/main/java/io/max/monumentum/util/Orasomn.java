package io.max.monumentum.util;

import static io.max.monumentum.Monumentum.LOGGER;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.network.ClientPlayerEntity;

public final class Orasomn {
  private static final class Task {
    private final int everyTicks;
    private final Consumer<ClientPlayerEntity> code;
    private int ticksSinceRun;

    private Task(int everyTicks, Consumer<ClientPlayerEntity> code) {
      this.everyTicks = everyTicks;
      this.code = code;
    }

    private void tick(ClientPlayerEntity player) {
      if (++ticksSinceRun >= everyTicks) {
        ticksSinceRun = 0;
        code.accept(player);
      }
    }
  }

  private static final List<Task> TASKS = new CopyOnWriteArrayList<>();
  private static final long DAY_ANCHOR_EPOCH_SECONDS = 1797094800L;
  private static final long WEEK_ANCHOR_EPOCH_SECONDS = 1797613200L;
  private static final long DAY_SECONDS = 86_400L;
  private static final long WEEK_SECONDS = 7 * DAY_SECONDS;

  private Orasomn() {}

  public static void start() {
    ClientTickEvents.END_CLIENT_TICK.register(
        client -> {
          ClientPlayerEntity player = client.player;
          boolean inGame = player != null && client.world != null;
          for (Task task : TASKS) {
            try {
              if (inGame) {
                task.tick(player);
              } else {
                task.ticksSinceRun = 0;
              }
            } catch (RuntimeException e) {
              LOGGER.error("An in-game tick task failed", e);
            }
          }
        });
  }

  public static void everyNTicks(int everyTicks, Consumer<ClientPlayerEntity> code) {
    TASKS.add(new Task(Math.max(1, everyTicks), code));
  }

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

  public static String stopwatch(long nanos) {
    long hundredths = nanos / 10_000_000L;
    long seconds = hundredths / 100;
    String rest = String.format(Locale.ROOT, "%02d.%02d", seconds % 60, hundredths % 100);
    long minutes = seconds / 60;
    return minutes < 60
        ? minutes + ":" + rest
        : String.format(Locale.ROOT, "%d:%02d:%s", minutes / 60, minutes % 60, rest);
  }

  private static long secondsUntilNext(long anchorEpochSeconds, long periodSeconds) {
    long now = System.currentTimeMillis() / 1000L;
    long periodsElapsed = Math.floorDiv(now - anchorEpochSeconds, periodSeconds);
    return anchorEpochSeconds + (periodsElapsed + 1) * periodSeconds - now;
  }
}
