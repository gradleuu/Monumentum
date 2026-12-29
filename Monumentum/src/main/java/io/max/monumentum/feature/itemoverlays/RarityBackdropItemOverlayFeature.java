package io.max.monumentum.feature.itemoverlays;

import com.mojang.blaze3d.systems.RenderSystem;
import io.max.monumentum.Monumentum;
import io.max.monumentum.feature.ItemOverlayFeature;
import io.max.monumentum.feature.ItemTarget;
import io.max.monumentum.feature.OverlayLayer;
import io.max.monumentum.util.Anacosmia;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtElement;
import net.minecraft.util.Identifier;

@ItemTarget(layer = OverlayLayer.BEHIND)
public final class RarityBackdropItemOverlayFeature extends ItemOverlayFeature {
  private static final Identifier SPRITE = new Identifier("monumentum", "rarity");

  public RarityBackdropItemOverlayFeature() {
    super("rarity_background", () -> Monumentum.CONFIG.items.rarityBackground);
  }

  @Override
  protected boolean accepts(Anacosmia item) {
    return item.monumenta().contains("Tier", NbtElement.STRING_TYPE);
  }

  @Override
  protected void render(DrawContext context, ItemStack stack, Anacosmia item) {
    int tint = tint(item);
    context.setShaderColor(
        (tint >> 16 & 0xFF) / 255f, (tint >> 8 & 0xFF) / 255f, (tint & 0xFF) / 255f, 1f);
    RenderSystem.enableBlend();
    RenderSystem.defaultBlendFunc();
    try {
      context.drawGuiTexture(SPRITE, 0, 0, 16, 16);
    } finally {
      context.setShaderColor(1f, 1f, 1f, 1f);
    }
  }

  private static int tint(Anacosmia item) {
    return switch (item.tier()) {
      case "obfuscated" -> 0x703663;
      case "legendary" -> 0xE49B20;
      case "epic", "epiccharm" -> 0xAA00FF;
      case "artifact" -> 0x971607;
      case "relic", "reliccharm" -> 0x00A735;
      case "rare", "rarecharm" -> 0x2CBAA8;
      case "key" -> 0x00AAAA;
      case "fish", "event" -> 0x28FACC;
      case "currency", "event_currency", "eventcurrency" -> 0xEB7114;
      case "unique" -> 0xC8A2C8;
      case "uncommon" -> 0x70BC6D;
      case "patron" -> 0x55FF55;
      case "charm" -> 0xFFFF55;
      case "tier" -> 0xCCCCCC;
      default -> 0x444444;
    };
  }
}
