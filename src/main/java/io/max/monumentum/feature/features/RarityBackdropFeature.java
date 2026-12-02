package io.max.monumentum.feature.features;

import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.feature.type.ItemOverlayFeature;
import io.max.monumentum.feature.type.ItemTarget;
import io.max.monumentum.feature.type.OverlayLayer;
import io.max.monumentum.util.nbt.MonumentaNbt;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.util.Identifier;

@FeatureInfo(id = "rarity_background")
@ItemTarget(layer = OverlayLayer.BEHIND)
public final class RarityBackdropFeature extends ItemOverlayFeature {
  private static final Identifier SPRITE = new Identifier("monumentum", "rarity");

  @Override
  protected Identifier texture(NbtCompound tag) {
    return tag.getCompound("Monumenta").contains("Tier", NbtElement.STRING_TYPE) ? SPRITE : null;
  }

  @Override
  protected int tint(NbtCompound tag) {
    return switch (MonumentaNbt.getTier(tag)) {
      case "twisted" -> 0x703663;
      case "legendary" -> 0xE49B20;
      case "epic", "epiccharm" -> 0xFFAA00FF;
      case "artifact" -> 0xFF971607;
      case "rare", "rarecharm" -> 0xFF2CBAA8;
      case "key" -> 0xFF00AAAA;
      case "fish" -> 0x28FACC;
      case "currency", "event_currency" -> 0xFFEB7114;
      case "unique" -> 0xC8A2C8;
      case "uncommon" -> 0x70BC6D;
      case "patron" -> 0xFF55FF55;
      case "common", "1", "2", "3", "4", "5" -> 0xFF444444;
      case "charm" -> 0xFFFFFF55;
      case "tier" -> 0xFFCCCCCC;
      default -> 0xFF444444;
    };
  }
}
