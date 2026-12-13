package io.max.monumentum.client.mixin;

import io.max.monumentum.client.event.TablistHeaderCallback;
import io.max.monumentum.feature.type.TablistFeature;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerListHud.class)
public abstract class PlayerListHudMixin {
  @Inject(method = "setHeader", at = @At("TAIL"))
  private void monumentum$onSetHeader(@Nullable Text header, CallbackInfo ci) {
    TablistHeaderCallback.EVENT.invoker().onHeader(header);
  }

  @Inject(method = "render", at = @At("HEAD"), cancellable = true)
  private void monumentum$onRender(
      DrawContext context,
      int scaledWindowWidth,
      Scoreboard scoreboard,
      @Nullable ScoreboardObjective objective,
      CallbackInfo ci) {
    int scaledHeight = MinecraftClient.getInstance().getWindow().getScaledHeight();
    if (TablistFeature.render(context, scaledWindowWidth, scaledHeight, scoreboard, objective)) {
      ci.cancel();
    }
  }
}
