package io.max.monumentum.client.mixin;

import io.max.monumentum.feature.Hooks;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ClientPlayerEntity.class)
public abstract class ClientPlayerEntityMixin {
  @Redirect(
      method = "dropSelectedItem",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/entity/player/PlayerInventory;dropSelectedItem(Z)Lnet/minecraft/item/ItemStack;"))
  private ItemStack monumentum$keepOnDrop(PlayerInventory inventory, boolean entireStack) {
    ClientPlayerEntity player = (ClientPlayerEntity) (Object) this;
    return Hooks.KEEP_ON_DROP.any(listener -> listener.test(player))
        ? ItemStack.EMPTY
        : inventory.dropSelectedItem(entireStack);
  }
}
