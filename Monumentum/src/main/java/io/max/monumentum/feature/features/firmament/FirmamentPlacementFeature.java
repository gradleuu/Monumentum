package io.max.monumentum.feature.features.firmament;

import static io.max.monumentum.feature.Trigger.PLACEMENT_PREVIEW;

import io.max.monumentum.feature.Feature;
import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.feature.On;
import io.max.monumentum.util.Probe;
import java.util.Locale;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.ItemStack;
import org.jetbrains.annotations.Nullable;

@FeatureInfo(id = "firmament_placement")
public final class FirmamentPlacementFeature extends Feature {
  @On(PLACEMENT_PREVIEW)
  private @Nullable Block placed(ItemStack stack) {
    if (!Probe.isShulker(stack)) {
      return null;
    }
    return switch (stack.getName().getString().trim().toLowerCase(Locale.ROOT)) {
      case "firmament" -> Blocks.PRISMARINE;
      case "doorway from eternity" -> Blocks.BLACKSTONE;
      default -> null;
    };
  }
}
