package io.max.monumentum.feature.features.multiload;

import static io.max.monumentum.feature.Trigger.CROSSBOW_CHARGED;

import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.feature.On;
import io.max.monumentum.feature.type.OneLineTextGuiFeature;
import io.max.monumentum.util.Probe;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

@FeatureInfo(
    id = "multi_load_hud",
    options = MultiLoadHudOptions.class,
    anchor = @FeatureInfo.Anchor(x = 0.5f, y = 0.05f))
public final class MultiloadHudFeature extends OneLineTextGuiFeature {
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
    return this.<MultiLoadHudOptions>options().showLoaded
        && item.level("Multi-Load") > 0
        && ammo(item) > 0;
  }

  private static int ammo(Probe item) {
    return item.playerModified().getInt("RepeaterAmmo");
  }
}
