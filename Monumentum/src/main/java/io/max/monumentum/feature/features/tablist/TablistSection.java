package io.max.monumentum.feature.features.tablist;

import static io.max.monumentum.util.Splicer.cut;
import static io.max.monumentum.util.Splicer.runs;

import io.max.monumentum.api.MonumentumApi;
import io.max.monumentum.api.shard.ShardId;
import io.max.monumentum.config.MonumentumConfig;
import io.max.monumentum.util.Splicer.Run;
import io.max.monumentum.util.TablistMosaic;
import java.util.Locale;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.IntStream;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;

enum TablistSection {
  TIMERS("Clocks", 0xFFFFFFFF, false, h -> false, (raw, o) -> raw),
  PATREON_SHRINE(
      "Shrines", 0xFFFFAA00, false, h -> h.contains("patreon"), (raw, o) -> shrines(raw)),
  CUSTOM_EFFECTS(
      "Effects",
      0xFFFFAA00,
      false,
      h -> h.contains("effects"),
      (raw, o) -> Text.literal(raw.getString())),
  FRIENDS(
      "Friends",
      0xFF55FFFF,
      true,
      h -> h.equals("friends"),
      (raw, o) -> TablistMosaic.replaceShards(raw, o.showShardEmojis)),
  GUILD("Guild", 0xFF79EF61, true, h -> h.equals("guild"), TablistSection::guild),
  MODERATORS(
      "Moderators",
      0xFFD35C56,
      true,
      h -> h.equals("moderators"),
      (raw, o) -> TablistMosaic.replaceShards(raw, o.showShardEmojis)),
  PLAYERS(
      "Players",
      0xFFFFFFFF,
      true,
      h -> h.equals("players"),
      (raw, o) ->
          onShardServer() ? sameShard(raw) : TablistMosaic.replaceShards(raw, o.showShardEmojis)),
  UNKNOWN("Null", 0xFFFFFFFF, false, h -> false, (raw, o) -> raw);

  private static final Pattern GUILD_PREFIX = Pattern.compile("\\[.*?]\\s*");
  private static final int GREY = 0xAAAAAA;

  private static final Set<String> SHARD_SERVERS =
      Set.of(
          "server.playmonumenta.com",
          "eu.playmonumenta.com",
          "monumenta-17.playmonumenta.com",
          "server-as.playmonumenta.com",
          "server-na.playmonumenta.com");

  private final String title;
  private final int titleColor;
  private final boolean hasPlayerHeads;
  private final Predicate<String> isHeader;
  private final BiFunction<Text, MonumentumConfig.Tablist, Text> entry;

  /**
   * @param title the name drawn in the box's title
   * @param titleColor the title color used when the server does not send one
   * @param hasPlayerHeads whether the rows are players, drawn with their heads
   * @param isHeader whether a cleaned-up header text starts this section
   * @param entry cleans one row of this section; null means the row is hidden
   */
  TablistSection(
      String title,
      int titleColor,
      boolean hasPlayerHeads,
      Predicate<String> isHeader,
      BiFunction<Text, MonumentumConfig.Tablist, Text> entry) {
    this.title = title;
    this.titleColor = titleColor;
    this.hasPlayerHeads = hasPlayerHeads;
    this.isHeader = isHeader;
    this.entry = entry;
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

  int[] columnsFor(int columns, boolean grouped) {
    if (!grouped || columns <= 1) {
      return IntStream.range(0, columns).toArray();
    }
    int right = columns - 1;
    return switch (this) {
      case TIMERS, PATREON_SHRINE, CUSTOM_EFFECTS -> new int[] {0};
      case PLAYERS -> new int[] {right};
      default -> columns == 2 ? new int[] {right} : IntStream.range(1, right).toArray();
    };
  }

  @Nullable
  Text cleanRow(Text raw, MonumentumConfig.Tablist options) {
    return entry.apply(raw, options);
  }

  static TablistSection fromHeader(String raw) {
    String clean = TablistMosaic.stripLegacy(raw).toLowerCase(Locale.ROOT).trim();
    for (TablistSection s : values()) {
      if (s.isHeader.test(clean)) {
        return s;
      }
    }
    return UNKNOWN;
  }

  private static boolean onShardServer() {
    ServerInfo server = MinecraftClient.getInstance().getCurrentServerEntry();
    if (server == null) {
      return false;
    }
    String host = server.address.split(":")[0].toLowerCase(Locale.ROOT);
    return SHARD_SERVERS.contains(host);
  }

  private static Text sameShard(Text node) {
    ShardId current = MonumentumApi.shards().context().shardId();
    Matcher m = TablistMosaic.SHARD_TAG.matcher(node.getString());
    while (m.find()) {
      if (isShard(m, current)) {
        return cut(node, m.start(), m.end());
      }
    }
    return Text.empty();
  }

  private static Text guild(Text node, MonumentumConfig.Tablist options) {
    Text processed = TablistMosaic.replaceShards(node, options.showShardEmojis);
    if (!options.showGuildTag) {
      return processed;
    }
    Matcher m = GUILD_PREFIX.matcher(processed.getString());
    return m.find() ? cut(processed, m.start(), m.end()) : processed;
  }

  private static boolean isShard(Matcher m, ShardId current) {
    String instance = m.group(2) == null ? "1" : m.group(2);
    String here = current.hasInstance() ? String.valueOf(current.instance()) : "1";
    return m.group(1).equals(current.name()) && instance.equals(here);
  }

  @Nullable
  private static Text shrines(Text node) {
    MutableText out = Text.empty();
    boolean any = false;
    for (Run run : runs(node)) {
      String text = run.text();
      int split =
          text.contains(" is") ? text.indexOf(" is") : text.contains(":") ? text.indexOf(":") : -1;
      if (split > 0) {
        String status = text.substring(split + 1).trim();
        if (status.matches(".*\\d+m.*")) {
          out.append(Text.literal(text.substring(0, split).trim()).setStyle(run.own()));
          out.append(
              Text.literal(" ~" + TablistMosaic.stripLegacy(status))
                  .styled(s -> s.withColor(GREY)));
          any = true;
        }
      } else if (!text.isBlank()) {
        out.append(Text.literal(text).setStyle(run.own()));
        any = true;
      }
    }
    return any ? out : null;
  }
}
