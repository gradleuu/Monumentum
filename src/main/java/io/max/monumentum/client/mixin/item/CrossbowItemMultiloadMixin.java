package io.max.monumentum.client.mixin.item;

import io.max.monumentum.service.EquipmentService;
import io.max.monumentum.util.nbt.MonumentaNbt;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CrossbowItem.class)
public abstract class CrossbowItemMultiloadMixin {
  @Unique private static final String KEY = "RepeaterAmmo";
  @Unique private static final String ENCHANTMENT = "Multi-Load";
  @Unique private static final String NBT_PATH = "PlayerModified";

  @Inject(method = "isCharged", at = @At("HEAD"), cancellable = true)
  private static void monumentum$allowChargeWithMultiLoadAmmo(
      ItemStack stack, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
    if (EquipmentService.getLevel(EquipmentSlot.MAINHAND, ENCHANTMENT) <= 0) return;
    NbtCompound playerModified = MonumentaNbt.getNestedCompound(stack, NBT_PATH);
    if (playerModified != null && playerModified.getInt(KEY) > 0) {
      callbackInfoReturnable.setReturnValue(true);
    }
  }
}
