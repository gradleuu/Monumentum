package io.max.monumentum.client.mixin;

import io.max.monumentum.feature.features.optigui.OptiguiMonumentaFixFeature;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.slot.SlotActionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerInteractionManager.class)
public abstract class ClientPlayerInteractionManagerMixin {
  @Inject(method = "clickSlot", at = @At("HEAD"))
  private void monumentum$rememberContainerItem(
      int syncId, int slotId, int button, SlotActionType action, PlayerEntity player, CallbackInfo ci) {
    OptiguiMonumentaFixFeature.onSlotClicked(player.currentScreenHandler, slotId, button, action);
  }
}
