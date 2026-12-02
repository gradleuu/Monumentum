package io.max.monumentum.feature.features;

import static io.max.monumentum.Monumentum.LOGGER;

import io.max.monumentum.feature.Feature;
import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.util.Messenger;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.registry.Registries;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;

@FeatureInfo(id = "screen_debug")
public final class ScreenDebugFeature extends Feature {
  private int revision;

  @Override
  protected void hook() {
    ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
      Text title = screen.getTitle();
      String plain = title.getString();
      StringBuilder codepoints = new StringBuilder();
      plain.codePoints().forEach(cp -> codepoints.append(String.format("\\u%04X", cp)));
      LOGGER.info(
          "[screen] class={} title='{}' titleCodepoints={} titleJson={}",
          screen.getClass().getName(),
          plain,
          codepoints,
          Text.Serialization.toJsonString(title));

      if (!(screen instanceof HandledScreen<?> container)) {
        Messenger.sendClientMessage(
            Text.literal(
                "[debug] "
                    + screen.getClass().getSimpleName()
                    + " '"
                    + plain
                    + "' (not a HandledScreen)"));
        return;
      }
      ScreenHandler handler = container.getScreenHandler();
      String type;
      try {
        type = String.valueOf(Registries.SCREEN_HANDLER.getId(handler.getType()));
      } catch (UnsupportedOperationException e) {
        type = "none";
      }
      LOGGER.info(
          "[screen] handler={} type={} syncId={} slots={}",
          handler.getClass().getName(),
          type,
          handler.syncId,
          handler.slots.size());
      Messenger.sendClientMessage(
          Text.literal(
              "[debug] "
                  + screen.getClass().getSimpleName()
                  + " '"
                  + plain
                  + "' type="
                  + type
                  + " slots="
                  + handler.slots.size()
                  + " (full dump in latest.log)"));

      revision = -1;
      ScreenEvents.afterTick(screen)
          .register(s -> {
            if (handler.getRevision() != revision) {
              revision = handler.getRevision();
              dumpSlots(handler);
            }
          });
    });
  }

  private static void dumpSlots(ScreenHandler handler) {
    LOGGER.info("[screen] revision={} cursor={}", handler.getRevision(), handler.getCursorStack());
    for (int i = 0; i < handler.slots.size(); i++) {
      Slot slot = handler.slots.get(i);
      if (slot.getStack().isEmpty()) {
        continue;
      }
      LOGGER.info(
          "[screen] slot={} inv={}#{} item={} count={} name='{}' nbt={}",
          i,
          slot.inventory.getClass().getSimpleName(),
          slot.getIndex(),
          Registries.ITEM.getId(slot.getStack().getItem()),
          slot.getStack().getCount(),
          slot.getStack().getName().getString(),
          slot.getStack().getNbt());
    }
  }
}
