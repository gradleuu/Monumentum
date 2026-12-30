package io.max.monumentum.feature.itemoverlays;

import io.max.monumentum.Monumentum;
import io.max.monumentum.feature.ItemOverlayFeature;
import io.max.monumentum.feature.ItemTarget;
import io.max.monumentum.util.Anacosmia;
import io.max.monumentum.util.Kaleidoscope;
import java.util.Locale;
import net.minecraft.text.Text;

@ItemTarget
public final class TreasureTreeItemOverlayFeature extends ItemOverlayFeature {
  public TreasureTreeItemOverlayFeature() {
    super("treasure_tree", () -> Monumentum.CONFIG.items.treasureTree);
  }

  @Override
  protected boolean accepts(Anacosmia item) {
    String lore = String.join(" ", item.lore()).toLowerCase(Locale.ROOT);
    return lore.contains("treasure score") && lore.contains("increase");
  }

  @Override
  protected Label label(Anacosmia item) {
    return new Label(Text.literal("✦").withColor(Kaleidoscope.GOLDEN_YELLOW.rgb()));
  }
}
