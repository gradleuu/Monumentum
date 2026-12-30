package io.max.monumentum.util;

import static io.max.monumentum.util.Splicer.appendPiece;
import static io.max.monumentum.util.Splicer.runs;

import io.max.monumentum.api.MonumentumApi;
import io.max.monumentum.api.shard.Shard;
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
  public static final Pattern SHARD_TAG = Pattern.compile("<([a-z0-9]+)(?:-(\\d+))?>");
  private static final Pattern GUILD_TAG = Pattern.compile("\\[(\\w+)]");
  private static final Pattern LEGACY_CODE = Pattern.compile("§.");

  private TablistMosaic() {}

  public static MutableText replaceShards(Text node, boolean emojis) {
    MutableText out = Text.empty();
    for (Run run : runs(node)) {
      String text = run.text();
      Matcher m = SHARD_TAG.matcher(text);
      int last = 0;
      while (m.find()) {
        appendPiece(out, text.substring(last, m.start()), run.own());
        String number = m.group(2) == null ? "1" : m.group(2);
        Shard shard = emojis ? MonumentumApi.shards().byId(m.group(1)) : Shard.UNKNOWN;
        if (shard.isUnknown()) {
          out.append(
              Text.literal(m.group(1) + "-" + number).withColor(Kaleidoscope.GREY.rgb()));
        } else {
          out.append(shardEmoji(shard));
          out.append(
              Text.literal(" (" + number + ")")
                  .setStyle(run.own())
                  .formatted(Formatting.DARK_GRAY));
        }
        last = m.end();
      }
      appendPiece(out, text.substring(last), run.own());
    }
    return out;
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
