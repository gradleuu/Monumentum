package io.max.monumentum.feature;

import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;

public final class ChestLoots {
  private record Clicked(BlockPos pos, BlockState chest, long nanos) {}

  private static final long OPEN_WITHIN_NANOS = 2_000_000_000L;

  private static @Nullable Clicked clicked;

  private ChestLoots() {}

  public static void packetSent(Packet<?> packet) {
    ClientWorld world = MinecraftClient.getInstance().world;
    if (world != null && packet instanceof PlayerInteractBlockC2SPacket click) {
      BlockPos pos = click.getBlockHitResult().getBlockPos();
      BlockState state = world.getBlockState(pos);
      clicked =
          state.getBlock() instanceof ChestBlock
              ? new Clicked(pos, state, System.nanoTime())
              : null;
    }
  }

  static void screenOpened(Screen screen) {
    Clicked chest = clicked;
    if (chest == null || !(screen instanceof GenericContainerScreen)) {
      return;
    }
    clicked = null;
    if (System.nanoTime() - chest.nanos() <= OPEN_WITHIN_NANOS) {
      looted(chest.pos(), chest.chest());
    }
  }

  static void blockBroken(BlockPos pos, BlockState before) {
    if (before.getBlock() instanceof ChestBlock) {
      looted(pos, before);
    }
  }

  private static void looted(BlockPos pos, BlockState chest) {
    Hooks.CHEST_LOOTED.fire(listener -> listener.accept(pos, chest));
  }
}
