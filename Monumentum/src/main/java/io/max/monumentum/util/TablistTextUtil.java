package io.max.monumentum.util;

import io.max.monumentum.api.MonumentumApi;
import io.max.monumentum.api.shard.Shard;
import io.max.monumentum.api.shard.ShardContext;
import io.max.monumentum.api.shard.ShardId;
import io.max.monumentum.feature.features.tablist.TablistSection;
import io.max.monumentum.util.font.Glyph;
import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.IntStream;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.MutableText;
import net.minecraft.text.PlainTextContent;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.jetbrains.annotations.Nullable;

public final class TablistTextUtil {
  private static final Pattern SHARD_PATTERN = Pattern.compile("<([a-z0-9]+)(?:-(\\d+))?>");

  private static final Pattern GUILD_TAG_CAPTURE = Pattern.compile("\\[(\\w+)]");

  private static final Pattern GUILD_TAG_STRIP = Pattern.compile("\\[.*?]\\s*");

  private TablistTextUtil() {}

  public record Options(
      boolean showShardEmojis,
      boolean expandedPlayerlist,
      boolean showPing,
      boolean showGuildTag,
      boolean inheritServerColors) {}

  public static Text processPlayerEntry(Text original, Options options) {
    return replaceShards(original, options);
  }

  public static Text processGuildEntry(Text original, Options options) {
    Text processed = replaceShards(original, options);
    if (!options.showGuildTag()) {
      return processed;
    }
    Matcher tag = GUILD_TAG_STRIP.matcher(processed.getString());
    if (tag.find()) {
      return stripMatch(processed, tag.start(), tag.end());
    }
    return processed;
  }

  public static Text processSameShardEntry(Text original, Options options) {
    if (options.expandedPlayerlist()) {
      return replaceShards(original, options);
    }
    return processPlayersOnSameShard(original);
  }

  public static Text processShrineEntry(Text original) {
    return replaceShrine(original);
  }

