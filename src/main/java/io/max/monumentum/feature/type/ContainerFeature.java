package io.max.monumentum.feature.type;

import io.max.monumentum.Monumentum;
import io.max.monumentum.feature.Feature;
import java.util.Objects;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.registry.Registries;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public abstract class ContainerFeature extends Feature {
  private static ContainerFeature replacer;

  private final ContainerTarget target =
      Objects.requireNonNull(
          getClass().getAnnotation(ContainerTarget.class),
          () -> getClass().getName() + " needs @ContainerTarget");
  private HandledScreen<?> screen;

  protected abstract void render(DrawContext context, int mouseX, int mouseY);

  protected boolean replacesVanilla() {
    return false;
  }

  protected boolean mouseClicked(double mouseX, double mouseY, int button) {
    return false;
  }

  protected final int x() {
    return screen.x;
  }

  protected final int y() {
    return screen.y;
  }

  protected final int width() {
    return screen.backgroundWidth;
  }

  protected final int height() {
    return screen.backgroundHeight;
  }

  protected final Text title() {
    return screen.getTitle();
  }

  @SuppressWarnings("unchecked")
  protected final <H extends ScreenHandler> H handler() {
    return (H) screen.getScreenHandler();
  }

  public static boolean replaces(Screen screen) {
    return replacer != null && replacer.screen == screen && replacer.isTurnedOnAndNotBroken();
  }

  @Override
  protected final void hook() {
    ScreenEvents.AFTER_INIT.register((client, opened, scaledWidth, scaledHeight) -> {
      if (!(opened instanceof HandledScreen<?> container) || !matches(container)) {
        return;
      }
      screen = container;
      Monumentum.LOGGER.info("[container] {} matched '{}', replacing={}", id(), container.getTitle().getString(), replacesVanilla());
      if (replacesVanilla() && target.type().isEmpty() && target.title().isEmpty()) {
        throw new IllegalStateException("a replacing container feature needs a type or title");
      }
      ScreenEvents.afterRender(opened)
          .register((s, context, mouseX, mouseY, delta) ->
              runOrDisableFeature("render", () -> render(context, mouseX, mouseY)));
      ScreenMouseEvents.allowMouseClick(opened)
          .register((s, mouseX, mouseY, button) ->
              !(getOrDisableFeature("click", false, () -> mouseClicked(mouseX, mouseY, button))
                  || replaces(s)));
      ScreenKeyboardEvents.allowKeyPress(opened)
          .register((s, key, scancode, modifiers) ->
              !replaces(s)
                  || key == GLFW.GLFW_KEY_ESCAPE
                  || MinecraftClient.getInstance().options.inventoryKey.matchesKey(key, scancode));
      ScreenEvents.remove(opened)
          .register(s -> {
            screen = null;
            if (replacer == this) {
              replacer = null;
            }
          });
    });
  }

  private boolean matches(HandledScreen<?> candidate) {
    if (!target.type().isEmpty()) {
      try {
        String type =
            String.valueOf(Registries.SCREEN_HANDLER.getId(candidate.getScreenHandler().getType()));
        if (!target.type().equals(type)) {
          return false;
        }
      } catch (UnsupportedOperationException e) {
        return false;
      }
    }
    return target.title().isEmpty()
        || target.match().test(target.title(), candidate.getTitle().getString());
  }
}
