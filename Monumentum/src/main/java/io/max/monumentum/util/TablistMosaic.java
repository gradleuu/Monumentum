package io.max.monumentum.util;

import static io.max.monumentum.util.Splicer.appendPiece;
import static io.max.monumentum.util.Splicer.runs;

import io.max.monumentum.api.MonumentumApi;
import io.max.monumentum.api.shard.Shard;
import io.max.monumentum.api.shard.ShardId;
import io.max.monumentum.util.Splicer.Run;
import io.max.monumentum.util.font.Glyph;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;
import org.jetbrains.annotations.Nullable;

public final class TablistMosaic {
  public static final Pattern SHARD_TAG =
      Pattern.compile("<([a-z0-9]+(?:-[a-z]{2,3})?(?:-\\d+)?)>");
  private static final Pattern GUILD_TAG = Pattern.compile("\\[(\\w+)]");
  private static final Pattern LEGACY_CODE = Pattern.compile("§.");
  private static final String SMALL_CAPS = "ᴀʙᴄᴅᴇꜰɢʜɪᴊᴋʟᴍɴᴏᴘꞯʀꜱᴛᴜᴠᴡxʏᴢ";

  private TablistMosaic() {}

  public static MutableText replaceShards(Text node, boolean emojis) {
    MutableText out = Text.empty();
    for (Run run : runs(node)) {
      String text = run.text();
      Matcher m = SHARD_TAG.matcher(text);
      int last = 0;
      while (m.find()) {
        appendPiece(out, text.substring(last, m.start()), run.own());
        ShardId id = ShardId.parse(m.group(1));
        Shard shard = emojis ? MonumentumApi.shards().byId(id.name()) : Shard.UNKNOWN;
        out.append(shardTag(shard, id, run.own()));
        last = m.end();
      }
      appendPiece(out, text.substring(last), run.own());
    }
    return out;
  }

  public static MutableText shardTag(Shard shard, ShardId id, Style style) {
    Style bright = style.withColor(Kaleidoscope.LIGHT_GREY.rgb());
    if (shard.isUnknown()) {
      String region = id.hasRegion() ? "-" + id.region() : "";
      String instance = id.hasInstance() ? "-" + id.instance() : "";
      return Text.literal(id.name() + region + instance).setStyle(bright);
    }
    MutableText tag = Text.empty().append(shardEmoji(shard));
    if (id.hasInstance()) {
      tag.append(Glyph.thinSpace())
          .append(Text.literal(String.valueOf(id.instance())).setStyle(bright));
    }
    if (id.hasRegion()) {
      tag.append(Glyph.thinSpace())
          .append(
              Text.literal(smallCaps(id.region()))
                  .setStyle(style.withColor(Kaleidoscope.GREY.rgb())));
    }
    return tag;
  }

  private static String smallCaps(String text) {
    StringBuilder out = new StringBuilder(text.length());
    for (char c : text.toCharArray()) {
      out.append(c >= 'a' && c <= 'z' ? SMALL_CAPS.charAt(c - 'a') : c);
    }
    return out.toString();
  }

  public static MutableText shardEmoji(Shard shard) {
    return Text.literal(shard.emoji()).setStyle(Style.EMPTY.withFont(Glyph.customFont()));
  }

  @Nullable
  public static Text guildTag(Text raw) {
    Matcher m = GUILD_TAG.matcher(raw.getString());
    return m.find() ? Text.literal(m.group(1)).setStyle(Splicer.styleAt(raw, m.start(1))) : null;
  }

  public static String stripLegacy(String text) {
    return LEGACY_CODE.matcher(text).replaceAll("");
  }

  @Nullable
  public static Integer leadingColor(Text node) {
    for (Run run : runs(node)) {
      if (run.text().isBlank()) {
        continue;
      }
      String text = run.text().stripLeading();
      Integer legacy = null;
      for (int i = 0; i + 1 < text.length() && text.charAt(i) == '§'; i += 2) {
        Formatting f = Formatting.byCode(text.charAt(i + 1));
        if (f != null && f.getColorValue() != null) {
          legacy = f.getColorValue();
        }
      }
      if (legacy != null) {
        return legacy;
      }
      TextColor color = run.effective().getColor();
      return color != null ? color.getRgb() : null;
    }
    return null;
  }
}
