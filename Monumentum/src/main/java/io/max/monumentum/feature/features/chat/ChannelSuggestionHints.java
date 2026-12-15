package io.max.monumentum.feature.features.chat;

import com.mojang.brigadier.suggestion.Suggestion;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.util.math.Rect2i;
import org.jetbrains.annotations.Nullable;

public final class ChannelSuggestionHints {
  private static final Pattern SHORTCUT = Pattern.compile("c([0-9])");
  private static final int ROW_HEIGHT = 12;
  private static final int COLOR = 0x777777;
  private static final int COLOR_SELECTED = 0xAAAA44;

  private ChannelSuggestionHints() {}

  public static int widen(int width, List<Suggestion> suggestions) {
    if (!inChat()) {
      return width;
    }
    TextRenderer font = MinecraftClient.getInstance().textRenderer;
    for (Suggestion s : suggestions) {
      String hint = hintFor(s);
      if (hint != null) {
        width = Math.max(width, font.getWidth(s.getText() + hint));
      }
    }
    return width;
  }

  public static int extraWidth(List<Suggestion> suggestions) {
    TextRenderer font = MinecraftClient.getInstance().textRenderer;
    int base = 0;
    for (Suggestion s : suggestions) {
      base = Math.max(base, font.getWidth(s.getText()));
    }
    return widen(base, suggestions) - base;
  }

  public static void render(
      DrawContext context, Rect2i area, List<Suggestion> suggestions, int offset, int selected) {
    if (!inChat()) {
      return;
    }
    TextRenderer font = MinecraftClient.getInstance().textRenderer;
    int rows = area.getHeight() / ROW_HEIGHT;
    for (int row = 0; row < rows && offset + row < suggestions.size(); row++) {
      Suggestion s = suggestions.get(offset + row);
      String hint = hintFor(s);
      if (hint == null) {
        continue;
      }
      int x = area.getX() + 1 + font.getWidth(s.getText());
      int y = area.getY() + 2 + ROW_HEIGHT * row;
      context.drawTextWithShadow(
          font, hint, x, y, offset + row == selected ? COLOR_SELECTED : COLOR);
    }
  }

  private static @Nullable String hintFor(Suggestion s) {
    if (s.getRange().getStart() != 1) {
      return null;
    }
    Matcher m = SHORTCUT.matcher(s.getText());
    if (!m.matches()) {
      return null;
    }
    String name = ChannelShortcutsFeature.nameFor(m.group(1));
    return name == null ? null : " → " + name;
  }

  private static boolean inChat() {
    return MinecraftClient.getInstance().currentScreen instanceof ChatScreen;
  }
}
