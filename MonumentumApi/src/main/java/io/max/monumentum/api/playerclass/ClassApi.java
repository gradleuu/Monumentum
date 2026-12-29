package io.max.monumentum.api.playerclass;

import io.max.monumentum.api.ability.Ability;
import java.util.Optional;

public interface ClassApi {
  /**
   * Gives the player's class together with its abilities.
   *
   * @apiNote
   *     <p>The result never changes after you get it, except that the abilities' remaining times
   *     count down. You get the same object until the server says something new, so {@code ==} tells
   *     you whether you have to redo anything.
   * @return the class, never {@code null}. It is {@link ClassInfo#NONE} until the server has said
   *     which class the player has, and after the player disconnects. Changing shard does not reset
   *     it.
   */
  ClassInfo current();

  /**
   * Shortcut for {@link ClassInfo#ability(String)} of {@link #current()}.
   *
   * @param name the ability's name, like {@code "Swiftness"}
   * @return the ability, or empty if the player does not have it
   */
  default Optional<Ability> ability(String name) {
    return current().ability(name);
  }
}
