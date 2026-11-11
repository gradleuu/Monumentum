package io.max.monumentum.feature;

import io.max.monumentum.config.HudFeatureOptions;
import io.max.monumentum.hud.HudTextBox;
import io.wispforest.owo.ui.core.Component;
import io.wispforest.owo.ui.core.Surface;
import net.minecraft.text.Text;

import java.util.function.Supplier;

public abstract class OneLineTextHudFeature extends HudFeature {
  private HudTextBox textBox;

  protected OneLineTextHudFeature(String name, Supplier<? extends HudFeatureOptions> options) {
    super(name, options);
  }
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
