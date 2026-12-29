package io.max.monumentum.api.playerclass;

import io.max.monumentum.api.ability.Ability;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * The player's class, and the abilities the player has.
 *
 * @apiNote
 *     <p>The server does not send the class name by itself. It is worked out from the abilities:
 *     the class name most of them share. If no ability has a class name, the name is {@value
 *     #UNKNOWN_NAME}.
 *     <p>The list is not every skill of the class. The server only sends abilities that have a
 *     cooldown or charges, plus a few special passive ones.
 * @param name the class name, like {@code "Scout"}, or {@value #UNKNOWN_NAME}
 * @param abilities the abilities, in the order the server sent them. No two have the same name.
 */
public record ClassInfo(String name, List<Ability> abilities) {
  public static final String UNKNOWN_NAME = "unknown";
  public static final ClassInfo NONE = new ClassInfo("none", List.of());

  public ClassInfo {
    Objects.requireNonNull(name, "name");
    abilities = List.copyOf(abilities);
  }

  /**
   * @param name the ability's name, like {@code "Swiftness"}
   * @return the ability, or empty if the player does not have it
   */
  public Optional<Ability> ability(String name) {
    return abilities.stream().filter(a -> a.name().equals(name)).findFirst();
  }

  /**
   * @param name the ability's name, like {@code "Swiftness"}
   * @return {@code true} if the player has this ability, and the server sends it
   */
  public boolean has(String name) {
    return ability(name).isPresent();
  }

  /**
   * @return the class as one of the known ones, or empty if {@link #name()} is not one of them
   */
  public Optional<PlayerClass> playerClass() {
    return PlayerClass.fromServerName(name);
  }

  /**
   * Works out the specialization from its two abilities.
   *
   * @return the specialization. Empty if the player has not picked one, has neither of its
   *     abilities, or the server does not send them.
   */
  public Optional<Specialization> specialization() {
    return playerClass()
        .flatMap(
            c ->
                c.specializations().stream()
                    .filter(s -> has(s.firstAbility()) || has(s.secondAbility()))
                    .findFirst());
  }

  /**
   * @return {@code true} if this is {@link #NONE}: before the server has said anything, when it sends
   *     no abilities, and after the player disconnects
   */
  public boolean isNone() {
    return NONE.equals(this);
  }
}
