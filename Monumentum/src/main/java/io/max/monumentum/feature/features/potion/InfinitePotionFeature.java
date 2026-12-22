package io.max.monumentum.feature.features.potion;

import static io.max.monumentum.feature.Trigger.KEEP_THROWN;

import io.max.monumentum.feature.Feature;
import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.feature.On;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.ItemStack;

@FeatureInfo(id = "infinite_potion_display")
public final class InfinitePotionFeature extends Feature {
  @On(KEEP_THROWN)
  private boolean infinite(ItemStack potion) {
    return potion.getCount() == 1 && EnchantmentHelper.getLevel(Enchantments.INFINITY, potion) > 0;
  }
}
