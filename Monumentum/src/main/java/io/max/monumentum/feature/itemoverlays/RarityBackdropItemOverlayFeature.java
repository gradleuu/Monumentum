package io.max.monumentum.feature.itemoverlays;

import com.mojang.blaze3d.systems.RenderSystem;
import io.max.monumentum.Monumentum;
import io.max.monumentum.feature.ItemOverlayFeature;
import io.max.monumentum.feature.ItemTarget;
import io.max.monumentum.feature.OverlayLayer;
import io.max.monumentum.util.Anacosmia;
import io.max.monumentum.util.Kaleidoscope;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtElement;
import net.minecraft.util.Identifier;

@ItemTarget(layer = OverlayLayer.BEHIND)
public final class RarityBackdropItemOverlayFeature extends ItemOverlayFeature {
  private static final Identifier SPRITE = new Identifier("monumentum", "rarity");

  public RarityBackdropItemOverlayFeature() {
    super("rarity_background", () -> Monumentum.CONFIG.items.rarityBackdrop);
  }

  @Override
  protected boolean accepts(Anacosmia item) {
    return item.monumenta().contains("Tier", NbtElement.STRING_TYPE);
  }

  @Override
  protected void render(DrawContext context, ItemStack stack, Anacosmia item) {
    Kaleidoscope tint = tint(item);
    context.setShaderColor(tint.red() / 255f, tint.green() / 255f, tint.blue() / 255f, 1f);
    RenderSystem.enableBlend();
    RenderSystem.defaultBlendFunc();
    try {
      context.drawGuiTexture(SPRITE, 0, 0, 16, 16);
    } finally {
      context.setShaderColor(1f, 1f, 1f, 1f);
    }
  }

  private static Kaleidoscope tint(Anacosmia item) {
    return switch (item.tier()) {
      case "obfuscated" -> Kaleidoscope.PLUM;
      case "legendary" -> Kaleidoscope.AMBER;
      case "epic", "epiccharm" -> Kaleidoscope.VIVID_PURPLE;
      case "artifact" -> Kaleidoscope.BRICK_RED;
      case "relic", "reliccharm" -> Kaleidoscope.EMERALD_GREEN;
      case "rare", "rarecharm" -> Kaleidoscope.TURQUOISE;
      case "key" -> Kaleidoscope.DARK_AQUA;
      case "fish" -> Kaleidoscope.AQUAMARINE;
      case "event" -> Kaleidoscope.TURQUOISE;
      case "currency", "event_currency", "eventcurrency" -> Kaleidoscope.ORANGE;
      case "unique" -> Kaleidoscope.LILAC;
      case "uncommon" -> Kaleidoscope.SAGE_GREEN;
      case "patron" -> Kaleidoscope.GREEN;
      case "charm" -> Kaleidoscope.YELLOW;
      case "tier" -> Kaleidoscope.LIGHT_GREY;
      default -> Kaleidoscope.DARK_GREY;
    };
  }
}
