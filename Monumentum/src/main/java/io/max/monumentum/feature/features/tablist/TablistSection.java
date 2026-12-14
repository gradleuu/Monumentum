package io.max.monumentum.feature.features.tablist;

import io.max.monumentum.util.TablistTextUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

public enum TablistSection {
  TIMERS("Clocks", 0xFFFFFFFF, false),

  PATREON_SHRINE("Shrines", 0xFFFFAA00, false) {
    @Override
    boolean matchesHeader(String clean) {
      return clean.contains("patreon");
    }

    @Override
    Text processEntry(Text raw, TablistTextUtil.Options options) {
      return TablistTextUtil.processShrineEntry(raw);
    }
  },

  CUSTOM_EFFECTS("Effects", 0xFFFFAA00, false) {
    @Override
    boolean matchesHeader(String clean) {
      return clean.contains("effects");
    }

    @Override
    Text processEntry(Text raw, TablistTextUtil.Options options) {
      return TablistTextUtil.beautifyEffect(raw);
    }
  },

  FRIENDS("Friends", 0xFF55FFFF, true) {
    @Override
    boolean matchesHeader(String clean) {
      return clean.equals("friends");
    }

    @Override
    Text processEntry(Text raw, TablistTextUtil.Options options) {
      return TablistTextUtil.processPlayerEntry(raw, options);
    }
  },

  GUILD("Guild", 0xFF79EF61, true) {
    @Override
    boolean matchesHeader(String clean) {
      return clean.equals("guild");
    }

    @Override
    Text processEntry(Text raw, TablistTextUtil.Options options) {
      return TablistTextUtil.processGuildEntry(raw, options);
    }
  },

  MODERATORS("Moderators", 0xFFD35C56, true) {
    @Override
    boolean matchesHeader(String clean) {
      return clean.equals("moderators");
    }

    @Override
    Text processEntry(Text raw, TablistTextUtil.Options options) {
      return TablistTextUtil.processPlayerEntry(raw, options);
    }
  },

  PLAYERS("Players", 0xFFFFFFFF, true) {
    @Override
    boolean matchesHeader(String clean) {
      return clean.equals("players");
    }

    @Override
    Text processEntry(Text raw, TablistTextUtil.Options options) {
      return TablistTextUtil.processSameShardEntry(raw, options);
    }
  },

  UNKNOWN("Null", 0xFFFFFFFF, false);

  private final String title;
  private final int titleColor;
  private final boolean hasPlayerHeads;
  private final List<TablistEntry> entries = new ArrayList<>();

  @Nullable private Text detectedTag;

  @Nullable private Integer serverTitleColor;

  TablistSection(String title, int titleColor, boolean hasPlayerHeads) {
    this.title = title;
    this.titleColor = titleColor;
    this.hasPlayerHeads = hasPlayerHeads;
  }

  String getTitle() {
    return title;
  }

  int getTitleColor() {
    return serverTitleColor != null ? serverTitleColor : titleColor;
  }

  public void setServerTitleColor(@Nullable Integer rgb) {
    this.serverTitleColor = rgb == null ? null : 0xFF000000 | rgb;
  }

  boolean hasPlayerHeads() {
    return hasPlayerHeads;
  }

  boolean matchesHeader(String clean) {
    return false;
  }

  Text processEntry(Text raw, TablistTextUtil.Options options) {
    return raw;
  }

  public static TablistSection fromHeader(String raw) {
    String clean = raw.replaceAll("§[0-9a-fk-or]", "").toLowerCase().trim();
    for (TablistSection s : values()) {
      if (s.matchesHeader(clean)) {
        return s;
      }
    }
    return UNKNOWN;
  }

  public void add(
      Text raw,
      @Nullable Identifier slotSkin,
      ClientPlayNetworkHandler connection,
      TablistTextUtil.Options options) {
    Text processed = processEntry(raw, options);
    if (processed == null || processed.getString().isBlank()) {
      return;
    }
    if (hasPlayerHeads && options.showPing()) {
      processed = TablistTextUtil.appendPing(processed, raw, connection);
    }
    entries.add(new TablistEntry(processed, hasPlayerHeads ? slotSkin : null));
  }

  void addComposed(Text line) {
    entries.add(new TablistEntry(line, null));
  }

  public void clear() {
    entries.clear();
    detectedTag = null;
    serverTitleColor = null;
  }

  boolean isEmpty() {
    return entries.isEmpty();
  }

  public List<TablistEntry> getEntries() {
    return entries;
  }

  @Nullable
  Text getDetectedTag() {
    return detectedTag;
  }

  public void setDetectedTag(@Nullable Text detectedTag) {
    this.detectedTag = detectedTag;
  }
}
