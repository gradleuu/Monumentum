package io.max.monumentum.api.strike;

public interface StrikeApi {
  /**
   * Gives the current chest numbers.
   *
   * @implNote
   *     <p>The result never changes after you get it.
   * @return The current number, never {@code null}. It is {@link StrikeChests#NONE} when the
   *     server hasn't sent anything for the place the player is in. That isn't always a strike. The
   *     numbers usually arrive right as the world does.
   */
  StrikeChests chests();
}
