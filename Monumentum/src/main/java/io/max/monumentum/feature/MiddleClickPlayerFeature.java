package io.max.monumentum.feature;

import io.max.monumentum.Monumentum;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

public final class MiddleClickPlayerFeature extends Feature {
  public MiddleClickPlayerFeature() {
    super("middle_click_player", () -> Monumentum.CONFIG.players.middleClick);
    on(Hooks.PICK_PRESSED, this::picked);
  }

  private void picked(HitResult target) {
    if (target instanceof EntityHitResult hit && hit.getEntity() instanceof PlayerEntity player) {
      String command = Screen.hasShiftDown() ? "player details " : "ps ";
      MinecraftClient.getInstance()
          .player
          .networkHandler
          .sendChatCommand(command + player.getGameProfile().getName());
    }
  }
}
