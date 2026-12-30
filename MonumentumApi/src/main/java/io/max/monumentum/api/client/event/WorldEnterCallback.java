package io.max.monumentum.api.client.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import org.jetbrains.annotations.ApiStatus;

/**
 * Called when the player joins or is sent to another world, even one with the same name as before.
 * Not called for a respawn after dying in the same world.
 */
@ApiStatus.Internal
@FunctionalInterface
public interface WorldEnterCallback {
  Event<WorldEnterCallback> EVENT =
      EventFactory.createArrayBacked(
          WorldEnterCallback.class,
          listeners ->
              () -> {
                for (WorldEnterCallback l : listeners) {
                  l.onWorldEnter();
                }
              });

  void onWorldEnter();
}
