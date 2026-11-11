package io.max.monumentum.util.nbt;

import net.minecraft.item.ItemStack;

public final class LoreEnchantmentsHelper {
  private LoreEnchantmentsHelper() {}

  public static int getEnchantmentLevel(ItemStack stack, String enchantmentName) {
    return MonumentaEnchantmentParser.getLevel(stack, enchantmentName);
  }

  public static int parseRomanLevel(String numeral) {
    return MonumentaEnchantmentParser.parseRomanLevel(numeral);
  }
}
