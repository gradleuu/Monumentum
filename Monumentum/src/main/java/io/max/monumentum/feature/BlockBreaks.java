package io.max.monumentum.feature;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.event.client.player.ClientPlayerBlockBreakEvents;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;

public final class BlockBreaks {
  private record Broken(ClientWorld world, BlockPos pos, BlockState before) {}

  private record Sent(Broken broken, int sequence) {}

  private static final List<Sent> WAITING = new ArrayList<>();

  // broken just now, its packet is sent right after
  private static @Nullable Broken unsent;

  private BlockBreaks() {}

  static void register() {
    ClientPlayerBlockBreakEvents.AFTER.register(
        (world, player, pos, state) -> unsent = new Broken(world, pos.toImmutable(), state));
  }

  public static void packetSent(Packet<?> packet) {
    if (packet instanceof PlayerActionC2SPacket action && unsent != null) {
      if (action.getPos().equals(unsent.pos())) {
        WAITING.add(new Sent(unsent, action.getSequence()));
      }
      unsent = null;
    }
  }

  public static void answered(int sequence) {
    ClientWorld world = MinecraftClient.getInstance().world;
    // every world counts from 0 again
    WAITING.removeIf(sent -> sent.broken().world() != world);

    List<Sent> done = WAITING.stream().filter(sent -> sent.sequence() <= sequence).toList();
    WAITING.removeAll(done);
    for (Sent sent : done) {
      Broken broken = sent.broken();
      if (!world.getBlockState(broken.pos()).isOf(broken.before().getBlock())) {
        Hooks.BLOCK_BROKEN.fire(listener -> listener.accept(broken.pos(), broken.before()));
        ChestLoots.blockBroken(broken.pos(), broken.before());
      }
    }
  }
}
