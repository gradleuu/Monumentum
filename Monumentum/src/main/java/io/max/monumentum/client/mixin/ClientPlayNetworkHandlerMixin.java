package io.max.monumentum.client.mixin;

import io.max.monumentum.feature.BlockBreaks;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.PlayerActionResponseS2CPacket;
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
}
