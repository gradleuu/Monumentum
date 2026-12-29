package io.max.monumentum.feature.itemoverlays;

import io.max.monumentum.Monumentum;
import io.max.monumentum.feature.ItemOverlayFeature;
import io.max.monumentum.feature.ItemTarget;
import io.max.monumentum.util.Anacosmia;
import net.minecraft.text.Text;

@ItemTarget
public final class CelestialGemUsedItemOverlayFeature extends ItemOverlayFeature {
  public CelestialGemUsedItemOverlayFeature() {
    super("celestial_gem_used_overlay", () -> Monumentum.CONFIG.items.celestialGemUsedOverlay);
  }

  @Override
  protected boolean accepts(Anacosmia item) {
    return item.playerModified().contains("CELESTIAL_GEM_USED");
  }

  @Override
  protected Label label(Anacosmia item) {
    return new Label(Text.literal("❃").withColor(0x9374FF));
  }
}
