package io.max.monumentum.feature;

import io.max.monumentum.Monumentum;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.ItemStack;

public final class InfinitePotionFeature extends Feature {
  public InfinitePotionFeature() {
    super("infinite_potion_display", () -> Monumentum.CONFIG.misc.infinitePotion);
    on(Hooks.KEEP_THROWN, this::isInfinite);
  }

  private boolean isInfinite(ItemStack potion) {
    return potion.getCount() == 1 && EnchantmentHelper.getLevel(Enchantments.INFINITY, potion) > 0;
  }
}
