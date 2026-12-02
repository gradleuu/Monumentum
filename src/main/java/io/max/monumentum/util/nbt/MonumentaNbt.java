package io.max.monumentum.util.nbt;

import com.google.common.collect.MapMaker;
import io.max.monumentum.util.ClientUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class MonumentaNbt {
  private static final String MONUMENTA_KEY = "Monumenta";
  private static final Map<NbtCompound, String> TIERS = new MapMaker().weakKeys().makeMap();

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

  public static String getTier(NbtCompound tag) {
    String tier = TIERS.get(tag);
    if (tier != null) {
      return tier;
    }
    NbtCompound monumenta = tag.getCompound(MONUMENTA_KEY);
    tier = LoreHelper.isSkinned(tag) ? "" : monumenta.getString("Tier");
    if (tier.equals("zenithcharm")) {
      // upgrading a charm keeps its Tier; the current rarity is stored here
      int rarity = monumenta.getCompound("PlayerModified").getInt("DEPTHS_CHARM_RARITY");
      if (rarity >= 1 && rarity <= 5) {
        tier = List.of("common", "uncommon", "rare", "epic", "legendary").get(rarity - 1);
      }
    }
    if (tier.isEmpty() || tier.equals("zenithcharm")) {
      String value = null;
      for (String line : LoreHelper.getLoreLines(tag)) {
        int colon = line.indexOf(" : ");
        if (line.startsWith("When ")) {
          break;
        }
        if (colon < 0 || line.startsWith("Vanity skin:")) {
          continue;
        }
        if (line.startsWith("Charm Power")) {
          value = line.substring(line.lastIndexOf('-') + 1).trim();
          break;
        }
        if (value == null) {
          value = line.substring(colon + 3).trim();
        }
      }
      if (value != null) {
        int paren = value.indexOf('(');
        if (paren >= 0) {
          value = value.substring(0, paren).trim();
        }
        if (value.startsWith("Tier ")) {
          int level = MonumentaEnchantmentParser.parseRomanLevel(value.substring(5).trim());
          tier = level > 0 ? String.valueOf(level) : tier;
        } else if (!value.isEmpty()) {
          tier = value.toLowerCase(Locale.ROOT).replace(' ', '_');
        }
      }
    }
    TIERS.put(tag, tier);
    return tier;
  }
}
