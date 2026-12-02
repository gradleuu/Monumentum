package io.max.monumentum.feature.features;

import io.max.monumentum.config.options.MultiLoadHudOptions;
import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.feature.type.OneLineTextGuiFeature;
import io.max.monumentum.service.EquipmentService;
import io.max.monumentum.util.nbt.MonumentaNbt;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

@FeatureInfo(id = "multi_load_hud", options = MultiLoadHudOptions.class)
public final class MultiloadHudFeature extends OneLineTextGuiFeature {
  private int multiLoadLevel;
  private int repeaterAmmo;

  @Override
  protected void listenForChanges() {
    EquipmentService.ON_CHANGED.register((snapshot, changedSlots) -> {
      if (!changedSlots.contains(EquipmentSlot.MAINHAND)) return;
      multiLoadLevel = snapshot.getLevel(EquipmentSlot.MAINHAND, "Multi-Load");
      NbtCompound playerModified =
          MonumentaNbt.getNestedCompound(
              snapshot.getStack(EquipmentSlot.MAINHAND), "PlayerModified");
      repeaterAmmo = playerModified == null ? 0 : playerModified.getInt("RepeaterAmmo");
      requestRedraw();
    });
  }

  @Override
  protected boolean hasSomethingToShow() {
    return multiLoadLevel > 0;
  }

  @Override
  protected Text textToShow() {
    return Text.literal(" " + repeaterAmmo + "/" + (multiLoadLevel + 1))
        .formatted(Formatting.WHITE);
  }
}
