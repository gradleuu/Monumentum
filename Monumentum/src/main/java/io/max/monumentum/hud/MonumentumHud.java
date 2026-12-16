package io.max.monumentum.hud;

import static io.max.monumentum.Monumentum.LOGGER;

import io.max.monumentum.hud.screen.HudEditorScreen;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class MonumentumHud {
  private static final float Z_OFFSET = 100f;

  private final List<Entry> entries = new ArrayList<>();

  public void start() {
    ClientTickEvents.END_CLIENT_TICK.register(client -> {
      for (Entry entry : entries) {
        entry.update();
      }
    });
    HudRenderCallback.EVENT.register((context, tickDelta) -> render(context));
  }

  public void addWidget(HudWidget widget) {
    Entry entry = new Entry(widget);
    entries.add(entry);
    widget.setRedrawRequest(() -> entry.dirty = true);
  }

  public List<HudWidget> movableWidgets() {
    return entries.stream().map(entry -> entry.widget).toList();
  }

  public void openEditor() {
    MinecraftClient client = MinecraftClient.getInstance();
    client.setScreen(new HudEditorScreen(this, client.currentScreen));
  }

  private void render(DrawContext context) {
    int screenWidth = context.getScaledWindowWidth();
    int screenHeight = context.getScaledWindowHeight();
    context.getMatrices().push();
    context.getMatrices().translate(0f, 0f, Z_OFFSET);
    try {
      for (Entry entry : entries) {
        entry.render(context, screenWidth, screenHeight);
      }
    } finally {
      context.getMatrices().pop();
    }
  }

  private static final class Entry {
    private final HudWidget widget;
    private volatile boolean dirty = true;
    private boolean broken;
    private boolean shown;
    private boolean lastTurnedOn;

    private Entry(HudWidget widget) {
      this.widget = widget;
    }

    private void update() {
      if (broken) {
        return;
      }
      try {
        boolean turnedOn = widget.isTurnedOn();
        if (dirty || turnedOn != lastTurnedOn) {
          dirty = false;
          lastTurnedOn = turnedOn;
          shown = turnedOn && widget.isVisibleNow();
          if (shown) {
            widget.refresh();
          }
        }
      } catch (RuntimeException e) {
        hideBecauseOf(e);
      }
    }

    private void render(DrawContext context, int screenWidth, int screenHeight) {
      if (broken || !shown) {
        return;
      }
      try {
        HudPosition position = widget.position();
        int left = position.leftEdge(screenWidth, widget.width());
        int top = position.topEdge(screenHeight, widget.height());
        widget.render(context, left, top);
      } catch (RuntimeException e) {
        hideBecauseOf(e);
      }
    }

    private void hideBecauseOf(RuntimeException e) {
      broken = true;
      shown = false;
      LOGGER.error("HUD widget {} broke and is hidden", widget.id(), e);
    }
  }
}
