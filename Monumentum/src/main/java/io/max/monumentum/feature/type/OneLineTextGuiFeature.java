package io.max.monumentum.feature.type;

import io.max.monumentum.hud.HudBackground;
import io.max.monumentum.hud.HudTextBox;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

public abstract class OneLineTextGuiFeature extends GeneralGuiFeature {
  private HudTextBox textBox;

  protected abstract Text textToShow();

  protected HudBackground background() {
    return HudBackground.NONE;
  }

  @Override
  public final void refresh() {
    textBox().setText(textToShow());
  }

  @Override
  public final int width() {
    return textBox().width();
  }

  @Override
  public final int height() {
    return textBox().height();
  }

  @Override
  public final void render(DrawContext context, int left, int top) {
    textBox().render(context, left, top);
  }

  private HudTextBox textBox() {
    if (textBox == null) {
      textBox = new HudTextBox(background());
    }
    return textBox;
  }
}
