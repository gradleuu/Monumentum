package io.max.monumentum.feature.type;

import io.max.monumentum.hud.HudTextBox;
import io.wispforest.owo.ui.core.Component;
import io.wispforest.owo.ui.core.Surface;
import net.minecraft.text.Text;

public abstract class OneLineTextGuiFeature extends GeneralGuiFeature {
  private HudTextBox textBox;

  protected abstract Text textToShow();

  protected Surface surface() {
    return Surface.BLANK;
  }

  @Override
  public final Component buildComponent() {
    textBox = new HudTextBox(textToShow(), surface());
    return textBox.root();
  }

  @Override
  public final void updateComponent(Component component) {
    textBox.setText(textToShow());
  }
}