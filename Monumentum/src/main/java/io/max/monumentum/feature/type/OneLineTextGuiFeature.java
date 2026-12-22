package io.max.monumentum.feature.type;

import static io.max.monumentum.feature.Trigger.TICK;

import io.max.monumentum.feature.On;
import io.max.monumentum.hud.HudBackground;
import io.max.monumentum.hud.HudTextBox;
import java.util.Objects;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;

public abstract class OneLineTextGuiFeature extends GeneralGuiFeature {
  private HudTextBox textBox;
  private @Nullable Text shown;

  protected abstract @Nullable Text textToShow();

  protected HudBackground background() {
    return HudBackground.NONE;
  }

  @On(TICK)
  private void poll(ClientPlayerEntity player) {
    Text next = textToShow();
    if (!Objects.equals(next, shown)) {
      shown = next;
      requestRedraw();
    }
  }

  @Override
  protected final boolean hasSomethingToShow() {
    return shown != null;
  }

  @Override
  public final void refresh() {
    textBox().setText(shown == null ? Text.empty() : shown);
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
