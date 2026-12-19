package io.max.monumentum.feature.features.chatenhancer;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import net.minecraft.text.MutableText;
import net.minecraft.text.PlainTextContent;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;

final class ChatTransformer {
  private static final Pattern CHANNEL_TAG = Pattern.compile("^\\s*<[^>]+>\\s*$");
  private static final String WHISPER_MARKER = "whispers to";
  private static final String ARROW = "»";
  private static final String SEPARATOR = ":";

  private ChatTransformer() {}

  static Text transform(Text root) {
    String flat = root.getString();
    boolean channel =
        flat.length() >= 2 && flat.charAt(0) == '<' && Character.isLetter(flat.charAt(1));
    if (!channel && !(flat.contains(WHISPER_MARKER) && flat.contains(ARROW))) {
      return root;
    }
    Text rebuilt = rebuild(root, channel);
    return rebuilt == null ? root : rebuilt;
  }

  private static @Nullable Text rebuild(Text text, boolean channel) {
    List<Text> siblings = text.getSiblings();
    if (siblings.isEmpty()) {
      return null;
    }
    boolean changed = false;
    List<Text> out = new ArrayList<>(siblings.size());
    for (Text sibling : siblings) {
      if (channel && CHANNEL_TAG.matcher(sibling.getString()).matches()) {
        out.add(replaceChannel(sibling));
        changed = true;
        continue;
      }
      Text working = replaceArrow(sibling, out);
      changed |= working != sibling;
      Text child = rebuild(working, channel);
      out.add(child == null ? working : child);
      changed |= child != null;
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
        Text.literal(literal.string().replace(ARROW, SEPARATOR)).setStyle(sibling.getStyle());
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

  private static Text replaceChannel(Text text) {
    MutableText result;
    if (text.getContent() instanceof PlainTextContent.Literal literal) {
      boolean opening = literal.string().contains("<");
      String raw = literal.string().replace("<", "").replace(">", "").strip();
      if (opening) {
        Style style =
            nameStyle(text)
                .withClickEvent(text.getStyle().getClickEvent())
                .withHoverEvent(text.getStyle().getHoverEvent());
        result = Text.literal("#" + raw).setStyle(style);
      } else {
        result = Text.literal(raw).setStyle(text.getStyle());
      }
    } else {
      result = MutableText.of(text.getContent()).setStyle(text.getStyle());
    }
    text.getSiblings().stream().map(ChatTransformer::replaceChannel).forEach(result::append);
    return result;
  }

  private static Style nameStyle(Text text) {
    for (Text sibling : text.getSiblings()) {
      if (sibling.getContent() instanceof PlainTextContent.Literal literal
          && !literal.string().contains("<")
          && !literal.string().contains(">")
          && !literal.string().isBlank()) {
        return sibling.getStyle();
      }
    }
    return text.getStyle();
  }
}
