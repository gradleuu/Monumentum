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
public final class CharmPowerItemOverlayFeature extends ItemOverlayFeature {
  public CharmPowerItemOverlayFeature() {
    super("charm_power", () -> Monumentum.CONFIG.items.charmPower);
  }

  @Override
  protected boolean accepts(Anacosmia item) {
    return item.charmPower() > 0;
  }

  @Override
  protected Label label(Anacosmia item) {
    MutableText stars = Text.empty();
    for (int i = 0; i < item.charmPower(); i++) {
      stars.append(Glyph.CHARM_POWER.text(Kaleidoscope.PALE_YELLOW));
    }
    return new Label(stars, 0, 0);
  }
}
