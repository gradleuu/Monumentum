package io.max.monumentum.api.client.mixin;

import io.max.monumentum.api.client.event.WorldEnterCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class ClientPlayNetworkHandlerMixin {
  @Inject(method = "onGameJoin", at = @At("TAIL"))
  private void monumentumApi$joined(GameJoinS2CPacket packet, CallbackInfo ci) {
    WorldEnterCallback.EVENT.invoker().onWorldEnter();
  }

  // Sent for another world, even one with the same name, and for a respawn after dying
  @Inject(
      method = "onPlayerRespawn",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/network/NetworkThreadUtils;forceMainThread("
                      + "Lnet/minecraft/network/packet/Packet;"
                      + "Lnet/minecraft/network/listener/PacketListener;"
                      + "Lnet/minecraft/util/thread/ThreadExecutor;)V",
              shift = At.Shift.AFTER))
  private void monumentumApi$worldEntered(PlayerRespawnS2CPacket packet, CallbackInfo ci) {
    ClientPlayerEntity player = MinecraftClient.getInstance().player;
    boolean sameWorldAfterDying =
        player != null
            && player.isDead()
            && player.getWorld().getRegistryKey() == packet.commonPlayerSpawnInfo().dimension();
    if (!sameWorldAfterDying) {
      WorldEnterCallback.EVENT.invoker().onWorldEnter();
    }
  }
}
