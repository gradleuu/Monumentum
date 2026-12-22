package io.max.monumentum.feature.features.cz;

import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.feature.type.ItemOverlayFeature;
import io.max.monumentum.feature.type.ItemTarget;
import io.max.monumentum.util.Probe;
import io.max.monumentum.util.TextMatch;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.text.Text;

@FeatureInfo(id = "cz_ascension_overlay")
@ItemTarget(name = "Celestial Zenith", match = TextMatch.CONTAINS)
public final class CZAscensionSelectorItemOverlayFeature extends ItemOverlayFeature {
  private static final Pattern ASCENSION = Pattern.compile("Ascension (\\d+)");

  @Override
  protected Label label(Probe item) {
    Matcher matcher = ASCENSION.matcher(item.name());
    return matcher.find() ? Label.count(Text.literal(matcher.group(1))) : null;
  }
}
