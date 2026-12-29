package io.max.monumentum.api.status;

import io.max.monumentum.api.util.Countdown;
import org.jetbrains.annotations.ApiStatus;

/**
 * States/Statuses of the player.
 *
 * @apiNote
 *     <p>This never changes after you get it, except that the time left counts down by itself. When
 *     the server tells something new, you get a new object.
 */
public final class PlayerStatus {
  public static final PlayerStatus NONE = new PlayerStatus(0, System.nanoTime());

  private final int silenceTicks;
  private final Countdown silence;

  @ApiStatus.Internal
  public PlayerStatus(int silenceTicks, long nowNanos) {
    this.silenceTicks = Math.max(0, silenceTicks);
    this.silence = Countdown.of(silenceTicks, nowNanos);
  }

  /**
   * How long the silence was when the server last told about it, for drawing how much is left.
   *
   * @return the ticks, {@code 0} when the player was not silenced
   */
  public int initialSilenceTicks() {
    return silenceTicks;
  }

  /**
   * How many game ticks (20 per second) the player stays silenced.
   *
   * @return the ticks left, {@code 0} when the player is not silenced
   */
  public int silenceRemainingTicks() {
    return silence.ticks();
  }

  /**
   * How much of the silence is left, for drawing. Smoother than dividing the ticks.
   *
   * @return from {@code 1} when it has just started to {@code 0} when the player is not silenced
   */
  public float silenceFraction() {
    return silence.fraction(silenceTicks);
  }

  /**
   * @return {@code true} if the player is silenced right now
   */
  public boolean isSilenced() {
    return silenceRemainingTicks() > 0;
  }

  @Override
  public String toString() {
    return "PlayerStatus[silence=" + silenceRemainingTicks() + "]";
  }
}
