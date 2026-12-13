package io.max.monumentum.client;

import io.max.monumentum.command.ShardCommand;
import io.max.monumentum.feature.Features;
import io.max.monumentum.hud.MonumentumHud;
import io.max.monumentum.service.EquipmentService;
import io.max.monumentum.util.Ticker;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class MonumentumClient implements ClientModInitializer {
  @Override
  public void onInitializeClient() {
    EquipmentService.register();
    ShardCommand.register();
    initFeatures();
  }

  private static void initFeatures() {
    MonumentumHud hud = new MonumentumHud();
    hud.startTicking();
    Ticker ticker = new Ticker();
    ticker.start();
    Features.startAll(hud, ticker);

    KeyBinding openHudEditor =
        KeyBindingHelper.registerKeyBinding(
            new KeyBinding(
                "key.monumentum.hud_editor",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_UNKNOWN,
                "key.categories.monumentum"));
    ClientTickEvents.END_CLIENT_TICK.register(
        client -> {
          while (openHudEditor.wasPressed()) {
            hud.openEditor();
          }
        });
  }
}
