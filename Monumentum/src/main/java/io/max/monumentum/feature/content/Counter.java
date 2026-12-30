package io.max.monumentum.feature.content;

import io.max.monumentum.util.Kaleidoscope;
import io.max.monumentum.util.font.Glyph;
import java.util.regex.Pattern;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;

interface Counter {
  void hear(String message, CounterValues values);

  Text line(CounterValues values);

  static MutableText label(String id) {
    return Text.translatable("monumentum.feature.content_tracker." + id);
  }

  static Text line(@Nullable Glyph icon, @Nullable Text label, String value, boolean done) {
    MutableText line = Text.empty();
    if (icon != null) {
      line.append(icon.get()).append(" ");
    }
    if (label != null) {
      line.append(label).append(": ");
    }
    Kaleidoscope valueColor = done ? Kaleidoscope.SOFT_GREEN : Kaleidoscope.WHITE;
    return line.append(Text.literal(value).withColor(valueColor.rgb()))
        .withColor(Kaleidoscope.WHITE.rgb());
  }

  static Pattern text(String text) {
    return Pattern.compile(Pattern.quote(text));
  }

  static Pattern regex(String regex) {
    return Pattern.compile(regex);
  }
}
