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
  private static final Pattern LEADING = Pattern.compile("^(\\d+)");
  private static final Pattern TOTAL = Pattern.compile("\\((\\d+) total\\)");
  private static final Label NONE = new Label(Text.empty(), 0, 0);

  private final Map<NbtCompound, Label> cache = new MapMaker().weakKeys().makeMap();

  @Override
  protected boolean accepts(ItemStack stack, NbtCompound tag) {
    return tag.contains("Gui", NbtElement.COMPOUND_TYPE)
        && tag.getCompound("Gui").getInt("Placeholder") == 1;
  }

  @Override
  protected Label label(NbtCompound tag) {
    Label label = cache.get(tag);
    if (label == null) {
      label = build(tag);
      cache.put(tag, label);
    }
    return label == NONE ? null : label;
  }

  private static Label build(NbtCompound tag) {
    String name;
    try {
      name = Text.Serialization.fromJson(tag.getCompound("display").getString("Name")).getString();
    } catch (RuntimeException e) {
      return NONE;
    }

    Matcher leading = LEADING.matcher(name);
    if (!leading.find()) {
      return NONE;
    }
    String number = leading.group(1);
    Matcher total = TOTAL.matcher(name);
    if (total.find()) {
      number = total.group(1);
    }

    Text text = Text.literal(number);
    return new Label(
        text, 17 - MinecraftClient.getInstance().textRenderer.getWidth(text), VANILLA_TEXT_Y, true);
  }
}