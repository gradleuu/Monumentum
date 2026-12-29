package io.max.monumentum.api.ability;

import io.max.monumentum.api.util.Countdown;
import java.util.Objects;
import java.util.Optional;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/**
 * One ability the player has: its fixed numbers, and what it is doing right now.
 *
 * @apiNote
 *     <p>This never changes after you get it, except that the remaining times count down by
 *     themselves. When the server tells us something new you get a new object, so don't keep this
 *     one for long.
 * @implNote Abilities have no ID, so tell them apart by {@link #name()}.
 */
public final class Ability {
  private final String name;
  private final String className;
  private final int cooldownTicks;
  private final int maxCharges;
  private final int durationTicks;
  private final int charges;
  private final Optional<String> mode;
  private final Countdown cooldown;
  private final Countdown duration;

  @ApiStatus.Internal
  public Ability(
      String name,
      String className,
      int cooldownTicks,
      int maxCharges,
      int durationTicks,
      int charges,
      @Nullable String mode,
      Countdown cooldown,
      Countdown duration) {
    this.name = Objects.requireNonNull(name, "name");
    this.className = Objects.requireNonNull(className, "className");
    this.cooldownTicks = Math.max(0, cooldownTicks);
    this.maxCharges = Math.max(0, maxCharges);
    this.durationTicks = Math.max(0, durationTicks);
    this.charges = charges;
    this.mode = Optional.ofNullable(mode).filter(m -> !m.isBlank());
    this.cooldown = cooldown;
    this.duration = duration;
  }

  /**
   * @return the ability's name, like {@code "Swiftness"}. Never empty.
   */
  public String name() {
    return name;
  }

  /**
   * @return the class this ability belongs to. If the server did not say, it is the player's class.
   */
  public String className() {
    return className;
  }

  /**
   * @return the full cooldown in game ticks (20 per second), with the player's bonuses. {@code 0}
   *     means no cooldown.
   */
  public int cooldownTicks() {
    return cooldownTicks;
  }

  /**
   * @return the most charges the ability can hold. {@code 0} means it has no charges.
   */
  public int maxCharges() {
    return maxCharges;
  }

  /**
   * @return how long the ability runs in total when activated, in game ticks. {@code 0} if it does
   *     not run for a while, or the server did not say.
   */
  public int durationTicks() {
    return durationTicks;
  }

  /**
   * @return how many charges the ability has now. {@code 0} for an ability that has no charges.
   */
  public int charges() {
    return charges;
  }

  /**
   * @return the ability's current mode, if it has one. Monumenta decides what the modes are.
   */
  public Optional<String> mode() {
    return mode;
  }

  /**
   * @return {@code true} if there is nothing to use: the ability has no cooldown and no charges
   */
  public boolean isPassive() {
    return cooldownTicks == 0 && maxCharges == 0;
  }

  /**
   * @return {@code true} if the number of charges is worth showing. An ability with a cooldown and
   *     a single charge does not count, as that is just a normal ability.
   */
  public boolean hasCharges() {
    return maxCharges > 1 || maxCharges == 1 && cooldownTicks == 0;
  }

  /**
   * @apiNote Does not look at whether the player is silenced, see {@link
   *     io.max.monumentum.api.status.PlayerStatus#isSilenced()}.
   * @return {@code true} if the ability can be used now: it has a charge left, or is off cooldown
   *     if it does not work with charges. Always {@code false} for a passive.
   */
  public boolean isReady() {
    return hasCharges() ? charges > 0 : !isPassive() && !isOnCooldown();
  }

  /**
   * How many game ticks (20 per second) of cooldown are left, counted from when the server last
   * told us.
   *
   * @apiNote Counts down by itself.
   * @return the ticks left, {@code 0} when the ability is not on cooldown
   */
  public int remainingCooldownTicks() {
    return cooldown.ticks();
  }

  /**
   * @return {@code true} if {@link #remainingCooldownTicks()} is more than {@code 0}
   */
  public boolean isOnCooldown() {
    return remainingCooldownTicks() > 0;
  }

  /**
   * How much of the cooldown is left, for drawing. Smoother than dividing the ticks.
   *
   * @return from {@code 1} when it has just started to {@code 0} when it is over
   */
  public float cooldownFraction() {
    return cooldown.fraction(cooldownTicks);
  }

  /**
   * How many game ticks (20 per second) the ability still runs, for abilities that last for a
   * while.
   *
   * @apiNote Counts down by itself.
   * @return the ticks left, {@code 0} when the ability is not running
   */
  public int remainingDurationTicks() {
    return duration.ticks();
  }

  /**
   * @return {@code true} if the ability is active, which means {@link #remainingDurationTicks()} is
   *     more than {@code 0}
   */
  public boolean isActive() {
    return remainingDurationTicks() > 0;
  }

  /**
   * How much of the duration is left, for drawing. Smoother than dividing the ticks.
   *
   * @return from {@code 1} when it has just started to {@code 0} when it is over, or when {@link
   *     #durationTicks()} is not known
   */
  public float durationFraction() {
    return duration.fraction(durationTicks);
  }

  @ApiStatus.Internal
  public Countdown cooldown() {
    return cooldown;
  }

  @ApiStatus.Internal
  public Countdown duration() {
    return duration;
  }

  @Override
  public String toString() {
    return "Ability["
        + name
        + " charges="
        + charges
        + "/"
        + maxCharges
        + " cd="
        + remainingCooldownTicks()
        + "/"
        + cooldownTicks
        + " dur="
        + remainingDurationTicks()
        + "/"
        + durationTicks
        + "]";
  }
}
