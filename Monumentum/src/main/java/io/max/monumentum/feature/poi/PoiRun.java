package io.max.monumentum.feature.poi;

import java.lang.ref.WeakReference;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.enums.ChestType;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;

final class PoiRun {
  private final String poi;
  // player can leave the world for good while this is still around
  private final WeakReference<ClientWorld> world;
  private final long startNanos = System.nanoTime();
  private long lastSeenNanos = startNanos;

  private final Set<BlockPos> lootedPositions = new HashSet<>();
  private int chests;
  private int spawners;

  PoiRun(String poi, ClientWorld world) {
    this.poi = poi;
    this.world = new WeakReference<>(world);
  }

  String poi() {
    return poi;
  }

  int chests() {
    return chests;
  }

  int spawners() {
    return spawners;
  }

  boolean isIn(ClientWorld current) {
    return world.get() == current;
  }

  void tick() {
    lastSeenNanos = System.nanoTime();
  }

  long elapsedNanos() {
    return lastSeenNanos - startNanos;
  }

  void spawnerBroken() {
    spawners++;
  }

  void chestLooted(BlockPos pos, BlockState chest) {
    boolean isNew = lootedPositions.add(pos.toImmutable());
    if (chest.get(ChestBlock.CHEST_TYPE) != ChestType.SINGLE) {
      isNew &= lootedPositions.add(pos.offset(ChestBlock.getFacing(chest)));
    }
    if (isNew) {
      chests++;
    }
  }
}
