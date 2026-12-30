package io.max.monumentum.feature.content;

import io.max.monumentum.util.font.Glyph;
import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntBiFunction;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;

final class MessageCounter implements Counter {
  private static final int NO_MAX = 0;

  private record Rule(Pattern message, ToIntBiFunction<Integer, Matcher> change) {}

  private final String id;
  private final int max;
  private final boolean yesOrNo;
  private final List<Rule> rules = new ArrayList<>();
  private @Nullable Glyph icon;

  private MessageCounter(String id, int max, boolean yesOrNo) {
    this.id = id;
    this.max = max;
    this.yesOrNo = yesOrNo;
  }

  static MessageCounter number(String id) {
    return new MessageCounter(id, NO_MAX, false);
  }

  static MessageCounter upTo(int max, String id) {
    return new MessageCounter(id, max, false);
  }

  static MessageCounter yesOrNo(String id) {
    return new MessageCounter(id, 1, true);
  }

  MessageCounter icon(Glyph icon) {
    this.icon = icon;
    return this;
  }

  MessageCounter addOn(Pattern... messages) {
    return on((value, message) -> value + 1, messages);
  }

  MessageCounter yesOn(Pattern... messages) {
    return on((value, message) -> 1, messages);
  }

  MessageCounter clearOn(Pattern... messages) {
    return on((value, message) -> 0, messages);
  }

  MessageCounter readFrom(Pattern... messages) {
    return on((value, message) -> Integer.parseInt(message.group(1)), messages);
  }

  private MessageCounter on(ToIntBiFunction<Integer, Matcher> change, Pattern... messages) {
    for (Pattern message : messages) {
      rules.add(new Rule(message, change));
    }
    return this;
  }

  @Override
  public void hear(String message, CounterValues values) {
    for (Rule rule : rules) {
      Matcher matcher = rule.message().matcher(message);
      if (matcher.find()) {
        int value = rule.change().applyAsInt(values.get(id), matcher);
        values.set(id, max == NO_MAX ? value : Math.min(value, max));
      }
    }
  }

  @Override
  public Text line(CounterValues values) {
    int value = values.get(id);
    boolean done = max != NO_MAX && value >= max;
    String shown;
    if (yesOrNo) {
      shown = done ? "✔" : "✘";
    } else {
      shown = max == NO_MAX ? String.valueOf(value) : value + "/" + max;
    }
    return Counter.line(icon, icon == null ? Counter.label(id) : null, shown, done);
  }
}
