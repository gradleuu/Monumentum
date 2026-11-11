package io.max.monumentum.client.item;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;

public final class MonumentaItemClassifier {

    private MonumentaItemClassifier() {
    }

    public static Block getPlacementPreview(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof BlockItem blockItem)) {
            return null;
        }

        if (!(blockItem.getBlock() instanceof ShulkerBoxBlock)) {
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
