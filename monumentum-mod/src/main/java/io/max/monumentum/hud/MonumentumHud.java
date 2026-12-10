package io.max.monumentum.hud;

import static io.max.monumentum.Monumentum.LOGGER;

import io.max.monumentum.hud.screen.HudEditorScreen;
import io.wispforest.owo.ui.core.Component;
import io.wispforest.owo.ui.core.Positioning;
import io.wispforest.owo.ui.hud.Hud;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;

public final class MonumentumHud {
  private final List<Entry> entries = new ArrayList<>();

  public void startTicking() {
    ClientTickEvents.END_CLIENT_TICK.register(client -> {
      int screenWidth = client.getWindow().getScaledWidth();
      int screenHeight = client.getWindow().getScaledHeight();
      for (Entry entry : entries) {
        entry.update(screenWidth, screenHeight);
      }
    });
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

  private static final class Entry {
    private final HudWidget widget;
    private volatile boolean dirty = true;
    private boolean broken;
    private boolean shown;
    private boolean lastTurnedOn;
    private Component component;
    private int appliedLeft = Integer.MIN_VALUE;
    private int appliedTop = Integer.MIN_VALUE;

    private Entry(HudWidget widget) {
      this.widget = widget;
    }

    private void update(int screenWidth, int screenHeight) {
      if (broken) {
        return;
      }
      try {
        boolean turnedOn = widget.isTurnedOn();
        if (dirty || turnedOn != lastTurnedOn) {
          dirty = false;
          lastTurnedOn = turnedOn;
          showHideAndRefresh(turnedOn);
        }
        if (shown) {
          placeOnScreen(screenWidth, screenHeight);
        }
      } catch (RuntimeException e) {
        hideBecauseOf(e);
      }
    }

    private void showHideAndRefresh(boolean turnedOn) {
      if (!turnedOn || !widget.isVisibleNow()) {
        hide();
        return;
      }
      if (component == null) {
        component = widget.buildComponent();
      }
      widget.updateComponent(component);
      if (!shown) {
        Hud.add(widget.id(), () -> component);
        shown = true;
        appliedLeft = Integer.MIN_VALUE;
      }
    }

    private void placeOnScreen(int screenWidth, int screenHeight) {
      HudPosition position = widget.position();
      int left = position.leftEdge(screenWidth, component.width());
      int top = position.topEdge(screenHeight, component.height());
      if (left != appliedLeft || top != appliedTop) {
        component.positioning(Positioning.absolute(left, top));
        appliedLeft = left;
        appliedTop = top;
      }
    }

    private void hide() {
      if (shown) {
        Hud.remove(widget.id());
        shown = false;
      }
    }

    private void hideBecauseOf(RuntimeException e) {
      broken = true;
      LOGGER.error("HUD widget {} broke and is hidden", widget.id(), e);
      try {
        hide();
      } catch (RuntimeException ignored) {
      }
    }
  }
}
