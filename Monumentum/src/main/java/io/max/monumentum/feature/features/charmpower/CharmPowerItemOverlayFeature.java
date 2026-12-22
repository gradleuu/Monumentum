package io.max.monumentum.feature.features.charmpower;

import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.feature.type.ItemOverlayFeature;
import io.max.monumentum.feature.type.ItemTarget;
import io.max.monumentum.util.Probe;
import io.max.monumentum.util.font.Glyph;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

@FeatureInfo(id = "charm_power")
@ItemTarget
public final class CharmPowerItemOverlayFeature extends ItemOverlayFeature {
  @Override
  protected boolean accepts(Probe item) {
    return item.charmPower() > 0;
  }

  @Override
  protected Label label(Probe item) {
    MutableText stars = Text.empty();
    for (int i = 0; i < item.charmPower(); i++) {
      stars.append(Glyph.CHARM_POWER.text(0xFFFA75));
    }
    return new Label(stars, 0, 0);
  }
}
