package io.max.monumentum.feature.features;

import com.google.common.collect.MapMaker;
import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.feature.type.ItemOverlayFeature;
import io.max.monumentum.feature.type.ItemTarget;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.text.Text;

@FeatureInfo(id = "gui_placeholder_count_item_overlay")
@ItemTarget
public final class GuiCountOverlayFeature extends ItemOverlayFeature {
  private static final Pattern LEADING_COUNT = Pattern.compile("^(\\d+)");
  private static final Pattern TOTAL_COUNT = Pattern.compile("\\((\\d+) total\\)");
  private static final Label NONE = new Label(Text.empty(), 0, 0);

  private final Map<NbtCompound, Label> cache = new MapMaker().weakKeys().makeMap();

  @Override
  protected boolean accepts(ItemStack stack, NbtCompound tag) {
    return tag.contains("Gui", NbtElement.COMPOUND_TYPE)
            && tag.getCompound("Gui").getInt("Placeholder") == 1;
  }

  @Override
  protected Label label(NbtCompound tag) {
    Label cached = cache.get(tag);
    if (cached == null) {
      cached = buildLabel(tag);
      cache.put(tag, cached);
    }
    return cached == NONE ? null : cached;
  }

  private static Label buildLabel(NbtCompound tag) {
    final String name;
    try {
      name = Text.Serialization.fromJson(
              tag.getCompound("display").getString("Name")).getString();
    } catch (RuntimeException e) {
      return NONE;
    }

    Matcher leadingCount = LEADING_COUNT.matcher(name);
    if (!leadingCount.find()) {
      return NONE;
    }

    String count = leadingCount.group(1);
    Matcher totalCount = TOTAL_COUNT.matcher(name);
    if (totalCount.find()) {
      count = totalCount.group(1);
    }

    String displayCount = abbreviate(count);
    Text text = Text.literal(displayCount);
    int x = 17 - MinecraftClient.getInstance().textRenderer.getWidth(text);
    return new Label(text, x, VANILLA_TEXT_Y, true);
  }

  private static String abbreviate(String digits) {
    long value;
    try {
      value = Long.parseLong(digits);
    } catch (NumberFormatException e) {
      return digits;
    }

    if (value < 1_000) {
      return digits;
    }

    double thousands = value / 1_000.0;
    String formatted = String.format(java.util.Locale.ROOT, "%.1f", thousands);
    if (formatted.endsWith(".0")) {
      formatted = formatted.substring(0, formatted.length() - 2);
    }
    return formatted + "k";
  }
}