package io.max.monumentum.feature.features.celestialgem;

import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.feature.type.ItemOverlayFeature;
import io.max.monumentum.feature.type.ItemTarget;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;

@FeatureInfo(id = "celestial_gem_used_overlay")
@ItemTarget
public final class CelestialGemUsedItemOverlayFeature extends ItemOverlayFeature {
  private final Label label =
      new Label(Text.literal("❃").styled(style -> style.withColor(0x9374FF)), 0, 0);

  @Override
  protected boolean accepts(ItemStack stack, NbtCompound tag) {
    return tag.getCompound("Monumenta")
        .getCompound("PlayerModified")
        .contains("CELESTIAL_GEM_USED");
  }

  @Override
  protected Label label(NbtCompound tag) {
    return label;
  }
}
