package io.max.monumentum.feature;

import io.max.monumentum.Monumentum;
import io.max.monumentum.config.HudPositions.Placement;
import io.max.monumentum.config.HudSection;
import io.max.monumentum.hud.HudBackground;
import io.max.monumentum.hud.HudPosition;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.text.Text;

public abstract class HudFeature extends Feature {
  private static final int PADDING = 3;
  private static final int LINE_GAP = 1;
  private static final int TEXT_COLOR = 0xFF_FF_FF_FF;

  private final Supplier<? extends HudSection> section;
  private final Placement placement;

  private List<Text> lines = List.of();
  private int textWidth;

  protected HudFeature(String id, Supplier<? extends HudSection> section, Placement placement) {
    this(id, section, placement, 1);
  }

  /**
   * @param section holds the element's toggle
   * @param placement where the element is on screen
   * @param everyTicks how often the lines are updated
   */
  protected HudFeature(
      String id, Supplier<? extends HudSection> section, Placement placement, int everyTicks) {
    super(id, () -> section.get().enabled.get());
    this.section = section;
    this.placement = placement;
    onTick(everyTicks, this::update);
  }

  protected abstract List<Text> linesToShow(ClientPlayerEntity player);

  protected HudBackground background() {
    return HudBackground.NONE;
  }

  protected boolean alignRight() {
    return false;
  }

  protected boolean textShadow() {
    return false;
  }

  private void update(ClientPlayerEntity player) {
    List<Text> next = linesToShow(player);
    if (!next.equals(lines)) {
      lines = next;
      textWidth = next.stream().mapToInt(font()::getWidth).max().orElse(0);
    }
  }

  public final int width() {
    return textWidth + PADDING * 2;
  }

  public final int height() {
    return lines.size() * (font().fontHeight + LINE_GAP) - LINE_GAP + PADDING * 2;
  }

  private void render(DrawContext context, int left, int top) {
    background().draw(context, left, top, width(), height());
    int y = top + PADDING;
    for (Text line : lines) {
      int indent = alignRight() ? textWidth - font().getWidth(line) : 0;
      context.drawText(font(), line, left + PADDING + indent, y, TEXT_COLOR, textShadow());
      y += font().fontHeight + LINE_GAP;
    }
  }

  protected static TextRenderer font() {
    return MinecraftClient.getInstance().textRenderer;
  }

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
    return isTurnedOnAndNotBroken() && !lines.isEmpty();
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
