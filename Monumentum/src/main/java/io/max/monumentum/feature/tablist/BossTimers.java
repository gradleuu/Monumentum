package io.max.monumentum.feature.tablist;

import static io.max.monumentum.util.Splicer.runs;

import io.max.monumentum.util.Kaleidoscope;
import io.max.monumentum.util.Splicer.Run;
import io.max.monumentum.util.TablistMosaic;
import io.max.monumentum.util.font.Glyph;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

final class BossTimers {
  private static final Pattern BOSS =
      Pattern.compile(
          "(?<name>.+?)(?: <?(?<shard>(?:valley|isles|ring)(?:-[a-z]{2,3})?(?:-\\d+)?)>?)?"
              + " (?<status>in[- ]progress|\\d+[dhms](?: \\d+[dhms])*)",
          Pattern.CASE_INSENSITIVE);
  private static final Pattern MAINTENANCE =
      Pattern.compile("maintenance(?: in\\b)?(?<time>.*)", Pattern.CASE_INSENSITIVE);

  private static final String SHARD_IF_MISSING = "ring";

  private BossTimers() {}

  static List<Text> rows(Text footer, boolean shardEmojis) {
    List<Text> rows = new ArrayList<>();
    for (Text entry : entries(footer)) {
      String plain = plain(entry);
      if (!plain.isEmpty() && !plain.toLowerCase(Locale.ROOT).contains("total players")) {
        rows.add(row(entry, plain, shardEmojis));
      }
    }
    return rows;
  }

  private static Text row(Text entry, String plain, boolean shardEmojis) {
    Matcher maintenance = MAINTENANCE.matcher(plain);
    if (maintenance.find()) {
      return TimerRow.of(Glyph.DEBUG.get(), "Maintenance", maintenance.group("time").trim());
    }
    Matcher boss = BOSS.matcher(plain);
    if (!boss.matches()) {
      return Text.literal(plain);
    }
    String shard = boss.group("shard") == null ? SHARD_IF_MISSING : boss.group("shard");
    Integer color = TablistMosaic.leadingColor(entry);
    Text shardShown =
        TablistMosaic.replaceShards(
            Text.literal("<" + shard.toLowerCase(Locale.ROOT) + ">"), shardEmojis);
    int nameColor = color == null ? Kaleidoscope.WHITE.rgb() : color;
    return TimerRow.of(shardShown, boss.group("name"), nameColor, boss.group("status"));
  }

  private static List<Text> entries(Text footer) {
    List<Text> entries = new ArrayList<>();
    MutableText current = Text.empty();
    for (Run run : runs(footer)) {
      String[] parts = run.text().split("[|\\n]", -1);
      for (int i = 0; i < parts.length; i++) {
        if (i > 0) {
          entries.add(current);
          current = Text.empty();
        }
        current.append(Text.literal(parts[i]).setStyle(run.effective()));
      }
    }
    entries.add(current);
    return entries;
  }

  private static String plain(Text entry) {
    return TablistMosaic.stripLegacy(entry.getString())
        .replace(':', ' ')
        .replaceAll("[\\s\\u00A0]+", " ")
        .trim();
  }
}
