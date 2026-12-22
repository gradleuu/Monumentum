package io.max.monumentum.feature.features.tablist;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;

final class TablistModel {
  static final class Section {
    private final List<TablistEntry> entries = new ArrayList<>();
    private @Nullable Integer serverColor;

    List<TablistEntry> entries() {
      return entries;
    }

    @Nullable
    Integer serverColor() {
      return serverColor;
    }
  }

  private static final Comparator<PlayerListEntry> BY_SLOT =
      Comparator.comparing(entry -> entry.getProfile().getName());

  private final Map<TablistSection, Section> sections = new EnumMap<>(TablistSection.class);
  private @Nullable Text guildTag;

  private TablistModel() {}

  static TablistModel read(ClientPlayNetworkHandler connection, TablistText.Options options) {
    TablistModel model = new TablistModel();
    Map<String, Integer> latencies =
        options.showPing() ? TablistText.latencies(connection) : Map.of();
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
          if (options.inheritServerColors() && header != TablistSection.GUILD) {
            Integer rgb = TablistText.serverColor(name);
            model.section(header).serverColor = rgb == null ? null : 0xFF000000 | rgb;
          }
          continue;
        }
      }
      if (current == null) {
        continue;
      }
      if (current == TablistSection.GUILD && options.showGuildTag() && model.guildTag == null) {
        model.guildTag = TablistText.detectGuildTag(name);
      }
      model.add(current, name, slot, options, latencies);
    }
    return model;
  }

  private void add(
      TablistSection section,
      Text raw,
      PlayerListEntry slot,
      TablistText.Options options,
      Map<String, Integer> latencies) {
    Text shown = section.processEntry(raw, options);
    if (shown == null || shown.getString().isBlank()) {
      return;
    }
    if (section.hasPlayerHeads() && options.showPing()) {
      shown = TablistText.appendPing(shown, raw, latencies);
    }
    section(section)
        .entries
        .add(new TablistEntry(shown, section.hasPlayerHeads() ? slot.getSkinTextures().texture() : null));
  }

  Section section(TablistSection section) {
    return sections.computeIfAbsent(section, s -> new Section());
  }

  void addLine(TablistSection section, Text line) {
    section(section).entries.add(new TablistEntry(line, null));
  }

  void replaceLines(TablistSection section, List<Text> lines) {
    List<TablistEntry> entries = section(section).entries;
    entries.clear();
    lines.forEach(line -> entries.add(new TablistEntry(line, null)));
  }

  @Nullable
  Text guildTag() {
    return guildTag;
  }
}
