package io.max.monumentum.feature.features.treasurescore;

import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.feature.type.ItemOverlayFeature;
import io.max.monumentum.feature.type.ItemTarget;
import io.max.monumentum.util.Probe;
import java.util.Locale;
import net.minecraft.text.Text;

@FeatureInfo(id = "treasure_tree")
@ItemTarget
public final class TreasureTreeItemOverlayFeature extends ItemOverlayFeature {
  @Override
  protected boolean accepts(Probe item) {
    String lore = String.join(" ", item.lore()).toLowerCase(Locale.ROOT);
    return lore.contains("treasure score") && lore.contains("increase");
  }

  @Override
  protected Label label(Probe item) {
    return new Label(Text.literal("✦").styled(style -> style.withColor(0xFFD700)), 0, 0);
  }
}
