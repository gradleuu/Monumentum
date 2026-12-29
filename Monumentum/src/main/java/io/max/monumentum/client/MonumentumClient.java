package io.max.monumentum.client;

import io.max.monumentum.command.ShardCommand;
import io.max.monumentum.feature.Features;
import io.max.monumentum.feature.Hooks;
import io.max.monumentum.hud.MonumentumHud;
import io.max.monumentum.util.Orasomn;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class MonumentumClient implements ClientModInitializer {
  @Override
  public void onInitializeClient() {
    Hooks.register();
    ShardCommand.register();
    initFeatures();
  }

  private static void initFeatures() {
    MonumentumHud hud = new MonumentumHud();
    hud.start();
    Orasomn.start();
    Features.startAll(hud);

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
