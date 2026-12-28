package io.max.monumentum.feature.features.multiload;

import static io.max.monumentum.feature.Trigger.CROSSBOW_CHARGED;

import io.max.monumentum.Monumentum;
import io.max.monumentum.config.MonumentumConfig;
import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.feature.On;
import io.max.monumentum.feature.type.OneLineTextGuiFeature;
import io.max.monumentum.util.Probe;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

@FeatureInfo(id = "multi_load_hud")
public final class MultiloadHudFeature extends OneLineTextGuiFeature {
  @Override
  protected MonumentumConfig.HudSection placement() {
    return Monumentum.CONFIG.multiLoadHud;
  }

  @Override
  protected Text textToShow() {
    ClientPlayerEntity player = MinecraftClient.getInstance().player;
    Probe held = Probe.of(player.getMainHandStack());
    int level = held.level("Multi-Load");
    return level > 0
        ? Text.literal(" " + ammo(held) + "/" + (level + 1)).formatted(Formatting.WHITE)
        : null;
  }

  @On(CROSSBOW_CHARGED)
  private boolean loaded(ItemStack crossbow) {
    Probe item = Probe.of(crossbow);
    return Monumentum.CONFIG.multiLoadHud.showLoaded
        && item.level("Multi-Load") > 0
        && ammo(item) > 0;
  }

  private static int ammo(Probe item) {
    return item.playerModified().getInt("RepeaterAmmo");
  }
}
