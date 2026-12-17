package io.max.monumentum.feature.features.effects;

import io.max.monumentum.api.MonumentumApi;
import io.max.monumentum.config.options.EffectsHudOptions;
import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.feature.type.GeneralGuiFeature;
import io.max.monumentum.hud.HudBackground;
import io.max.monumentum.util.EffectFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

@FeatureInfo(id = "effects_hud", options = EffectsHudOptions.class)
public final class EffectsHudFeature extends GeneralGuiFeature {
  private static final int REFRESH_TICKS = 5;
  private static final int PADDING = 3;
  private static final int LINE_GAP = 1;
  private static final int TEXT_COLOR = 0xFF_FF_FF_FF;
  private static final String ELLIPSIS = "…";

  private List<EffectRow> rows = List.of();
  private Object lastLook;

  private List<Text> lines = List.of();
  private int[] lineWidths = new int[0];
  private int width;
  private int height;

  @Override
  protected void listenForChanges() {
    everyNTicksWhileInGame("reading effects", REFRESH_TICKS, this::read);
  }

  private void read(ClientPlayerEntity player) {
    EffectsHudOptions o = options();
    List<EffectRow> next =
        new ArrayList<>(MonumentumApi.effects().effects().stream().map(EffectRow::of).toList());
    if (o.combine) {
      next = EffectCombiner.combine(next, o.combineModes);
    }
    if (o.showVanillaEffects) {
      next.addAll(vanillaRows(player, o.hideHiddenVanillaEffects));
    }

    List<EffectRow> shown = next.stream().map(EffectRow::toWholeSeconds).toList();
    Object look = List.of(shown, o.alignRight, background(o), o.maxWidth, o.showStackCount);
    if (!look.equals(lastLook)) {
      lastLook = look;
      rows = shown;
      requestRedraw();
    }
  }

  private static List<EffectRow> vanillaRows(ClientPlayerEntity player, boolean hideHidden) {
    return player.getStatusEffects().stream()
        .sorted()
        .filter(effect -> !hideHidden || effect.shouldShowIcon())
        .map(EffectsHudFeature::vanillaRow)
        .toList();
  }

  private static EffectRow vanillaRow(StatusEffectInstance effect) {
    return EffectRow.vanilla(
        effect.getEffectType().getName().getString(),
        effect.getAmplifier() + 1,
        effect.getEffectType().getCategory() != StatusEffectCategory.HARMFUL,
        effect.isInfinite() ? EffectRow.INFINITE : effect.getDuration());
  }

  @Override
  protected boolean hasSomethingToShow() {
    return !rows.isEmpty();
  }

  @Override
  public void refresh() {
    EffectsHudOptions o = options();
    TextRenderer font = font();
    lines = rows.stream().map(row -> toText(row, o, font)).toList();
    lineWidths = lines.stream().mapToInt(font::getWidth).toArray();
    width = Arrays.stream(lineWidths).max().orElse(0) + PADDING * 2;
    height =
        rows.isEmpty()
            ? 0
            : rows.size() * font.fontHeight + (rows.size() - 1) * LINE_GAP + PADDING * 2;
  }

  @Override
  public int width() {
    return width;
  }

  @Override
  public int height() {
    return height;
  }

  @Override
  public void render(DrawContext context, int left, int top) {
    EffectsHudOptions o = options();
    TextRenderer font = font();
    background(o).draw(context, left, top, width, height);
    int y = top + PADDING;
    for (int i = 0; i < lines.size(); i++) {
      int x = o.alignRight ? left + width - PADDING - lineWidths[i] : left + PADDING;
      context.drawTextWithShadow(font, lines.get(i), x, y, TEXT_COLOR);
      y += font.fontHeight + LINE_GAP;
    }
  }

  private static HudBackground background(EffectsHudOptions o) {
    // null when the config names something that isn't a HudBackground
    return o.background == null ? HudBackground.NONE : o.background;
  }

  private static TextRenderer font() {
    return MinecraftClient.getInstance().textRenderer;
  }

  private static Text toText(EffectRow row, EffectsHudOptions o, TextRenderer font) {
    Text level = levelText(row.level());
    String power =
        row.hasPower() ? " " + EffectFormat.power(Math.abs(row.power()), row.percentage()) : "";
    String stacks = o.showStackCount && row.stacks() > 1 ? " x" + row.stacks() : "";
    String time = row.isInfinite() ? "" : " " + EffectFormat.time(row.ticks());

    String name = row.name();
    if (o.maxWidth > 0) {
      int room = o.maxWidth - font.getWidth(level) - font.getWidth(power + stacks + time);
      if (font.getWidth(name) > room) {
        name = font.trimToWidth(name, Math.max(0, room - font.getWidth(ELLIPSIS))) + ELLIPSIS;
      }
    }

    MutableText line =
        Text.literal(name)
            .append(level)
            .formatted(row.positive() ? Formatting.GREEN : Formatting.RED);
    line.append(Text.literal(power).formatted(Formatting.WHITE));
    line.append(Text.literal(stacks).formatted(Formatting.DARK_GRAY));
    line.append(Text.literal(time).formatted(Formatting.GRAY));
    return line;
  }

  private static Text levelText(int level) {
    return level >= 2 && level <= 10
        ? Text.literal(" ").append(Text.translatable("enchantment.level." + level))
        : Text.empty();
  }
}
