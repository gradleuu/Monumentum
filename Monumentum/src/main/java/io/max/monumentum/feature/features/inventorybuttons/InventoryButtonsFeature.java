package io.max.monumentum.feature.features.inventorybuttons;

import io.max.monumentum.Monumentum;
import io.max.monumentum.config.options.InventoryButtonsOptions;
import io.max.monumentum.config.options.InventoryButtonsOptions.Entry;
import io.max.monumentum.config.options.InventoryButtonsOptions.Side;
import io.max.monumentum.feature.Feature;
import io.max.monumentum.feature.FeatureInfo;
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

@FeatureInfo(id = "inventory_buttons", options = InventoryButtonsOptions.class)
public final class InventoryButtonsFeature extends Feature {
  private static final int MAX_COMMAND_LENGTH = 256;

  @Override
  protected void hook() {
    ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
      if (screen instanceof InventoryScreen inventory) {
        runOrDisableFeature("init", () -> attach(inventory));
      }
    });
  }

  private void attach(InventoryScreen screen) {
    InventoryButtonsOptions o = options();
    if (o.buttons == null || o.buttons.isEmpty()) {
      return;
    }
    int width = Math.max(4, o.buttonWidth);
    int height = Math.max(4, o.buttonHeight);
    List<CommandButton> buttons = new ArrayList<>();
    for (Entry entry : o.buttons) {
      if (entry == null || entry.command == null || entry.command.isBlank()) {
        continue;
      }
      String command = entry.command.strip();
      String label = entry.label == null ? "" : entry.label;
      boolean close = entry.closeInventory;
      CommandButton button =
          new CommandButton(
              width, height, label, command, icon(entry.icon), b -> run(command, close));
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
      InventoryButtonsOptions o,
      int w,
      int h) {
    boolean visible = isTurnedOnAndNotBroken();
    Side side = o.side == null ? Side.ABOVE : o.side;
    int gap = Math.max(0, o.gap);
    boolean horizontal = side == Side.ABOVE || side == Side.BELOW;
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
      Monumentum.LOGGER.warn("[inventory_buttons] unknown icon item '{}'", id);
      return ItemStack.EMPTY;
    }
    return new ItemStack(Registries.ITEM.get(parsed));
  }
}
