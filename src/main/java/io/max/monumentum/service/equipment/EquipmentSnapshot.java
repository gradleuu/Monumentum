package io.max.monumentum.service.equipment;

import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

public final class EquipmentSnapshot {
  private static final EquipmentSlot[] SLOTS = {
    EquipmentSlot.HEAD,
    EquipmentSlot.CHEST,
    EquipmentSlot.LEGS,
    EquipmentSlot.FEET,
    EquipmentSlot.OFFHAND,
    EquipmentSlot.MAINHAND
  };

  public static final EquipmentSnapshot EMPTY = new EquipmentSnapshot(Map.of());

  private final Map<EquipmentSlot, EquipmentData> equipment;
  private final Map<String, Integer> enchantments;

  public EquipmentSnapshot(Map<EquipmentSlot, EquipmentData> equipment) {
    EnumMap<EquipmentSlot, EquipmentData> slotCopy = new EnumMap<>(EquipmentSlot.class);
    Map<String, Integer> totals = new HashMap<>();

    for (EquipmentSlot slot : SLOTS) {
      EquipmentData data = equipment.getOrDefault(slot, EquipmentData.EMPTY);
      slotCopy.put(slot, data);

      data.enchantments().forEach((name, level) -> totals.merge(name, level, Integer::sum));
    }

    this.equipment = Collections.unmodifiableMap(slotCopy);
    this.enchantments = Map.copyOf(totals);
  }

  public EquipmentData get(EquipmentSlot slot) {
    return equipment.getOrDefault(slot, EquipmentData.EMPTY);
  }

  public ItemStack getStack(EquipmentSlot slot) {
    return get(slot).stack();
  }

  public Map<String, Integer> getEnchantments(EquipmentSlot slot) {
    return get(slot).enchantments();
  }

  public Map<EquipmentSlot, EquipmentData> getEquipment() {
    return equipment;
  }

  public Map<String, Integer> getEnchantments() {
    return enchantments;
  }

  public int getLevel(EquipmentSlot slot, String enchantment) {
    return get(slot).getLevel(enchantment);
  }

  public int getLevel(String enchantment) {
    return enchantments.getOrDefault(enchantment, 0);
  }

  public boolean hasEnchant(String enchantment) {
    return getLevel(enchantment) > 0;
  }

  public boolean isEmpty() {
    for (EquipmentSlot slot : SLOTS) {
      if (!get(slot).isEmpty()) return false;
    }
    return true;
  }
}
