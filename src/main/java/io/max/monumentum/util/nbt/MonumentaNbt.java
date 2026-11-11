package io.max.monumentum.util.nbt;

import io.max.monumentum.util.ClientUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import org.jetbrains.annotations.Nullable;

public final class MonumentaNbt {
  private static final String MONUMENTA_KEY = "Monumenta";

  private MonumentaNbt() {}

  public static @Nullable NbtCompound getMonumentaTag() {
    if (!ClientUtil.isReady()) return null;
    assert MinecraftClient.getInstance().player != null;
    return getMonumentaTag(
        MinecraftClient.getInstance().player.getEquippedStack(EquipmentSlot.MAINHAND));
  }

  public static @Nullable NbtCompound getMonumentaTag(ItemStack stack) {
    if (stack.isEmpty()) return null;

    NbtCompound nbt = stack.getNbt();
    if (nbt == null || !nbt.contains(MONUMENTA_KEY, NbtElement.COMPOUND_TYPE)) return null;

    return nbt.getCompound(MONUMENTA_KEY);
  }

  public static @Nullable NbtCompound getNestedCompound(ItemStack item, String... path) {
    NbtCompound current = getMonumentaTag(item);
    return getNestedCompound(current, path);
  }

  public static @Nullable NbtCompound getNestedCompound(
      @Nullable NbtCompound base, String... path) {
    if (base == null) return null;

    NbtCompound current = base;
    for (String key : path) {
      if (!current.contains(key, NbtElement.COMPOUND_TYPE)) return null;
      current = current.getCompound(key);
    }

    return current;
  }

  public static @Nullable NbtCompound getNestedCompound(String... path) {
    return getNestedCompound(getMonumentaTag(), path);
  }
}
