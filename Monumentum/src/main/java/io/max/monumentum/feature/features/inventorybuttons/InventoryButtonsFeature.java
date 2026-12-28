package io.max.monumentum.feature.features.inventorybuttons;

import static io.max.monumentum.feature.Trigger.SCREEN_OPENED;

import io.max.monumentum.Monumentum;
import io.max.monumentum.config.MonumentumConfig;
import io.max.monumentum.feature.Feature;
import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.feature.On;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

@FeatureInfo(id = "inventory_buttons")
public final class InventoryButtonsFeature extends Feature {
  private static final int MAX_COMMAND_LENGTH = 256;

  /** One line of the config list: {@code label | command | icon | close}. */
  private record Entry(String label, String command, String icon, boolean closeInventory) {
    static @Nullable Entry parse(String line) {
      String[] parts = line.split("\\|", -1);
      if (parts.length < 2 || parts[1].isBlank()) {
        return null;
      }
      String icon = parts.length > 2 ? parts[2].strip() : "";
      boolean close = parts.length > 3 && parts[3].strip().equalsIgnoreCase("true");
      return new Entry(parts[0].strip(), parts[1].strip(), icon, close);
    }
  }

  @On(SCREEN_OPENED)
  private void attach(InventoryScreen screen) {
    MonumentumConfig.InventoryButtons o = Monumentum.CONFIG.inventoryButtons;
    List<Entry> entries = new ArrayList<>();
    for (String line : o.buttons) {
      Entry entry = Entry.parse(line);
      if (entry != null) {
        entries.add(entry);
      }
    }
    if (entries.isEmpty()) {
      return;
    }
    int width = Math.max(4, o.buttonWidth);
    int height = Math.max(4, o.buttonHeight);
    List<CommandButton> buttons = new ArrayList<>();
    for (Entry entry : entries) {
      String command = entry.command();
      String label = entry.label();
      boolean close = entry.closeInventory();
      CommandButton button =
          new CommandButton(
              width, height, label, command, icon(entry.icon()), b -> run(command, close));
      buttons.add(button);
      Screens.getButtons(screen).add(button);
    }
    if (buttons.isEmpty()) {
      return;
    }
    ScreenEvents.beforeRender(screen)
        .register((s, context, mouseX, mouseY, delta) -> layout(screen, buttons, o, width, height));
    layout(screen, buttons, o, width, height);
  }

  private void layout(
      InventoryScreen screen,
      List<CommandButton> buttons,
      MonumentumConfig.InventoryButtons o,
      int w,
      int h) {
    boolean visible = isTurnedOnAndNotBroken();
    MonumentumConfig.InventorySide side = o.side;
    int gap = Math.max(0, o.gap);
    boolean horizontal =
        side == MonumentumConfig.InventorySide.ABOVE || side == MonumentumConfig.InventorySide.BELOW;
    int edge = horizontal ? screen.backgroundWidth : screen.backgroundHeight;
    int step = horizontal ? w + gap : h + gap;
    int perLine = o.perLine > 0 ? o.perLine : Math.max(1, (edge + gap) / step);

    for (int i = 0; i < buttons.size(); i++) {
      CommandButton button = buttons.get(i);
      button.visible = visible;
      int along = i % perLine;
      int line = i / perLine;
      int x;
      int y;
      switch (side) {
        case ABOVE -> {
          x = screen.x + along * (w + gap);
          y = screen.y - gap - h - line * (h + gap);
        }
        case BELOW -> {
          x = screen.x + along * (w + gap);
          y = screen.y + screen.backgroundHeight + gap + line * (h + gap);
        }
        case LEFT -> {
          x = screen.x - gap - w - line * (w + gap);
          y = screen.y + along * (h + gap);
        }
        default -> {
          x = screen.x + screen.backgroundWidth + gap + line * (w + gap);
          y = screen.y + along * (h + gap);
        }
      }
      button.setPosition(x + o.offsetX, y + o.offsetY);
    }
  }

  private void run(String command, boolean closeInventory) {
    runOrDisableFeature(
        "click",
        () -> {
          ClientPlayerEntity player = MinecraftClient.getInstance().player;
          if (player == null) {
            return;
          }
          String bare = command.startsWith("/") ? command.substring(1) : command;
          if (bare.isEmpty() || bare.length() > MAX_COMMAND_LENGTH) {
            Monumentum.LOGGER.warn("skipping potentially invalid command '{}'", command);
            return;
          }
          if (closeInventory) {
            player.closeHandledScreen();
          }
          player.networkHandler.sendChatCommand(bare);
        });
  }

  private static ItemStack icon(String id) {
    if (id == null || id.isBlank()) {
      return ItemStack.EMPTY;
    }
    Identifier parsed = Identifier.tryParse(id.strip());
    if (parsed == null || !Registries.ITEM.containsId(parsed)) {
      Monumentum.LOGGER.warn("unknown icon item '{}'", id);
      return ItemStack.EMPTY;
    }
    return new ItemStack(Registries.ITEM.get(parsed));
  }
}
