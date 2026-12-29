package io.max.monumentum.feature.itemoverlays;

import io.max.monumentum.Monumentum;
import io.max.monumentum.feature.ItemOverlayFeature;
import io.max.monumentum.feature.ItemTarget;
import io.max.monumentum.util.Anacosmia;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.text.Text;

@ItemTarget
public final class PlaceholderCountItemOverlayFeature extends ItemOverlayFeature {
  private static final Pattern LEADING_COUNT = Pattern.compile("^(\\d+)");
  private static final Pattern TOTAL_COUNT = Pattern.compile("\\((\\d+) total\\)");

  public PlaceholderCountItemOverlayFeature() {
    super("gui_placeholder_count_item_overlay", () -> Monumentum.CONFIG.items.placeholderCountItemOverlay);
  }

  @Override
  protected boolean accepts(Anacosmia item) {
    return item.at("Gui").getInt("Placeholder") == 1;
  }

  @Override
  protected Label label(Anacosmia item) {
    Matcher leading = LEADING_COUNT.matcher(item.name());
    if (!leading.find()) {
      return null;
    }
    Matcher total = TOTAL_COUNT.matcher(item.name());
    long count = Long.parseLong(total.find() ? total.group(1) : leading.group(1));
    return Label.count(Text.literal(abbreviate(count)), true);
  }

  private static String abbreviate(long count) {
    if (count < 1_000) {
      return String.valueOf(count);
    }
    String formatted = String.format(Locale.ROOT, "%.1f", count / 1_000.0);
    return (formatted.endsWith(".0") ? formatted.substring(0, formatted.length() - 2) : formatted)
        + "k";
  }
}
