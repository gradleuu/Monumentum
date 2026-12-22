package io.max.monumentum.feature.features.tablist;

import java.util.Locale;
import java.util.regex.Pattern;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;

enum TablistSection {
  TIMERS("Clocks", 0xFFFFFFFF, false),

  PATREON_SHRINE("Shrines", 0xFFFFAA00, false) {
    @Override
    boolean matchesHeader(String clean) {
      return clean.contains("patreon");
    }

    @Override
    Text processEntry(Text raw, TablistText.Options options) {
      return TablistText.processShrineEntry(raw);
    }
  },

  CUSTOM_EFFECTS("Effects", 0xFFFFAA00, false) {
    @Override
    boolean matchesHeader(String clean) {
      return clean.contains("effects");
    }

    @Override
    Text processEntry(Text raw, TablistText.Options options) {
      return TablistText.beautifyEffect(raw);
    }
  },

  FRIENDS("Friends", 0xFF55FFFF, true) {
    @Override
    boolean matchesHeader(String clean) {
      return clean.equals("friends");
    }

    @Override
    Text processEntry(Text raw, TablistText.Options options) {
      return TablistText.processPlayerEntry(raw, options);
    }
  },

  GUILD("Guild", 0xFF79EF61, true) {
    @Override
    boolean matchesHeader(String clean) {
      return clean.equals("guild");
    }

    @Override
    Text processEntry(Text raw, TablistText.Options options) {
      return TablistText.processGuildEntry(raw, options);
    }
  },

  MODERATORS("Moderators", 0xFFD35C56, true) {
    @Override
    boolean matchesHeader(String clean) {
      return clean.equals("moderators");
    }

    @Override
    Text processEntry(Text raw, TablistText.Options options) {
      return TablistText.processPlayerEntry(raw, options);
    }
  },

  PLAYERS("Players", 0xFFFFFFFF, true) {
    @Override
    boolean matchesHeader(String clean) {
      return clean.equals("players");
    }

    @Override
    Text processEntry(Text raw, TablistText.Options options) {
      return TablistText.processSameShardEntry(raw, options);
    }
  },

  UNKNOWN("Null", 0xFFFFFFFF, false);

  private static final Pattern LEGACY_CODES = Pattern.compile("§[0-9a-fk-or]");

  private final String title;
  private final int titleColor;
  private final boolean hasPlayerHeads;

  TablistSection(String title, int titleColor, boolean hasPlayerHeads) {
    this.title = title;
    this.titleColor = titleColor;
    this.hasPlayerHeads = hasPlayerHeads;
  }

  String title() {
    return title;
  }

  int titleColor() {
    return titleColor;
  }

  boolean hasPlayerHeads() {
    return hasPlayerHeads;
  }

  boolean matchesHeader(String clean) {
    return false;
  }

  @Nullable
  Text processEntry(Text raw, TablistText.Options options) {
    return raw;
  }

  static TablistSection fromHeader(String raw) {
    String clean = LEGACY_CODES.matcher(raw).replaceAll("").toLowerCase(Locale.ROOT).trim();
    for (TablistSection s : values()) {
      if (s.matchesHeader(clean)) {
        return s;
      }
    }
    return UNKNOWN;
  }
}
