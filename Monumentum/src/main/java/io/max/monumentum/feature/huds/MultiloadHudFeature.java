package io.max.monumentum.feature.huds;

import io.max.monumentum.Monumentum;
import io.max.monumentum.feature.Hooks;
import io.max.monumentum.feature.HudFeature;
import io.max.monumentum.util.Anacosmia;
import java.util.List;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class MultiloadHudFeature extends HudFeature {
  public MultiloadHudFeature() {
    super(
        "multi_load_hud",
        () -> Monumentum.CONFIG.items.multiload,
        Monumentum.HUD_POSITIONS.multiload);
    on(Hooks.CROSSBOW_CHARGED, this::loaded);
  }

  @Override
  protected List<Text> linesToShow(ClientPlayerEntity player) {
    Anacosmia held = Anacosmia.of(player.getMainHandStack());
    int level = held.level("Multi-Load");
    return level > 0
        ? List.of(Text.literal(" " + ammo(held) + "/" + (level + 1)).formatted(Formatting.WHITE))
        : List.of();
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
