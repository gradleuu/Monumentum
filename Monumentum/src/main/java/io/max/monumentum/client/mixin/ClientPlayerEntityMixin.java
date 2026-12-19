package io.max.monumentum.client.mixin;

import io.max.monumentum.feature.features.multitool.MultitoolPredictionFeature;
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
  private ItemStack monumentum$keepMultitool(PlayerInventory inventory, boolean entireStack) {
    return MultitoolPredictionFeature.keepOnDrop((ClientPlayerEntity) (Object) this)
        ? ItemStack.EMPTY
        : inventory.dropSelectedItem(entireStack);
  }
}
