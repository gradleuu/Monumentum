package io.max.monumentum.feature.features.raritybackdrop;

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
public final class RarityBackdropItemOverlayFeature extends ItemOverlayFeature {
  private static final Identifier SPRITE = new Identifier("monumentum", "rarity");

  @Override
  protected Identifier texture(NbtCompound tag) {
    return tag.getCompound("Monumenta").contains("Tier", NbtElement.STRING_TYPE) ? SPRITE : null;
  }

  @Override
  protected int tint(NbtCompound tag) {
    return switch (MonumentaNbt.getTier(tag)) {
      case "obfuscated" -> 0x703663;
      case "legendary" -> 0xE49B20;
      case "epic", "epiccharm" -> 0xAA00FF;
      case "artifact" -> 0x971607;
      case "relic", "reliccharm" -> 0x00A735;
      case "rare", "rarecharm" -> 0x2CBAA8;
      case "key" -> 0x00AAAA;
      case "fish" -> 0x28FACC;
      case "currency", "event_currency", "eventcurrency" -> 0xEB7114;
      case "unique" -> 0xC8A2C8;
      case "uncommon" -> 0x70BC6D;
      case "patron" -> 0x55FF55;
      case "common", "1", "2", "3", "4", "5" -> 0x444444;
      case "charm" -> 0xFFFF55;
      case "tier" -> 0xCCCCCC;
      default -> 0x444444;
    };
  }
}
