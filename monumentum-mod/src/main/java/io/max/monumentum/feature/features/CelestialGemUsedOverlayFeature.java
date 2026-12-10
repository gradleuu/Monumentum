package io.max.monumentum.feature.features;

import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.feature.type.ItemOverlayFeature;
import io.max.monumentum.feature.type.ItemTarget;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.text.Text;

@FeatureInfo(id = "celestial_gem_used_overlay")
@ItemTarget
public final class CelestialGemUsedOverlayFeature extends ItemOverlayFeature {
  private final Label label = new Label(Text.literal("❃").styled(style -> style.withColor(0x9374FF)), 0, 0);

  @Override
  protected boolean accepts(ItemStack stack, NbtCompound tag) {
    return tag.contains("Monumenta", NbtElement.COMPOUND_TYPE)
        && tag.getCompound("Monumenta").contains("PlayerModified", NbtElement.COMPOUND_TYPE)
        && tag.getCompound("Monumenta").getCompound("PlayerModified").contains("CELESTIAL_GEM_USED");
  }

  @Override
  protected Label label(NbtCompound tag) {
    return label;
  }
}