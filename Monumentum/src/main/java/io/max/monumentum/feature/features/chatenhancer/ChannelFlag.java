package io.max.monumentum.feature.features.chatenhancer;

import io.max.monumentum.util.font.Glyph;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;

@SuppressWarnings("NonAsciiCharacters")
enum ChannelFlag {
  GUILD(Glyph.FLAG_GUILD),
  CHAT(Glyph.FLAG_CHAT, "g", "np", "wc", "l"),
  ZH(Glyph.FLAG_ZH, "zh"),
  ES(Glyph.FLAG_ES, "es"),
  EYE(Glyph.FLAG_HAMMER, "mh"),
  PARTY(Glyph.FLAG_PARTY, "lfg"),
  WRENCH(Glyph.FLAG_WRENCH, "tmc"),
  EXCHANGE(Glyph.FLAG_EXCHANGE, "tr");

  private static final Map<String, ChannelFlag> BY_CHANNEL = new HashMap<>();

  static {
    for (ChannelFlag flag : values()) {
      flag.channels.forEach(channel -> BY_CHANNEL.put(channel, flag));
    }
  }

  private final Glyph symbol;
  private final List<String> channels;

  ChannelFlag(Glyph symbol, String... channels) {
    this.symbol = symbol;
    this.channels = List.of(channels);
  }

  static ChannelFlag of(String channel) {
    return BY_CHANNEL.getOrDefault(channel.toLowerCase(Locale.ROOT), GUILD);
  }

  MutableText text(Style name) {
    String flag =
        "\u200E" + symbol.getCharacter() + "\u200D" + Glyph.FLAG_TAIL.getCharacter() + " ";
    return styled(flag, name);
  }

  static MutableText stripe(Style name) {
    return styled("\u200E" + Glyph.FLAG_CONTINUATION.getCharacter() + "   ", name);
  }

  private static MutableText styled(String flag, Style name) {
    return Text.literal(flag)
        .setStyle(
            Style.EMPTY
                .withFont(Glyph.customFont())
                .withColor(name.getColor())
                .withClickEvent(name.getClickEvent())
                .withHoverEvent(name.getHoverEvent()));
  }
}
