package io.max.monumentum.feature.features.cz;

import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.feature.type.ItemOverlayFeature;
import io.max.monumentum.feature.type.ItemTarget;
import io.max.monumentum.util.TextMatch;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;

@FeatureInfo(id = "cz_ascension_overlay")
@ItemTarget(name = "Celestial Zenith", match = TextMatch.CONTAINS)
public final class CZAscensionSelectorItemOverlayFeature extends ItemOverlayFeature {
  private static final Pattern ASCENSION_PATTERN = Pattern.compile("Ascension (\\d+)");

  @Override
  protected Label label(NbtCompound tag) {
    return cached(tag, () -> build(tag));
  }

  private static Label build(NbtCompound tag) {
    String name = tag.getCompound("display").getString("Name");
    if (name.isEmpty()) {
      return null;
    }
    Matcher matcher = ASCENSION_PATTERN.matcher(Text.Serialization.fromJson(name).getString());
    if (!matcher.find()) {
      return null;
    }
    return Label.count(Text.literal(matcher.group(1)));
  }
}
