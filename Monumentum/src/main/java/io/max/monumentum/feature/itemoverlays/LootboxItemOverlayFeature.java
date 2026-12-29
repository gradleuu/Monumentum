package io.max.monumentum.feature.itemoverlays;

import io.max.monumentum.Monumentum;
import io.max.monumentum.feature.ItemOverlayFeature;
import io.max.monumentum.feature.ItemTarget;
import io.max.monumentum.util.Anacosmia;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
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

@ItemTarget(name = {"Box of Endless Echoes", "LOOTBOX"})
public final class LootboxItemOverlayFeature extends ItemOverlayFeature {
  public LootboxItemOverlayFeature() {
    super("lootbox_item_overlay", () -> Monumentum.CONFIG.items.lootboxItemOverlay);
  }

  @Override
  protected Label label(Anacosmia item) {
    int shares = item.playerModified().getCompound("Lootbox").getInt("ShareCount");
    return shares > 0 ? Label.count(Text.literal(String.valueOf(shares))) : null;
  }

  @Override
  protected TooltipData tooltip(Anacosmia item) {
    NbtCompound index = item.playerModified().getCompound("Lootbox").getCompound("Index");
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
      String tier = Anacosmia.of(stack).monumenta().getString("Tier");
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

    if (always.isEmpty() && onShift.isEmpty()) {
      return null;
    }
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
    return new Tooltip(collapsed.toArray(Row[]::new), expanded.toArray(Row[]::new));
  }

  private record Row(@Nullable ItemStack icon, Text text) {
    int height() {
      return icon != null ? 17 : 10;
    }

    int indent() {
      return icon != null ? 18 : 0;
    }
  }

  private record Tooltip(Row[] collapsed, Row[] expanded) implements TooltipData, TooltipComponent {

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
