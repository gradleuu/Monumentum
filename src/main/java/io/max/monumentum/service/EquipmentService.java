package io.max.monumentum.service;

import io.max.monumentum.service.equipment.EquipmentData;
import io.max.monumentum.service.equipment.EquipmentSnapshot;
import io.max.monumentum.util.nbt.MonumentaEnchantmentParser;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

public final class EquipmentService {
  private static final EquipmentSlot[] SLOTS = {
    EquipmentSlot.HEAD,
    EquipmentSlot.CHEST,
    EquipmentSlot.LEGS,
    EquipmentSlot.FEET,
    EquipmentSlot.OFFHAND,
    EquipmentSlot.MAINHAND
  };

  public static final Event<EquipmentChanged> ON_CHANGED =
      EventFactory.createArrayBacked(
          EquipmentChanged.class,
          listeners ->
              (snapshot, changedSlots) -> {
                for (EquipmentChanged listener : listeners) {
                  listener.onEquipmentChanged(snapshot, changedSlots);
                }
              });

  private static EquipmentSnapshot snapshot = EquipmentSnapshot.EMPTY;
  private static ClientPlayerEntity trackedPlayer;
  private static boolean registered;
  private static boolean disconnected;

  private EquipmentService() {}

  public static void register() {
    if (registered) return;
    registered = true;

    ClientPlayConnectionEvents.DISCONNECT.register(
        (handler, client) -> {
          disconnected = true;
          reset();
        });
    ClientPlayConnectionEvents.JOIN.register(
        (handler, sender, client) -> {
          disconnected = false;
          if (client.player != null) update(client.player);
        });
    ClientTickEvents.END_CLIENT_TICK.register(
        client -> {
          if (client.player == null || disconnected) {
            reset();
            return;
          }

          update(client.player);
        });
  }

  public static EquipmentSnapshot getSnapshot() {
    return snapshot;
  }

  public static EquipmentData get(EquipmentSlot slot) {
    return snapshot.get(slot);
  }

  public static ItemStack getStack(EquipmentSlot slot) {
    return snapshot.getStack(slot);
  }

  public static Map<String, Integer> getEnchantments(EquipmentSlot slot) {
    return snapshot.getEnchantments(slot);
  }

  public static Map<String, Integer> getEnchantments() {
    return snapshot.getEnchantments();
  }

  public static int getLevel(EquipmentSlot slot, String enchantment) {
    return snapshot.getLevel(slot, enchantment);
  }

  public static int getLevel(String enchantment) {
    return snapshot.getLevel(enchantment);
  }

  public static boolean hasEnchant(String enchantment) {
    return snapshot.hasEnchant(enchantment);
  }

  public static boolean isCurrentStack(EquipmentSlot slot, ItemStack stack) {
    return trackedPlayer != null && trackedPlayer.getEquippedStack(slot) == stack;
  }

  private static void update(ClientPlayerEntity player) {
    boolean playerChanged = trackedPlayer != player;
    EnumMap<EquipmentSlot, EquipmentData> next = new EnumMap<>(EquipmentSlot.class);
    EnumSet<EquipmentSlot> changedSlots = EnumSet.noneOf(EquipmentSlot.class);

    if (playerChanged) {
      Collections.addAll(changedSlots, SLOTS);
    }

    for (EquipmentSlot slot : SLOTS) {
      ItemStack current = player.getEquippedStack(slot);
      EquipmentData previous = snapshot.get(slot);

      if (!previous.matches(current)) {
        next.put(slot, new EquipmentData(current, MonumentaEnchantmentParser.parse(current)));
        changedSlots.add(slot);
      } else {
        next.put(slot, previous);
      }
    }

    trackedPlayer = player;
    if (changedSlots.isEmpty()) return;

    snapshot = new EquipmentSnapshot(next);
    notifyChanged(changedSlots);
  }

  private static void reset() {
    boolean hadPlayer = trackedPlayer != null;
    EnumSet<EquipmentSlot> changedSlots = EnumSet.noneOf(EquipmentSlot.class);

    if (hadPlayer) {
      Collections.addAll(changedSlots, SLOTS);
    }
    for (EquipmentSlot slot : SLOTS) {
      if (!snapshot.get(slot).isEmpty()) changedSlots.add(slot);
    }

    trackedPlayer = null;
    if (changedSlots.isEmpty()) return;

    snapshot = EquipmentSnapshot.EMPTY;
    notifyChanged(changedSlots);
  }

  private static void notifyChanged(EnumSet<EquipmentSlot> changedSlots) {
    Set<EquipmentSlot> immutableSlots = Collections.unmodifiableSet(EnumSet.copyOf(changedSlots));
    ON_CHANGED.invoker().onEquipmentChanged(snapshot, immutableSlots);
  }

  @FunctionalInterface
  public interface EquipmentChanged {
    void onEquipmentChanged(EquipmentSnapshot snapshot, Set<EquipmentSlot> changedSlots);
  }
}
