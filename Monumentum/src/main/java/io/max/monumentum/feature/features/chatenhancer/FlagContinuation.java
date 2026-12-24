package io.max.monumentum.feature.features.chatenhancer;

import io.max.monumentum.util.font.Glyph;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.IntFunction;
import net.minecraft.text.OrderedText;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.Style;
import net.minecraft.text.Text;

public final class FlagContinuation {
  private static final String STRIPE = "\u200E" + Glyph.FLAG_CONTINUATION.getCharacter() + "  ";
  private static final int STRIPE_WIDTH = 9;

  private FlagContinuation() {}

  public static List<OrderedText> wrap(
      StringVisitable message, int width, IntFunction<List<OrderedText>> wrap) {
    Optional<Style> flag =
        message.visit(
            (style, string) ->
                Glyph.customFont().equals(style.getFont()) && isFlag(string)
                    ? Optional.of(style)
                    : Optional.empty(),
            Style.EMPTY);
    if (flag.isEmpty()) {
      return wrap.apply(width);
    }
    OrderedText stripe =
        Text.literal(STRIPE)
            .setStyle(
                Style.EMPTY.withFont(Glyph.customFont()).withColor(flag.get().getColor()))
            .asOrderedText();
    List<OrderedText> lines = new ArrayList<>(wrap.apply(width - STRIPE_WIDTH));
    for (int i = 1; i < lines.size(); i++) {
      lines.set(i, OrderedText.concat(stripe, lines.get(i)));
    }
    return lines;
  }

  private static boolean isFlag(String string) {
    return string.indexOf(Glyph.FLAG_TAIL.getCharacter()) >= 0
        || string.indexOf(Glyph.FLAG_CONTINUATION.getCharacter()) >= 0;
  }
}
