package io.max.monumentum.feature;

import io.max.monumentum.config.HudPositions.Placement;
import io.max.monumentum.config.HudSection;
import io.max.monumentum.hud.HudBackground;
import io.max.monumentum.hud.HudTextBox;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;

/** A HUD element that is a single line of text. */
public abstract class OneLineHudFeature extends HudFeature {
  private final HudTextBox textBox = new HudTextBox(background());
  private @Nullable Text shown;

  protected OneLineHudFeature(
      String id, Supplier<? extends HudSection> section, Placement placement) {
    super(id, section, placement);
    onTick(this::update);
  }

  protected abstract @Nullable Text textToShow();

  protected HudBackground background() {
    return HudBackground.NONE;
  }

  private void update(ClientPlayerEntity player) {
    Text next = textToShow();
    if (!Objects.equals(next, shown)) {
      shown = next;
      textBox.setText(next == null ? Text.empty() : next);
    }
  }

  @Override
  protected final boolean hasSomethingToShow() {
    return shown != null;
  }

  @Override
  public final int width() {
    return textBox.width();
  }

  @Override
  public final int height() {
    return textBox.height();
  }

  @Override
  protected final void render(DrawContext context, int left, int top) {
    textBox.render(context, left, top);
  }
}
