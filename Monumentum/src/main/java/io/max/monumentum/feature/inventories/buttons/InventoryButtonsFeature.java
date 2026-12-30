package io.max.monumentum.feature.inventories.buttons;

import io.max.monumentum.Monumentum;
import io.max.monumentum.config.InventoryButtonsConfig;
import io.max.monumentum.config.InventoryButtonsConfig.InventorySide;
import io.max.monumentum.feature.Feature;
import io.max.monumentum.feature.Hooks;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

public final class InventoryButtonsFeature extends Feature {
  private static final int MAX_COMMAND_LENGTH = 256;

  public InventoryButtonsFeature() {
    super("inventory_buttons", () -> Monumentum.CONFIG.inventories.inventoryButtons.enabled);
    on(Hooks.SCREEN_OPENED, this::attach);
  }

  private void attach(Screen opened) {
    if (!(opened instanceof InventoryScreen screen)) {
      return;
    }
    InventoryButtonsConfig o = Monumentum.CONFIG.inventories.inventoryButtons;
    List<CommandButton> buttons = new ArrayList<>();
    for (String line : o.buttons) {
      // the added bars stand in for the optional parts
      String[] parts =
          Arrays.stream((line + "|||").split("\\|", -1)).map(String::strip).toArray(String[]::new);
      String command = parts[1];
      boolean close = parts[3].equalsIgnoreCase("true");
      if (!command.isEmpty()) {
        buttons.add(
            new CommandButton(
                o.buttonWidth,
                o.buttonHeight,
                parts[0],
                command,
                icon(parts[2]),
                b -> run(command, close)));
      }
    }
    Screens.getButtons(screen).addAll(buttons);
    ScreenEvents.beforeRender(screen)
        .register((s, context, mouseX, mouseY, delta) -> layout(screen, buttons, o));
  }

  private void layout(
      InventoryScreen screen, List<CommandButton> buttons, InventoryButtonsConfig o) {
    int stepX = o.buttonWidth + o.gap;
    int stepY = o.buttonHeight + o.gap;
    boolean horizontal = o.side == InventorySide.ABOVE || o.side == InventorySide.BELOW;
    int fitting =
        horizontal
            ? (screen.backgroundWidth + o.gap) / stepX
            : (screen.backgroundHeight + o.gap) / stepY;
    int perLine = o.perLine > 0 ? o.perLine : Math.max(1, fitting);

    for (int i = 0; i < buttons.size(); i++) {
      int along = i % perLine;
      int line = i / perLine;
      int x =
          switch (o.side) {
            case ABOVE, BELOW -> along * stepX;
            case LEFT -> -(line + 1) * stepX;
            case RIGHT -> screen.backgroundWidth + o.gap + line * stepX;
          };
      int y =
          switch (o.side) {
            case ABOVE -> -(line + 1) * stepY;
            case BELOW -> screen.backgroundHeight + o.gap + line * stepY;
            case LEFT, RIGHT -> along * stepY;
          };
      CommandButton button = buttons.get(i);
      button.visible = isTurnedOnAndNotBroken();
      button.setPosition(screen.x + x + o.offsetX, screen.y + y + o.offsetY);
    }
  }

  private void run(String command, boolean closeInventory) {
    runOrDisableFeature(
        "click",
        () -> {
          String bare = command.startsWith("/") ? command.substring(1) : command;
          if (bare.isEmpty() || bare.length() > MAX_COMMAND_LENGTH) {
            Monumentum.LOGGER.warn("skipping potentially invalid command '{}'", command);
            return;
          }
          ClientPlayerEntity player = MinecraftClient.getInstance().player;
          if (closeInventory) {
            player.closeHandledScreen();
          }
          player.networkHandler.sendChatCommand(bare);
        });
  }

  private static ItemStack icon(String id) {
    Optional<Item> item = Registries.ITEM.getOrEmpty(Identifier.tryParse(id));
    if (item.isEmpty() && !id.isEmpty()) {
      Monumentum.LOGGER.warn("unknown icon item '{}'", id);
    }
    return item.map(ItemStack::new).orElse(ItemStack.EMPTY);
  }
}
