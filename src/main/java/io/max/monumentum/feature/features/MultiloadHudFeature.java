package io.max.monumentum.feature.features;

import io.max.monumentum.Monumentum;
import io.max.monumentum.feature.OneLineTextHudFeature;
import io.max.monumentum.service.EquipmentService;
import io.max.monumentum.util.nbt.MonumentaNbt;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class MultiloadHudFeature extends OneLineTextHudFeature {
  int multiLoadLevel = 0;
  int repeaterAmmo = 0;

  public MultiloadHudFeature() {
    super("multi_load_hud", () -> Monumentum.CONFIG.get().multiLoadHudOptions);
  }

  @Override
  protected void listenForChanges() {
    EquipmentService.ON_CHANGED.register((snapshot, changedSlots) -> {
      if (!changedSlots.contains(EquipmentSlot.MAINHAND)) return;
      multiLoadLevel = snapshot.getLevel(EquipmentSlot.MAINHAND, "Multi-Load");
      NbtCompound playerModified = MonumentaNbt.getNestedCompound(snapshot.getStack(EquipmentSlot.MAINHAND), "PlayerModified");
      if (playerModified != null) {
        repeaterAmmo = playerModified.getInt("RepeaterAmmo");
      }
      requestRedraw();
    });
  }

  @Override
  protected boolean hasSomethingToShow() {
    return multiLoadLevel > 0;
  }

  @Override
  protected Text textToShow() {
    return Text.literal(" " + repeaterAmmo + "/" + (multiLoadLevel + 1)).formatted(Formatting.WHITE);
  }
}
