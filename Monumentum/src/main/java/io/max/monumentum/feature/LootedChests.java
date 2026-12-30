package io.max.monumentum.feature;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.enums.ChestType;
import net.minecraft.util.math.BlockPos;

public final class LootedChests {
  private final Set<BlockPos> positions = new HashSet<>();

  public boolean add(BlockPos pos, BlockState chest) {
    boolean isNew = positions.add(pos.toImmutable());
    if (chest.get(ChestBlock.CHEST_TYPE) != ChestType.SINGLE) {
      isNew &= positions.add(pos.offset(ChestBlock.getFacing(chest)));
    }
    return isNew;
  }
}
