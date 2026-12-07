package io.max.monumentum.feature.features;

import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.feature.type.ItemOverlayFeature;
import io.max.monumentum.feature.type.ItemTarget;
import io.max.monumentum.util.TextMatch;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;

@FeatureInfo(id = "celestial_zenith_ascension_overlay")
@ItemTarget(name = "Celestial Zenith", match = TextMatch.CONTAINS)
public final class CZAscensionFeature extends ItemOverlayFeature {
  private static final Pattern ASCENSION_PATTERN = Pattern.compile("Ascension (\\d+)");
  private final Map<Integer, Label> cache = new HashMap<>();

  @Override
  protected Label label(NbtCompound tag) {
    String name = tag.getCompound("display").getString("Name");
    if (name.isEmpty()) {
      return null;
    }
    Matcher matcher = ASCENSION_PATTERN.matcher(Text.Serialization.fromJson(name).getString());
    if (!matcher.find()) {
      return null;
    }
    int ascension = Integer.parseInt(matcher.group(1));

    return cache.computeIfAbsent(
        ascension,
        value -> {
          Text count = Text.literal(Integer.toString(value));
          return new Label(
              count,
              17 - MinecraftClient.getInstance().textRenderer.getWidth(count),
              VANILLA_TEXT_Y);
        });
  }
}
