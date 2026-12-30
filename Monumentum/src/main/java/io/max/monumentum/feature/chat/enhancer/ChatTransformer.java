package io.max.monumentum.feature.chat.enhancer;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.text.MutableText;
import net.minecraft.text.PlainTextContent;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;

final class ChatTransformer {
  private static final Pattern CHANNEL_TAG = Pattern.compile("^<([^<>]+)>\\s*(»\\s*)?");

  private static final String WHISPER_MARKER = "whispers to";
  private static final String ARROW = "»";
  private static final String SEPARATOR = ":";

  private ChatTransformer() {}

  static Text transform(Text root) {
    String flat = root.getString();
    if (!flat.contains(ARROW)) {
      return root;
    }
    Matcher tag = CHANNEL_TAG.matcher(flat);
    if (tag.find()) {
      Text channel = Text.literal("#" + tag.group(1)).setStyle(styleAt(root, tag.start(1)));
      Text rest = skip(root, tag.end());
      if (tag.group(2) == null) {
        return Text.empty().append(channel).append(" ").append(replaceFirstArrow(rest));
      }
      // no sender, so the arrow comes right after the channel
      Text separator = Text.literal(SEPARATOR + " ").setStyle(styleAt(root, tag.start(2)));
      return Text.empty().append(channel).append(separator).append(rest);
    }
    return flat.contains(WHISPER_MARKER) ? replaceFirstArrow(root) : root;
  }

  private static Text replaceFirstArrow(Text text) {
    Text rebuilt = rebuild(text);
    return rebuilt == null ? text : rebuilt;
  }

  private static @Nullable Text rebuild(Text text) {
    List<Text> siblings = text.getSiblings();
    if (siblings.isEmpty()) {
      return null;
    }
    boolean changed = false;
    List<Text> out = new ArrayList<>(siblings.size());
    for (Text sibling : siblings) {
      if (changed) {
        out.add(sibling);
        continue;
      }
      Text replaced = replaceArrow(sibling, out);
      if (replaced == sibling) {
        Text child = rebuild(sibling);
        replaced = child == null ? sibling : child;
      }
      out.add(replaced);
      changed = replaced != sibling;
    }
    if (!changed) {
      return null;
    }
    MutableText copy = MutableText.of(text.getContent()).setStyle(text.getStyle());
    out.forEach(copy::append);
    return copy;
  }

  private static Text replaceArrow(Text sibling, List<Text> out) {
    if (!(sibling.getContent() instanceof PlainTextContent.Literal literal)
        || !literal.string().contains(ARROW)) {
      return sibling;
    }
    MutableText copy =
        Text.literal(literal.string().replaceFirst(ARROW, SEPARATOR)).setStyle(sibling.getStyle());
    sibling.getSiblings().forEach(copy::append);
    if (!out.isEmpty()) {
      int last = out.size() - 1;
      Text previous = out.get(last);
      if (previous.getContent() instanceof PlainTextContent.Literal prev
          && prev.string().endsWith(" ")) {
        MutableText trimmed =
            Text.literal(prev.string().stripTrailing()).setStyle(previous.getStyle());
        previous.getSiblings().forEach(trimmed::append);
        out.set(last, trimmed);
      }
    }
    return copy;
  }

  private static Style styleAt(Text text, int index) {
    int[] left = {index};
    return text.visit(
            (style, string) -> {
              if (left[0] < string.length()) {
                return Optional.of(style);
              }
              left[0] -= string.length();
              return Optional.empty();
            },
            Style.EMPTY)
        .orElse(Style.EMPTY);
  }

  private static Text skip(Text text, int count) {
    MutableText rest = Text.empty();
    int[] left = {count};
    text.visit(
        (style, string) -> {
          int cut = Math.min(left[0], string.length());
          left[0] -= cut;
          if (cut < string.length()) {
            rest.append(Text.literal(string.substring(cut)).setStyle(style));
          }
          return Optional.empty();
        },
        Style.EMPTY);
    return rest;
  }
}
