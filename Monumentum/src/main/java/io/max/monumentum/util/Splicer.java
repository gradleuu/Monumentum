package io.max.monumentum.util;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.text.MutableText;
import net.minecraft.text.PlainTextContent;
import net.minecraft.text.Style;
import net.minecraft.text.Text;

public final class Splicer {
  public record Run(String text, Style own, Style effective) {}

  private Splicer() {}

  public static List<Run> runs(Text root) {
    List<Run> runs = new ArrayList<>();
    collectRuns(root, Style.EMPTY, runs);
    return runs;
  }

  private static void collectRuns(Text node, Style parent, List<Run> out) {
    Style effective = node.getStyle().withParent(parent);
    if (node.getContent() instanceof PlainTextContent.Literal literal
        && !literal.string().isEmpty()) {
      out.add(new Run(literal.string(), node.getStyle(), effective));
    }
    for (Text sibling : node.getSiblings()) {
      collectRuns(sibling, effective, out);
    }
  }

  public static MutableText cut(Text node, int start, int end) {
    MutableText result = Text.empty();
    int offset = 0;
    for (Run run : runs(node)) {
      String text = run.text();
      int before = Math.min(text.length(), Math.max(0, start - offset));
      if (before > 0) {
        appendPiece(result, text.substring(0, before), run.own());
      }
      int after = Math.max(0, end - offset);
      if (after < text.length()) {
        String remainder = text.substring(after);
        if (result.getString().isEmpty()) {
          remainder = remainder.stripLeading();
        }
        appendPiece(result, remainder, run.own());
      }
      offset += text.length();
    }
    return result;
  }

  public static Style styleAt(Text node, int index) {
    int offset = 0;
    for (Run run : runs(node)) {
      int length = run.text().length();
      if (index >= offset && index < offset + length) {
        return run.own();
      }
      offset += length;
    }
    return Style.EMPTY;
  }

  public static void appendPiece(MutableText out, String text, Style style) {
    if (!text.isEmpty()) {
      out.append(Text.literal(text).setStyle(style));
    }
  }
}
