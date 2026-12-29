package io.max.monumentum.feature;

import io.max.monumentum.Monumentum;
import io.max.monumentum.util.Anacosmia;

import java.util.Locale;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class FirmamentAntighostFeature extends Feature {
  public FirmamentAntighostFeature() {
    super("firmament_antighost", () -> Monumentum.CONFIG.misc.firmamentAntighost);
    on(Hooks.PLACEMENT_PREVIEW, this::placed);
  }

  private @Nullable Block placed(ItemStack stack) {
    if (!Anacosmia.isShulker(stack)) {
      return null;
    }
    return switch (stack.getName().getString().trim().toLowerCase(Locale.ROOT)) {
      case "firmament" -> Blocks.PRISMARINE;
      case "doorway from eternity" -> Blocks.BLACKSTONE;
      default -> null;
    };
  }
}
