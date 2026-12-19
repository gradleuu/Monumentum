package io.max.monumentum.feature.features.optigui;

import java.util.function.Consumer;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import opekope2.optigui.interaction.IBeforeInteractionBeginCallback;
import opekope2.optigui.interaction.Interaction;
import opekope2.optigui.internal.TextureReplacer;

final class OptiguiBridge {
  private OptiguiBridge() {}

  static void beforeRetexturing(Consumer<Screen> listener) {
    IBeforeInteractionBeginCallback.EVENT.register(listener::accept);
  }

  static void treatAsOpened(Identifier container, ClientPlayerEntity player) {
    TextureReplacer.handleScreenChange(null);
    Interaction.prepare(container, player, player.clientWorld, Hand.MAIN_HAND, null, null);
  }
}
