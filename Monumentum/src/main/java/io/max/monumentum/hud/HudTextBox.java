package io.max.monumentum.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

public final class HudTextBox {
  private static final int PADDING = 3;
  private static final int TEXT_COLOR = 0xFF_FF_FF_FF;

  private final HudBackground background;
  private Text text = Text.empty();
  private int textWidth;

  public HudTextBox(HudBackground background) {
    this.background = background;
  }

  public void setText(Text text) {
    this.text = text;
    this.textWidth = textRenderer().getWidth(text);
  }

  public int width() {
    return textWidth + PADDING * 2;
  }

  public int height() {
    return textRenderer().fontHeight + PADDING * 2;
  }

  public void render(DrawContext context, int left, int top) {
    background.draw(context, left, top, width(), height());
    context.drawText(textRenderer(), text, left + PADDING, top + PADDING, TEXT_COLOR, false);
  }

  private static TextRenderer textRenderer() {
    return MinecraftClient.getInstance().textRenderer;
  }
}
