package io.max.monumentum.feature.itemoverlays;

import io.max.monumentum.Monumentum;
import io.max.monumentum.feature.ItemOverlayFeature;
import io.max.monumentum.feature.ItemTarget;
import io.max.monumentum.util.Anacosmia;
import io.max.monumentum.util.TextMatch;
import java.util.List;
import net.minecraft.text.Text;

@ItemTarget(
    name = "Tesseract of Knowledge",
    match = TextMatch.CONTAINS,
    material = "minecraft:lime_stained_glass")
public final class LimeTesseractAnvilCountItemOverlayFeature extends ItemOverlayFeature {
  private static final String PREFIX = "Stored anvils: ";

  public LimeTesseractAnvilCountItemOverlayFeature() {
    super("lime_tesseract_anvil_count", () -> Monumentum.CONFIG.items.limeTesseractAnvilCount);
  }

  @Override
  protected Label label(Anacosmia item) {
    List<String> lore = item.lore();
    String last = lore.isEmpty() ? "" : lore.get(lore.size() - 1);
    return last.startsWith(PREFIX) ? Label.count(Text.literal(last.substring(PREFIX.length()))) : null;
  }
}
