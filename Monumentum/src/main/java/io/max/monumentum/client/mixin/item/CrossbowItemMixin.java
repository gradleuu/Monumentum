package io.max.monumentum.client.mixin.item;

import io.max.monumentum.feature.Trigger;
import io.max.monumentum.feature.Triggers;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CrossbowItem.class)
public abstract class CrossbowItemMixin {
  @Inject(method = "isCharged", at = @At("HEAD"), cancellable = true)
  private static void monumentum$charged(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
    if (Triggers.any(Trigger.CROSSBOW_CHARGED, stack)) {
      cir.setReturnValue(true);
    }
  }
}
