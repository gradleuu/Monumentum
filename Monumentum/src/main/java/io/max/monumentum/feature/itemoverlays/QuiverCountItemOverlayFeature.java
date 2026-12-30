package io.max.monumentum.feature.itemoverlays;

import io.max.monumentum.Monumentum;
import io.max.monumentum.feature.ItemOverlayFeature;
import io.max.monumentum.feature.ItemTarget;
import io.max.monumentum.util.Anacosmia;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

@ItemTarget(material = "minecraft:tipped_arrow")
public final class QuiverCountItemOverlayFeature extends ItemOverlayFeature {
  private static final Pattern ARROWS = Pattern.compile("Contains (\\d+) arrows?");

  public QuiverCountItemOverlayFeature() {
    super("quiver_count", () -> Monumentum.CONFIG.items.quiverCount);
  }

  @Override
  protected Label label(Anacosmia item) {
    for (String line : item.lore()) {
      Matcher matcher = ARROWS.matcher(line);
      if (matcher.find()) {
        int count = Integer.parseInt(matcher.group(1));
        MutableText text = Text.literal(String.valueOf(count));
        return Label.count(
            count < 256
                ? text.formatted(Formatting.RED, Formatting.BOLD)
                : text, true);
      }
    }
    return null;
  }
}
