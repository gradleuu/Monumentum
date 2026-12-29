package io.max.monumentum.feature.tablist;

import static io.max.monumentum.util.Splicer.runs;

import io.max.monumentum.api.MonumentumApi;
import io.max.monumentum.api.effect.Effect;
import io.max.monumentum.client.mixin.accessor.PlayerListHudAccessor;
import io.max.monumentum.config.MonumentumConfig;
import io.max.monumentum.util.EffectFormat;
import io.max.monumentum.util.Splicer.Run;
import io.max.monumentum.util.TablistMosaic;
import io.max.monumentum.util.Orasomn;
import io.max.monumentum.util.font.Glyph;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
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

  static TablistModel build(ClientPlayNetworkHandler connection, MonumentumConfig.Tablist settings) {
    TablistModel model = new TablistModel();
    model.readSlots(connection, settings);
    model.addOwnRows(settings);
    return model;
  }

  TablistSectionRows section(TablistSection section) {
    return sections.computeIfAbsent(section, s -> new TablistSectionRows());
  }

  private void readSlots(ClientPlayNetworkHandler connection, MonumentumConfig.Tablist settings) {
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
            section(header).serverColor = rgb == null ? null : 0xFF000000 | rgb;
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
      TablistSection section, Text raw, PlayerListEntry slot, MonumentumConfig.Tablist settings) {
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

  private void addOwnRows(MonumentumConfig.Tablist settings) {
    if (settings.showResetTimers) {
      addLine(TablistSection.TIMERS, timerRow("Next day", Orasomn.untilNextDay()));
      addLine(TablistSection.TIMERS, timerRow("Next week", Orasomn.untilNextWeek()));
    }
    for (Text bossTimer : footerTimers(footer(), settings.inheritServerColors)) {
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

  private static Text timerRow(String label, String value) {
    return Text.empty()
        .append(Glyph.CLOCK.text(0xFFFFFF))
        .append(Text.literal(" "))
        .append(Text.literal(label + ": ").styled(s -> s.withColor(0xAAAAAA)))
        .append(Text.literal(value).styled(s -> s.withColor(0xFFFFFF)));
  }

  private static MutableText effectRow(Effect effect) {
    MutableText line =
        Text.literal(effect.name())
            .styled(s -> s.withColor(effect.positive() ? 0x55FF55 : 0xFF5555));
    if (effect.power() != 0) {
      String power = EffectFormat.power(effect.power(), effect.percentage());
      line.append(Text.literal(" " + power).styled(s -> s.withColor(0xFFFFFF)));
    }
    return line.append(
        Text.literal(" " + Orasomn.ticks(effect.remainingTicks())).styled(s -> s.withColor(0x777777)));
  }

  private static Text footer() {
    Text footer =
        ((PlayerListHudAccessor) MinecraftClient.getInstance().inGameHud.getPlayerListHud())
            .monumentum$getFooter();
    return footer == null ? Text.empty() : footer;
  }

  private static List<Text> footerTimers(Text footer, boolean keepStyle) {
    List<MutableText> segments = new ArrayList<>();
    MutableText current = Text.empty();
    for (Run run : runs(footer)) {
      String[] parts = run.text().replace(":", "").split("\\s*\\|\\s*", -1);
      for (int i = 0; i < parts.length; i++) {
        if (i > 0) {
          segments.add(current);
          current = Text.empty();
        }
        if (!parts[i].isEmpty()) {
          MutableText piece = Text.literal(parts[i]);
          current.append(keepStyle ? piece.setStyle(run.effective()) : piece);
        }
      }
    }
    segments.add(current);

    List<Text> result = new ArrayList<>();
    for (MutableText segment : segments) {
      String flat = segment.getString();
      if (!flat.isBlank() && !flat.toLowerCase(Locale.ROOT).contains("total players")) {
        result.add(segment);
      }
    }
    return result;
  }
}
