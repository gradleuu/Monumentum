package io.max.monumentum.feature.itemoverlays;

import io.max.monumentum.Monumentum;
import io.max.monumentum.feature.ItemOverlayFeature;
import io.max.monumentum.feature.ItemTarget;
import io.max.monumentum.util.Anacosmia;
import io.max.monumentum.util.Kaleidoscope;
import io.max.monumentum.util.font.Glyph;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

@ItemTarget
public final class FishTierItemOverlayFeature extends ItemOverlayFeature {
  public FishTierItemOverlayFeature() {
    super("fish_tier", () -> Monumentum.CONFIG.items.fishTier);
  }

  @Override
  protected boolean accepts(Anacosmia item) {
    return item.monumenta().getInt("FishQuality") > 0;
  }

  @Override
  protected Label label(Anacosmia item) {
    MutableText stars = Text.empty();
    for (int i = 0; i < item.monumenta().getInt("FishQuality"); i++) {
      stars.append(Glyph.CHARM_POWER.text(Kaleidoscope.PALE_YELLOW));
    }
    return new Label(stars);
  }
}
