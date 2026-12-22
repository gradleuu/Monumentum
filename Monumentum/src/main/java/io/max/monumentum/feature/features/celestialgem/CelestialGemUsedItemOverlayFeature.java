package io.max.monumentum.feature.features.celestialgem;

import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.feature.type.ItemOverlayFeature;
import io.max.monumentum.feature.type.ItemTarget;
import io.max.monumentum.util.Probe;
import net.minecraft.text.Text;

@FeatureInfo(id = "celestial_gem_used_overlay")
@ItemTarget
public final class CelestialGemUsedItemOverlayFeature extends ItemOverlayFeature {
  @Override
  protected boolean accepts(Probe item) {
    return item.playerModified().contains("CELESTIAL_GEM_USED");
  }

  @Override
  protected Label label(Probe item) {
    return new Label(Text.literal("❃").styled(style -> style.withColor(0x9374FF)), 0, 0);
  }
}
