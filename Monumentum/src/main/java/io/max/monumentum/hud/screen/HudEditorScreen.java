package io.max.monumentum.hud.screen;

import io.max.monumentum.Monumentum;
import io.max.monumentum.feature.HudFeature;
import io.max.monumentum.hud.HudPosition;
import io.max.monumentum.hud.MonumentumHud;
import io.max.monumentum.util.Kaleidoscope;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * Moves HUD widgets around. The widgets themselves move while dragging, and the settings are
 * written once, when the screen goes away.
 */
public final class HudEditorScreen extends Screen {
  /**
   * Where a widget is on screen. While it shows something this is exactly its own area, otherwise
   * a placeholder that fits its name.
   */
  private record Box(boolean placeholder, int left, int top, int width, int height) {
    boolean contains(double x, double y) {
      return x >= left && x < left + width && y >= top && y < top + height;
    }
  }

  private final MonumentumHud hud;
  private final @Nullable Screen returnTo;

  // the last widget that was clicked: the one being dragged, and the one the arrow keys move
  private @Nullable HudFeature selected;
  private boolean dragging;
  private int grabX;
  private int grabY;
  private long droppedAt;
  private boolean moved;

  public HudEditorScreen(MonumentumHud hud, @Nullable Screen returnTo) {
    super(Text.literal("HUD Editor"));
    this.hud = hud;
    this.returnTo = returnTo;
  }

  @Override
  public void render(DrawContext context, int mouseX, int mouseY, float delta) {
    super.render(context, mouseX, mouseY, delta);
    HudFeature active = dragging ? selected : widgetAt(mouseX, mouseY);
    for (HudFeature widget : hud.elements()) {
      renderWidget(context, widget, widget == active, widget == selected);
    }
  }

  /** Dims the game and shows the hint. Both go away while dragging and fade back in after. */
  @Override
  public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
    float idle =
        dragging
            ? 0f
            : MathHelper.clamp((System.currentTimeMillis() - droppedAt - 600) / 400f, 0f, 1f);
    context.fill(0, 0, width, height, Kaleidoscope.BLACK.argb(MathHelper.lerp(idle, 0x10, 0x58)));
    if (idle < 0.05f) {
      return; // the font draws nearly transparent text as opaque
    }

