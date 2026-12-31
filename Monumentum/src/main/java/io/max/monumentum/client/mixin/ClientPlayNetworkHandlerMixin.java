package io.max.monumentum.client.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import io.max.monumentum.feature.BlockBreaks;
import io.max.monumentum.feature.Hooks;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.PlayerActionResponseS2CPacket;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.Team;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class ClientPlayNetworkHandlerMixin {
  @Inject(method = "onPlayerActionResponse", at = @At("TAIL"))
  private void monumentum$actionsAnswered(PlayerActionResponseS2CPacket packet, CallbackInfo ci) {
    BlockBreaks.answered(packet.sequence());
  }

  @WrapWithCondition(
      method = "onTeam",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/scoreboard/Scoreboard;removeScoreHolderFromTeam(Ljava/lang/String;Lnet/minecraft/scoreboard/Team;)V"))
  private boolean monumentum$canRemoveFromTeam(Scoreboard scoreboard, String name, Team team) {
    Team current = scoreboard.getScoreHolderTeam(name);
    return !Hooks.SKIP_TEAM_REMOVAL.any(listener -> listener.test(current, team));
  }
}
