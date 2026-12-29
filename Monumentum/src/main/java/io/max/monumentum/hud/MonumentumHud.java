package io.max.monumentum.hud;

import io.max.monumentum.feature.HudFeature;
import io.max.monumentum.hud.screen.HudEditorScreen;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class MonumentumHud {
  private static final float Z_OFFSET = 100f;

  private final List<HudFeature> elements = new ArrayList<>();

  public void start() {
    HudRenderCallback.EVENT.register((context, tickDelta) -> render(context));
  }

  public void add(HudFeature element) {
    elements.add(element);
  }

  public List<HudFeature> elements() {
    return List.copyOf(elements);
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
      for (HudFeature element : elements) {
        element.draw(context, screenWidth, screenHeight);
      }
    } finally {
      context.getMatrices().pop();
    }
  }
}
