package io.max.monumentum.feature.tablist;

import io.max.monumentum.util.Kaleidoscope;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

final class TimerRow {
  private static final int NAME_COLOR = Kaleidoscope.GREY.rgb();
  private static final int TIME_COLOR = Kaleidoscope.LIGHT_GREY.rgb();

  private TimerRow() {}

  static Text of(Text icon, String name, String time) {
    return of(icon, name, NAME_COLOR, time);
  }

  static Text of(Text icon, String name, int nameColor, String time) {
    MutableText row =
        Text.empty().append(icon).append(" ").append(Text.literal(name).withColor(nameColor));
    return time.isEmpty() ? row : row.append(time(time));
  }

  static Text time(String time) {
    return Text.empty()
        .append(Text.literal(": ").withColor(NAME_COLOR))
        .append(Text.literal(time).withColor(TIME_COLOR));
  }
}
