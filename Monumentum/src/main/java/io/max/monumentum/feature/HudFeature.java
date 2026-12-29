package io.max.monumentum.feature;

import io.max.monumentum.Monumentum;
import io.max.monumentum.config.HudPositions.Placement;
import io.max.monumentum.config.HudSection;
import io.max.monumentum.hud.HudPosition;
import java.util.function.Supplier;
import net.minecraft.client.gui.DrawContext;

/** An element on the HUD that can be moved around in the HUD editor. */
public abstract class HudFeature extends Feature {
  private final Supplier<? extends HudSection> section;
  private final Placement placement;

  /** The section holds the element's toggle, the placement where it is on screen. */
  protected HudFeature(
      String id, Supplier<? extends HudSection> section, Placement placement) {
    super(id, () -> section.get().enabled.get());
    this.section = section;
    this.placement = placement;
  }

  protected abstract boolean hasSomethingToShow();

  public abstract int width();

  public abstract int height();

  protected abstract void render(DrawContext context, int left, int top);

  public final void draw(DrawContext context, int screenWidth, int screenHeight) {
    if (!isVisibleNow()) {
      return;
    }
    try {
      HudPosition position = position();
      int left = position.leftEdge(screenWidth, width());
      int top = position.topEdge(screenHeight, height());
      render(context, left, top);
    } catch (RuntimeException e) {
      disable("render", e);
    }
  }

  public final boolean isVisibleNow() {
    return isTurnedOnAndNotBroken() && hasSomethingToShow();
  }

  public final String editorLabel() {
    return id().getPath().replace('_', ' ');
  }

  public final void setTurnedOn(boolean turnedOn) {
    section.get().enabled.validateAndSet(turnedOn);
    Monumentum.CONFIG.save();
  }

  public final HudPosition position() {
    return placement.get();
  }

  /** Takes effect at once, but is only written to disk by {@code HUD_POSITIONS.save()}. */
  public final void setPosition(HudPosition position) {
    placement.set(position);
  }
}