    String hint = "Drag or arrow keys to move • Right-click to turn on/off • ESC to exit";
    int hintLeft = (width - textRenderer.getWidth(hint)) / 2;
    int hintRight = width - hintLeft;
    int hintTop = height - 60; // above the hotbar, as widgets mostly sit at the top
    context.drawText(
        textRenderer,
        hint,
        hintLeft,
        hintTop,
        Kaleidoscope.WHITE.argb(MathHelper.lerp(idle, 0, 0xDD)),
        true);
    int ruleColor = Kaleidoscope.MIST_GREY.argb(MathHelper.lerp(idle, 0, 0x55));
    if (hintLeft > 18) {
      context.fill(12, hintTop + 4, hintLeft - 6, hintTop + 5, ruleColor);
      context.fill(hintRight + 6, hintTop + 4, width - 12, hintTop + 5, ruleColor);
    }
  }

  private void renderWidget(
      DrawContext context, HudFeature widget, boolean active, boolean isSelected) {
    Box box = boxOf(widget);
    boolean on = widget.isTurnedOn();
    Kaleidoscope accentColor =
        !on
            ? Kaleidoscope.SALMON
            : active || isSelected ? Kaleidoscope.SKY_BLUE : Kaleidoscope.BLUE_GREY;
    int accent = accentColor.argb();
    // a real widget is visible through its box, so that one is only tinted
    int fill;
    if (!on) {
      fill = Kaleidoscope.SCARLET.argb(0x40);
    } else if (!box.placeholder()) {
      fill = Kaleidoscope.SKY_BLUE.argb(0x18);
    } else {
      fill = (active ? Kaleidoscope.STEEL_BLUE : Kaleidoscope.NAVY_BLUE).argb(0x88);
    }
    context.fill(
        box.left(), box.top(), box.left() + box.width(), box.top() + box.height(), fill);
    context.drawBorder(box.left(), box.top(), box.width(), box.height(), accent);

    String caption = widget.editorLabel();
    if (box.placeholder()) {
      context.drawText(textRenderer, caption, box.left() + 6, box.top() + 4, accent, true);
      caption = "";
    }
    if (active && on) {
      caption = (caption + "  " + box.left() + ", " + box.top()).strip();
    }
    int captionLeft =
        Math.max(0, Math.min(box.left(), width - textRenderer.getWidth(caption)));
    int below = box.top() + box.height() + 2;
    boolean fitsBelow = below + textRenderer.fontHeight <= height;
    int captionTop = fitsBelow ? below : box.top() - textRenderer.fontHeight - 1;
    context.drawText(textRenderer, caption, captionLeft, captionTop, accent, true);
  }

  @Override
  public boolean mouseClicked(double mouseX, double mouseY, int button) {
    HudFeature widget = widgetAt(mouseX, mouseY);
    if (widget == null || dragging) {
      return super.mouseClicked(mouseX, mouseY, button);
    }
    if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
      widget.setTurnedOn(!widget.isTurnedOn());
      return true;
    }
    if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT && widget.isTurnedOn()) {
      Box box = boxOf(widget);
      selected = widget;
      dragging = true;
      grabX = (int) mouseX - box.left();
      grabY = (int) mouseY - box.top();
      return true;
    }
    return super.mouseClicked(mouseX, mouseY, button);
  }

  @Override
  public boolean mouseDragged(
      double mouseX, double mouseY, int button, double deltaX, double deltaY) {
    if (!dragging || button != GLFW.GLFW_MOUSE_BUTTON_LEFT) {
      return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }
    moveSelected((int) mouseX - grabX, (int) mouseY - grabY);
    return true;
  }

  @Override
  public boolean mouseReleased(double mouseX, double mouseY, int button) {
    if (!dragging || button != GLFW.GLFW_MOUSE_BUTTON_LEFT) {
      return super.mouseReleased(mouseX, mouseY, button);
    }
    dragging = false;
    droppedAt = System.currentTimeMillis();
    return true;
  }

  /** Arrow keys move the selected widget by 1 pixel, or by 10 with shift. */
  @Override
  public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
    int step = hasShiftDown() ? 10 : 1;
    int dx = keyCode == GLFW.GLFW_KEY_LEFT ? -step : keyCode == GLFW.GLFW_KEY_RIGHT ? step : 0;
    int dy = keyCode == GLFW.GLFW_KEY_UP ? -step : keyCode == GLFW.GLFW_KEY_DOWN ? step : 0;
    if (dx == 0 && dy == 0 || dragging || selected == null || !selected.isTurnedOn()) {
      return super.keyPressed(keyCode, scanCode, modifiers);
    }
    Box box = boxOf(selected);
    moveSelected(box.left() + dx, box.top() + dy);
    return true;
  }

  private void moveSelected(int left, int top) {
    Box box = boxOf(selected);
    selected.setPosition(
        HudPosition.fromCorner(
            Math.max(0, Math.min(left, width - box.width())),
            Math.max(0, Math.min(top, height - box.height())),
            box.width(),
            box.height(),
            width,
            height));
    moved = true;
  }

  private Box boxOf(HudFeature widget) {
    boolean placeholder = !widget.isVisibleNow() || widget.width() <= 0;
    int boxWidth =
        placeholder ? textRenderer.getWidth(widget.editorLabel()) + 12 : widget.width();
    int boxHeight = placeholder ? textRenderer.fontHeight + 7 : widget.height();
    HudPosition position = widget.position();
    return new Box(
        placeholder,
        position.leftEdge(width, boxWidth),
        position.topEdge(height, boxHeight),
        boxWidth,
        boxHeight);
  }

  /** The topmost widget under the mouse. One that is turned off never covers one that is on. */
  private @Nullable HudFeature widgetAt(double mouseX, double mouseY) {
    HudFeature found = null;
    for (HudFeature widget : hud.elements()) {
      if (boxOf(widget).contains(mouseX, mouseY)
          && (found == null || widget.isTurnedOn() || !found.isTurnedOn())) {
        found = widget;
      }
    }
    return found;
  }

  @Override
  public void close() {
    client.setScreen(returnTo);
  }

  /** Called however the screen goes away, also when something else replaces it. */
  @Override
  public void removed() {
    if (moved) {
      moved = false;
      Monumentum.HUD_POSITIONS.save();
    }
  }

  @Override
  public boolean shouldPause() {
    return false;
  }
}
