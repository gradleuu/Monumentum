package io.max.monumentum.feature.features.limetesseract;

import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.feature.type.ItemOverlayFeature;
import io.max.monumentum.feature.type.ItemTarget;
import io.max.monumentum.util.Probe;
import io.max.monumentum.util.TextMatch;
import java.util.List;
import net.minecraft.text.Text;

@FeatureInfo(id = "lime_tesseract_anvil_count")
@ItemTarget(
    name = "Tesseract of Knowledge",
    match = TextMatch.CONTAINS,
    material = "minecraft:lime_stained_glass")
public final class LimeTesseractAnvilCountItemOverlayFeature extends ItemOverlayFeature {
  private static final String PREFIX = "Stored anvils: ";

  @Override
  protected Label label(Probe item) {
    List<String> lore = item.lore();
    String last = lore.isEmpty() ? "" : lore.get(lore.size() - 1);
    return last.startsWith(PREFIX) ? Label.count(Text.literal(last.substring(PREFIX.length()))) : null;
  }
}
