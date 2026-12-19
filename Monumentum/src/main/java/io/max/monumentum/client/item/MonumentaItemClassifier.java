package io.max.monumentum.client.item;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class MonumentaItemClassifier {
  private MonumentaItemClassifier() {}

  public static boolean isShulkerBox(ItemStack stack) {
    return stack.getItem() instanceof BlockItem item && item.getBlock() instanceof ShulkerBoxBlock;
  }

  public static @Nullable Block getPlacementPreview(ItemStack stack) {
    if (!isShulkerBox(stack)) {
      return null;
    }
    String name = stack.getName().getString().trim();
    if (name.equalsIgnoreCase("Firmament")) {
      return Blocks.PRISMARINE;
    }
    if (name.equalsIgnoreCase("Doorway from Eternity")) {
      return Blocks.BLACKSTONE;
    }
    return null;
  }

  public static boolean isPlacementProtected(ItemStack stack) {
    return getPlacementPreview(stack) != null;
  }
}
