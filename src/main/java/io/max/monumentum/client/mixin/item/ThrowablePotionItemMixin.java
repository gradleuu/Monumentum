package io.max.monumentum.client.mixin.item;

import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ThrowablePotionItem;
import net.minecraft.util.Hand;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ThrowablePotionItem.class)
public abstract class ThrowablePotionItemMixin {
  @Redirect(
      method = "use",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;decrement(I)V"))
  private void monumentum$preserveInfinitePotionDisplay(
      ItemStack stack, int amount, World world, PlayerEntity user, Hand hand) {
    if (world.isClient
        && stack.getCount() == 1
        && EnchantmentHelper.getLevel(Enchantments.INFINITY, stack) > 0) {
      return;
    }

    stack.decrement(amount);
  }
}
