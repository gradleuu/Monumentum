package io.max.monumentum.service.equipment;

import java.util.Map;

import net.minecraft.item.ItemStack;

public record EquipmentData(ItemStack stack, Map<String, Integer> enchantments) {
  public static final EquipmentData EMPTY = new EquipmentData(ItemStack.EMPTY, Map.of());

  public EquipmentData {
    stack = stack.copy();
    enchantments = Map.copyOf(enchantments);
  }

  @Override
  public ItemStack stack() {
    return stack.copy();
  }

  public boolean matches(ItemStack other) {
    return ItemStack.areEqual(stack, other);
  }

  public int getLevel(String enchantment) {
    return enchantments.getOrDefault(enchantment, 0);
  }

  public boolean hasEnchant(String enchantment) {
    return getLevel(enchantment) > 0;
  }

  public boolean isEmpty() {
    return stack.isEmpty();
  }
}
