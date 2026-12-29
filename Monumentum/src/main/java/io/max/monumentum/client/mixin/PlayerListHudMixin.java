package io.max.monumentum.client.mixin;

import io.max.monumentum.feature.Hooks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerListHud.class)
public abstract class PlayerListHudMixin {
  @Inject(method = "render", at = @At("HEAD"), cancellable = true)
  private void monumentum$onRender(
      DrawContext context,
      int scaledWindowWidth,
      Scoreboard scoreboard,
      @Nullable ScoreboardObjective objective,
      CallbackInfo ci) {
    int scaledHeight = MinecraftClient.getInstance().getWindow().getScaledHeight();
    if (Hooks.TABLIST_RENDER.any(
        listener -> listener.render(context, scaledWindowWidth, scaledHeight))) {
      ci.cancel();
    }
  }
}
