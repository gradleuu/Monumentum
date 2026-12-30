package io.max.monumentum.feature.poi;

import io.max.monumentum.feature.LootedChests;
import java.lang.ref.WeakReference;
import net.minecraft.block.BlockState;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;

final class PoiRun {
  private final String poi;
  // player can leave the world for good while this is still around
  private final WeakReference<ClientWorld> world;
  private final long startNanos = System.nanoTime();
  private long lastSeenNanos = startNanos;

  private final LootedChests looted = new LootedChests();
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
    if (looted.add(pos, chest)) {
      chests++;
    }
  }
}
