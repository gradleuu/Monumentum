package io.max.monumentum.client.mixin.item;

import io.max.monumentum.service.EquipmentService;
import io.max.monumentum.util.nbt.MonumentaNbt;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CrossbowItem.class)
public abstract class CrossbowItemMultiloadMixin {
  @Inject(method = "isCharged", at = @At("HEAD"), cancellable = true)
  private static void monumentum$allowChargeWithMultiLoadAmmo(
      ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
    if (!EquipmentService.isCurrentStack(EquipmentSlot.MAINHAND, stack)) return;
    if (EquipmentService.getLevel(EquipmentSlot.MAINHAND, "Multi-Load") <= 0) return;

    NbtCompound playerModified = MonumentaNbt.getNestedCompound(stack, "PlayerModified");
    if (playerModified != null && playerModified.getInt("RepeaterAmmo") > 0) {
      cir.setReturnValue(true);
    }
  }
}
