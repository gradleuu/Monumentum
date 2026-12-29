package io.max.monumentum.feature.huds;

import io.max.monumentum.Monumentum;
import io.max.monumentum.feature.Hooks;
import io.max.monumentum.feature.OneLineHudFeature;
import io.max.monumentum.util.Anacosmia;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class MultiloadHudFeature extends OneLineHudFeature {
  public MultiloadHudFeature() {
    super(
        "multi_load_hud",
        () -> Monumentum.CONFIG.items.multiload,
        Monumentum.HUD_POSITIONS.multiload);
    on(Hooks.CROSSBOW_CHARGED, this::loaded);
  }

  @Override
  protected Text textToShow() {
    ClientPlayerEntity player = MinecraftClient.getInstance().player;
    Anacosmia held = Anacosmia.of(player.getMainHandStack());
    int level = held.level("Multi-Load");
    return level > 0
        ? Text.literal(" " + ammo(held) + "/" + (level + 1)).formatted(Formatting.WHITE)
        : null;
  }

  private boolean loaded(ItemStack crossbow) {
    Anacosmia item = Anacosmia.of(crossbow);
    return Monumentum.CONFIG.items.multiload.showLoaded
        && item.level("Multi-Load") > 0
        && ammo(item) > 0;
  }

  private static int ammo(Anacosmia item) {
    return item.playerModified().getInt("RepeaterAmmo");
  }
}
