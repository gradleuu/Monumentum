package io.max.monumentum.client.mixin;

import io.max.monumentum.feature.BlockBreaks;
import io.max.monumentum.feature.ChestLoots;
import io.max.monumentum.feature.Hooks;
import net.minecraft.client.network.ClientCommonNetworkHandler;
import net.minecraft.network.packet.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientCommonNetworkHandler.class)
public abstract class ClientCommonNetworkHandlerMixin {
  @Inject(method = "sendPacket", at = @At("HEAD"))
  private void monumentum$packetSent(Packet<?> packet, CallbackInfo ci) {
    BlockBreaks.packetSent(packet);
    ChestLoots.packetSent(packet);
    Hooks.PACKET_SENT.fire(listener -> listener.accept(packet));
  }
}
