package io.max.monumentum.feature.itemoverlays;

import io.max.monumentum.Monumentum;
import io.max.monumentum.feature.ItemOverlayFeature;
import io.max.monumentum.feature.ItemTarget;
import io.max.monumentum.util.Anacosmia;
import io.max.monumentum.util.TextMatch;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.text.Text;

@ItemTarget(name = "Celestial Zenith", match = TextMatch.CONTAINS)
public final class CZAscensionSelectorItemOverlayFeature extends ItemOverlayFeature {
  private static final Pattern ASCENSION = Pattern.compile("Ascension (\\d+)");

  public CZAscensionSelectorItemOverlayFeature() {
    super("cz_ascension_overlay", () -> Monumentum.CONFIG.items.czAscensionOverlay);
  }

  @Override
  protected Label label(Anacosmia item) {
    Matcher matcher = ASCENSION.matcher(item.name());
    return matcher.find() ? Label.count(Text.literal(matcher.group(1))) : null;
  }
}
