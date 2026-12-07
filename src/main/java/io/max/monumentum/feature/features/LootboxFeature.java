package io.max.monumentum.feature.features;

import com.google.common.collect.MapMaker;
import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.feature.type.ItemOverlayFeature;
import io.max.monumentum.feature.type.ItemTarget;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.TooltipComponent;
import net.minecraft.client.item.TooltipData;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

@FeatureInfo(id = "lootbox_item_overlay")
@ItemTarget(name = "Box of Endless Echoes")
public final class LootboxFeature extends ItemOverlayFeature {
  private record Row(@Nullable ItemStack icon, Text text) {
    int height() {
      return icon != null ? 17 : 10;
    }

    int indent() {
      return icon != null ? 18 : 0;
    }
  }

  private record Summary(@Nullable Label label, @Nullable Tooltip tooltip) {}

  private static final Summary NONE = new Summary(null, null);

  private final Map<NbtCompound, Summary> cache = new MapMaker().weakKeys().makeMap();

  @Override
  protected Label label(NbtCompound tag) {
    return summary(tag).label();
  }

  @Override
  protected TooltipData tooltip(ItemStack stack, NbtCompound tag) {
    return summary(tag).tooltip();
  }

  private Summary summary(NbtCompound tag) {
    Summary summary = cache.get(tag);
    if (summary == null) {
      summary = build(tag);
      cache.put(tag, summary);
    }
    return summary;
  }

  private static Summary build(NbtCompound tag) {
    NbtCompound box =
        tag.getCompound("Monumenta").getCompound("PlayerModified").getCompound("Lootbox");
    if (box.isEmpty()) {
      return NONE;
    }

    NbtCompound index = box.getCompound("Index");
    Map<String, ItemStack> icons = new LinkedHashMap<>();
    Map<String, Integer> currencies = new LinkedHashMap<>();
    Map<String, Integer> tiers = new TreeMap<>();
    for (String key : index.getKeys()) {
      NbtCompound entry = index.getCompound(key);
      ItemStack stack = ItemStack.fromNbt(entry.getCompound("item"));
      if (stack.isEmpty()) {
        continue;
      }
      int amount = entry.getInt("amount");
      String tier =
          Objects.requireNonNullElse(stack.getNbt(), new NbtCompound())
              .getCompound("Monumenta")
              .getString("Tier");
      if (tier.equals("currency") || tier.equals("event_currency")) {
        String name = stack.getName().getString();
        icons.putIfAbsent(name, stack);
        currencies.merge(name, amount, Integer::sum);
      } else {
        tiers.merge(tier, amount, Integer::sum);
      }
    }

    List<Row> always = new ArrayList<>();
    List<Row> onShift = new ArrayList<>();
    currencies.forEach((name, amount) ->
        always.add(
            new Row(
                icons.get(name),
                Text.literal("x" + amount + " ")
                    .formatted(Formatting.GRAY)
                    .append(icons.get(name).getName()))));
    tiers.forEach((tier, amount) -> {
      String label;
      if (tier.isEmpty()) {
        label = "Other";
      } else if (tier.chars().allMatch(Character::isDigit)) {
        label = "Tier " + tier;
      } else {
        label = StringUtils.capitalize(tier.replace('_', ' '));
      }
      Row row =
          new Row(
              null,
              Text.literal("x" + amount + " " + label + (amount > 1 ? "'s" : ""))
                  .formatted(Formatting.GRAY));
      (tier.equals("rare") ? always : onShift).add(row);
    });

    Tooltip tooltip = null;
    if (!always.isEmpty() || !onShift.isEmpty()) {
      List<Row> collapsed = new ArrayList<>(always);
      if (!onShift.isEmpty()) {
        collapsed.add(
            new Row(
                null,
                Text.literal("Hold SHIFT for full list")
                    .formatted(Formatting.DARK_GRAY, Formatting.ITALIC)));
      }
      List<Row> expanded = new ArrayList<>(always);
      expanded.addAll(onShift);
      tooltip = new Tooltip(collapsed.toArray(Row[]::new), expanded.toArray(Row[]::new));
    }

    int shares = box.getInt("ShareCount");
    Label label = null;
    if (shares > 0) {
      Text text = Text.literal(String.valueOf(shares));
      label =
          new Label(
              text, 17 - MinecraftClient.getInstance().textRenderer.getWidth(text), VANILLA_TEXT_Y);
    }
    return new Summary(label, tooltip);
  }

  private static final class Tooltip implements TooltipData, TooltipComponent {
    private final Row[] collapsed;
    private final Row[] expanded;

    private Tooltip(Row[] collapsed, Row[] expanded) {
      this.collapsed = collapsed;
      this.expanded = expanded;
    }

    private Row[] rows() {
      return Screen.hasShiftDown() ? expanded : collapsed;
    }

    @Override
    public int getHeight() {
      int height = 0;
      for (Row row : rows()) {
        height += row.height();
      }
      return height;
    }

    @Override
    public int getWidth(TextRenderer textRenderer) {
      int width = 0;
      for (Row row : rows()) {
        width = Math.max(width, row.indent() + textRenderer.getWidth(row.text()));
      }
      return width;
    }

    @Override
    public void drawText(
        TextRenderer textRenderer,
        int x,
        int y,
        Matrix4f matrix,
        VertexConsumerProvider.Immediate consumers) {
      for (Row row : rows()) {
        textRenderer.draw(
            row.text(),
            (float) (x + row.indent()),
            (float) (row.icon() != null ? y + 4 : y),
            -1,
            true,
            matrix,
            consumers,
            TextRenderer.TextLayerType.NORMAL,
            0,
            15728880);
        y += row.height();
      }
    }

    @Override
    public void drawItems(TextRenderer textRenderer, int x, int y, DrawContext context) {
      for (Row row : rows()) {
        if (row.icon() != null) {
          context.drawItem(row.icon(), x, y);
        }
        y += row.height();
      }
    }
  }
}
