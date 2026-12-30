package io.max.monumentum.feature.tablist;

import io.max.monumentum.api.MonumentumApi;
import io.max.monumentum.api.effect.Effect;
import io.max.monumentum.client.mixin.accessor.PlayerListHudAccessor;
import io.max.monumentum.config.TablistConfig;
import io.max.monumentum.util.EffectFormat;
import io.max.monumentum.util.Kaleidoscope;
import io.max.monumentum.util.TablistMosaic;
import io.max.monumentum.util.Orasomn;
import io.max.monumentum.util.font.Glyph;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;

final class TablistModel {
  static final class TablistSectionRows {
    final List<TablistEntry> entries = new ArrayList<>();
    @Nullable Integer serverColor;
  }

  private static final Comparator<PlayerListEntry> BY_SLOT =
      Comparator.comparing(entry -> entry.getProfile().getName());

  private final Map<TablistSection, TablistSectionRows> sections =
      new EnumMap<>(TablistSection.class);

  @Nullable Text guildTag;

  private TablistModel() {}

  static TablistModel build(ClientPlayNetworkHandler connection, TablistConfig settings) {
    TablistModel model = new TablistModel();
    model.readSlots(connection, settings);
    model.addOwnRows(settings);
    return model;
  }

  TablistSectionRows section(TablistSection section) {
    return sections.computeIfAbsent(section, s -> new TablistSectionRows());
  }

  private void readSlots(ClientPlayNetworkHandler connection, TablistConfig settings) {
    TablistSection current = null;
    List<PlayerListEntry> slots =
        connection.getPlayerList().stream()
            .filter(entry -> entry.getProfile().getName().startsWith("|slot_"))
            .filter(entry -> entry.getDisplayName() != null)
            .sorted(BY_SLOT)
            .toList();

    for (PlayerListEntry slot : slots) {
      Text name = slot.getDisplayName();
      String raw = name.getString().trim();
      if (raw.isEmpty()) {
        current = null;
        continue;
      }
      if (!raw.startsWith("<")) {
        TablistSection header = TablistSection.fromHeader(raw);
        if (header != TablistSection.UNKNOWN) {
          current = header;
          if (settings.inheritServerColors && header != TablistSection.GUILD) {
            Integer rgb = TablistMosaic.leadingColor(name);
            section(header).serverColor = rgb == null ? null : Kaleidoscope.withAlpha(rgb, 0xFF);
          }
          continue;
        }
      }
      if (current == null) {
        continue;
      }
      if (current == TablistSection.GUILD && settings.showGuildTag && guildTag == null) {
        guildTag = TablistMosaic.guildTag(name);
      }
      addPlayer(current, name, slot, settings);
    }
  }

  private void addPlayer(
      TablistSection section, Text raw, PlayerListEntry slot, TablistConfig settings) {
    Text shown = section.cleanRow(raw, settings);
    if (shown == null || shown.getString().isBlank()) {
      return;
    }
    section(section)
        .entries
        .add(
            new TablistEntry(
                shown, section.hasPlayerHeads() ? slot.getSkinTextures().texture() : null));
  }

  private void addOwnRows(TablistConfig settings) {
    if (settings.showResetTimers) {
      Text clock = Glyph.CLOCK.text(Kaleidoscope.WHITE);
      addLine(TablistSection.TIMERS, TimerRow.of(clock, "Next day", Orasomn.untilNextDay()));
      addLine(TablistSection.TIMERS, TimerRow.of(clock, "Next week", Orasomn.untilNextWeek()));
    }
    for (Text bossTimer : BossTimers.rows(footer(), settings.showShardEmojis)) {
      addLine(TablistSection.TIMERS, bossTimer);
    }
    List<Effect> effects = MonumentumApi.effects().effects();
    if (!effects.isEmpty()) {
      List<TablistEntry> rows = section(TablistSection.CUSTOM_EFFECTS).entries;
      rows.clear();
      for (Effect effect : effects) {
        rows.add(new TablistEntry(effectRow(effect), null));
      }
    }
  }

  private void addLine(TablistSection section, Text line) {
    section(section).entries.add(new TablistEntry(line, null));
  }

  private static MutableText effectRow(Effect effect) {
    Kaleidoscope nameColor = effect.positive() ? Kaleidoscope.GREEN : Kaleidoscope.RED;
    MutableText line = Text.literal(effect.name()).withColor(nameColor.rgb());
    if (effect.power() != 0) {
      String power = EffectFormat.power(effect.power(), effect.percentage());
      line.append(Text.literal(" " + power).withColor(Kaleidoscope.WHITE.rgb()));
    }
    return line.append(TimerRow.time(Orasomn.ticks(effect.remainingTicks())));
  }

  private static Text footer() {
    Text footer =
        ((PlayerListHudAccessor) MinecraftClient.getInstance().inGameHud.getPlayerListHud())
            .monumentum$getFooter();
    return footer == null ? Text.empty() : footer;
  }
}
