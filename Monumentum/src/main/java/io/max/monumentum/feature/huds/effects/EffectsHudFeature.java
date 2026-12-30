package io.max.monumentum.feature.huds.effects;

import io.max.monumentum.Monumentum;
import io.max.monumentum.api.MonumentumApi;
import io.max.monumentum.config.EffectsHudConfig;
import io.max.monumentum.feature.HudFeature;
import io.max.monumentum.feature.huds.effects.EffectCombiner.CombineMode;
import io.max.monumentum.hud.HudBackground;
import io.max.monumentum.util.EffectFormat;
import io.max.monumentum.util.Kaleidoscope;
import io.max.monumentum.util.Orasomn;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class EffectsHudFeature extends HudFeature {
  private static final String ELLIPSIS = "…";

  // the config lines and what they parse to; saving the settings swaps the list for a new one
  private List<String> modeLines;
  private Map<String, CombineMode> modes = Map.of();

  public EffectsHudFeature() {
    super(
        "effects_hud",
        () -> Monumentum.CONFIG.effectsHud,
        Monumentum.HUD_POSITIONS.effectsHud,
        5);
  }

  @Override
  protected List<Text> linesToShow(ClientPlayerEntity player) {
    EffectsHudConfig o = Monumentum.CONFIG.effectsHud;
    List<EffectRow> next =
        new ArrayList<>(MonumentumApi.effects().effects().stream().map(EffectRow::of).toList());
    if (o.combine) {
      if (o.combineModes != modeLines) {
        modeLines = o.combineModes;
        modes = EffectCombiner.parseModes(o.combineModes);
      }
      next = EffectCombiner.combine(next, modes);
    }
    if (o.showVanillaEffects) {
      next.addAll(vanillaRows(player, o.hideHiddenVanillaEffects));
    }

    return next.stream().map(row -> toText(row.toWholeSeconds(), o)).toList();
  }

  @Override
  protected HudBackground background() {
    return Monumentum.CONFIG.effectsHud.background;
  }

  @Override
  protected boolean alignRight() {
    return Monumentum.CONFIG.effectsHud.alignRight;
  }

  @Override
  protected boolean textShadow() {
    return true;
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

  private static Text toText(EffectRow row, EffectsHudConfig o) {
    TextRenderer font = font();
    Text level = levelText(row.level());
    String power =
        row.hasPower() ? " " + EffectFormat.power(Math.abs(row.power()), row.percentage()) : "";
    String stacks = o.showStackCount && row.stacks() > 1 ? " x" + row.stacks() : "";
    String time = row.isInfinite() ? "" : " " + Orasomn.ticks(row.ticks());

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
    line.append(Text.literal(time).withColor(Kaleidoscope.LIGHT_GREY.rgb()));
    return line;
  }

  private static Text levelText(int level) {
    return level >= 2 && level <= 10
        ? Text.literal(" ").append(Text.translatable("enchantment.level." + level))
        : Text.empty();
  }
}