  public static void parse(ClientPlayNetworkHandler connection, Options options) {
    for (TablistSection section : TablistSection.values()) {
      section.clear();
    }

    TablistSection current = null;
    Text guildTag = null;

    List<PlayerListEntry> slots =
        connection.getPlayerList().stream()
            .filter(entry -> entry.getProfile().getName().startsWith("|slot_"))
            .sorted(Comparator.comparing(entry -> entry.getProfile().getName()))
            .filter(entry -> entry.getDisplayName() != null)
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
            header.setServerTitleColor(serverColor(name));
          }
          continue;
        }
      }

      if (current != null) {
        if (current == TablistSection.GUILD && options.showGuildTag() && guildTag == null) {
          guildTag = detectGuildTag(name);
        }
        current.add(name, slot.getSkinTextures().texture(), connection, options);
      }
    }

    TablistSection.GUILD.setDetectedTag(options.showGuildTag() ? guildTag : null);
  }

  @Nullable
  static Integer serverColor(Text node) {
    record Run(Text text, @Nullable Integer inherited) {}
    Deque<Run> stack = new ArrayDeque<>();
    stack.push(new Run(node, null));
    while (!stack.isEmpty()) {
      Run run = stack.pop();
      var own = run.text().getStyle().getColor();
      Integer color = own != null ? Integer.valueOf(own.getRgb()) : run.inherited();

      List<Text> siblings = run.text().getSiblings();
      for (int i = siblings.size() - 1; i >= 0; i--) {
        stack.push(new Run(siblings.get(i), color));
      }

      if (!(run.text().getContent() instanceof PlainTextContent.Literal literal)
          || literal.string().isBlank()) {
        continue;
      }
      String text = literal.string().stripLeading();
      Integer legacy = null;
      for (int i = 0; i + 1 < text.length() && text.charAt(i) == '\u00a7'; i += 2) {
        Formatting f = Formatting.byCode(text.charAt(i + 1));
        if (f != null && f.getColorValue() != null) {
          legacy = f.getColorValue();
        }
      }
      return legacy != null ? legacy : color;
    }
    return null;
  }

  private static MutableText processPlayersOnSameShard(Text node) {
    Matcher matcher = SHARD_PATTERN.matcher(node.getString());
    ShardContext context = MonumentumApi.shards().context();

    while (matcher.find()) {
      if (isSameShard(matcher, context.shardId())) {
        return stripMatch(node, matcher.start(), matcher.end());
      }
    }
    return Text.empty();
  }

  private static boolean isSameShard(Matcher matcher, ShardId currentShardId) {
    String shardName = matcher.group(1);
    String shardInstance = matcher.group(2) == null ? "1" : matcher.group(2);
    String currentInstance = normalizedInstance(currentShardId);
    return shardName.equals(currentShardId.name()) && shardInstance.equals(currentInstance);
  }

  private static String normalizedInstance(ShardId shardId) {
    return shardId.hasInstance() ? String.valueOf(shardId.instance()) : "1";
  }

  private static MutableText stripMatch(Text node, int start, int end) {
    MutableText result = Text.empty();
    int offset = 0;

    Deque<Text> stack = new ArrayDeque<>();
    stack.push(node);

    while (!stack.isEmpty()) {
      Text current = stack.pop();
      List<Text> siblings = current.getSiblings();

      IntStream.iterate(siblings.size() - 1, i -> i >= 0, i -> i - 1)
          .mapToObj(siblings::get)
          .forEachOrdered(stack::push);

      if (!(current.getContent() instanceof PlainTextContent.Literal literal)) {
        continue;
      }

      String ownText = literal.string();
      if (ownText.isEmpty()) {
        continue;
      }

      Style style = current.getStyle();
      int nodeStart = offset;

      int keepBeforeEnd = Math.min(ownText.length(), Math.max(0, start - nodeStart));
      if (keepBeforeEnd > 0) {
        result.append(Text.literal(ownText.substring(0, keepBeforeEnd)).setStyle(style));
      }

      int keepAfterStart = Math.max(0, end - nodeStart);
      if (keepAfterStart < ownText.length()) {
        String remainder = ownText.substring(keepAfterStart);
        if (result.getString().isEmpty()) {
          remainder = remainder.stripLeading();
        }
        result.append(Text.literal(remainder).setStyle(style));
      }
      offset += ownText.length();
    }
    return result;
  }

  private static MutableText replaceShards(Text node, Options options) {
    MutableText out = Text.empty();

    if (node.getContent() instanceof PlainTextContent.Literal literal) {
      String text = literal.string();
      Style style = node.getStyle();

      Matcher m = SHARD_PATTERN.matcher(text);
      int last = 0;

      while (m.find()) {
        if (m.start() > last) {
          out.append(Text.literal(text.substring(last, m.start())).setStyle(style));
        }

        String number = m.group(2) == null ? "1" : m.group(2);
        if (options.showShardEmojis()) {
          Shard shard = MonumentumApi.shards().byId(m.group(1));
          out.append(
              Text.literal(shard.emoji()).setStyle(Style.EMPTY.withFont(Glyph.customFont())));
          out.append(
              Text.literal(" (" + number + ")").setStyle(style).formatted(Formatting.DARK_GRAY));
        } else {
          out.append(Text.literal(m.group(1) + "-" + number).styled(s -> s.withColor(0xAAAAAA)));
        }

        last = m.end();
      }

      if (last < text.length()) {
        out.append(Text.literal(text.substring(last)).setStyle(style));
      }
    }

    for (Text sibling : node.getSiblings()) {
      out.append(replaceShards(sibling, options));
    }
    return out;
  }

  static Text replaceShrine(Text node) {
    MutableText out = Text.empty();
    boolean hasContent = false;

    if (node.getContent() instanceof PlainTextContent.Literal literal) {
      String text = literal.string();
      Style style = node.getStyle();

      int splitIndex =
          text.contains(" is") ? text.indexOf(" is") : text.contains(":") ? text.indexOf(":") : -1;

      if (splitIndex > 0) {
        String shrineName = text.substring(0, splitIndex).trim();
        String status = text.substring(splitIndex + 1).trim();
        boolean isActive = status.matches(".*\\d+m.*");

        if (isActive) {
          out.append(Text.literal(shrineName).setStyle(style));
          out.append(
              Text.literal(" ~" + status.replaceAll("§.", "")).styled(s -> s.withColor(0xAAAAAA)));
          hasContent = true;
        }
      } else if (!text.isBlank()) {
        out.append(Text.literal(text).setStyle(style));
        hasContent = true;
      }
    }

    for (Text sibling : node.getSiblings()) {
      Text processed = replaceShrine(sibling);
      if (processed != null && !processed.getString().isBlank()) {
        out.append(processed);
        hasContent = true;
      }
    }

    return hasContent ? out : null;
  }

  public static MutableText beautifyEffect(Text node) {
    MutableText out = Text.empty();

    if (node.getContent() instanceof PlainTextContent.Literal literal) {
      String text = literal.string();
      out.append(text);
    }

    return out;
  }

  public static Text appendPing(Text processed, Text raw, ClientPlayNetworkHandler connection) {
    String cleanName = cleanPlayerName(raw.getString());
    if (cleanName.isEmpty()) {
      return processed;
    }

    for (PlayerListEntry real : connection.getPlayerList()) {
      String profileName = real.getProfile().getName();
      if (!profileName.startsWith("|slot_") && profileName.equals(cleanName)) {
        int ping = real.getLatency();
        return Text.empty()
            .append(processed)
            .append(Text.literal(" " + ping + "ms").styled(s -> s.withColor(pingColor(ping))));
      }
    }
    return processed;
  }

  private static int pingColor(int ping) {
    if (ping < 0) {
      return 0xAAAAAA;
    }
    if (ping <= 75) {
      return 0x55FF55;
    }
    if (ping <= 150) {
      return 0xFFFF55;
    }
    if (ping <= 300) {
      return 0xFFAA00;
    }
    return 0xFF5555;
  }

  private static String cleanPlayerName(String raw) {
    String stripped = SHARD_PATTERN.matcher(raw.trim()).replaceAll("").trim();
    Matcher tag = GUILD_TAG_STRIP.matcher(stripped);
    while (tag.lookingAt()) {
      stripped = stripped.substring(tag.end()).trim();
      tag = GUILD_TAG_STRIP.matcher(stripped);
    }
    return stripped;
  }

  @Nullable
  public static Text detectGuildTag(Text raw) {
    Matcher m = GUILD_TAG_CAPTURE.matcher(raw.getString());
    if (m.find()) {
      Style style = styleAt(raw, m.start(1));
      return Text.literal(m.group(1)).setStyle(style);
    }
    return null;
  }

  private static Style styleAt(Text node, int targetIndex) {
    int offset = 0;
    Deque<Text> stack = new ArrayDeque<>();
    stack.push(node);

    while (!stack.isEmpty()) {
      Text current = stack.pop();
      List<Text> siblings = current.getSiblings();

      IntStream.iterate(siblings.size() - 1, i -> i >= 0, i -> i - 1)
          .mapToObj(siblings::get)
          .forEachOrdered(stack::push);

      if (!(current.getContent() instanceof PlainTextContent.Literal literal)) {
        continue;
      }

      String ownText = literal.string();
      if (targetIndex >= offset && targetIndex < offset + ownText.length()) {
        return current.getStyle();
      }
      offset += ownText.length();
    }
    return Style.EMPTY;
  }
}
