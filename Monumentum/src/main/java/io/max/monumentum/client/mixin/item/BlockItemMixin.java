package io.max.monumentum.client.mixin.item;

import io.max.monumentum.feature.Trigger;
import io.max.monumentum.feature.Triggers;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
public abstract class BlockItemMixin {
  @Redirect(
      method = "place*",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;decrement(I)V"))
  private void monumentum$preserveFirmamentStack(
      ItemStack stack, int amount, ItemPlacementContext context) {
    if (context.getWorld().isClient && Triggers.first(Trigger.PLACEMENT_PREVIEW, stack) != null) {
      return;
    }

    stack.decrement(amount);
  }

  @Inject(method = "getPlacementState", at = @At("RETURN"), cancellable = true)
  private void monumentum$replaceFirmamentPreview(
      ItemPlacementContext context, CallbackInfoReturnable<BlockState> cir) {
    if (!context.getWorld().isClient || cir.getReturnValue() == null) {
      return;
    }

    Block preview = Triggers.first(Trigger.PLACEMENT_PREVIEW, context.getStack());
    if (preview != null) {
      cir.setReturnValue(preview.getDefaultState());
    }
  }
}
