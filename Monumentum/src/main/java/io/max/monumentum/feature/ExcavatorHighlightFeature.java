package io.max.monumentum.feature;

import io.max.monumentum.Monumentum;
import io.max.monumentum.util.Anacosmia;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;

public final class ExcavatorHighlightFeature extends Feature {
  private static final int BLOCKS = 9;
  private static final int CENTER = 1 << BLOCKS / 2;

  private int shapeKey;
  private VoxelShape shape = VoxelShapes.empty();

  public ExcavatorHighlightFeature() {
    super("excavator_highlight", () -> Monumentum.CONFIG.items.excavator.enabled);
    on(Hooks.WORLD_RENDER, this::render);
  }

  private void render(WorldRenderContext context) {
    MinecraftClient client = MinecraftClient.getInstance();
    ClientPlayerEntity player = client.player;
    ClientWorld world = client.world;
    if (player == null
        || world == null
        || !context.blockOutlines()
        || player.isSneaking()
        || Anacosmia.of(player.getMainHandStack()).level("Excavator") <= 0
        || !(client.crosshairTarget instanceof BlockHitResult hit)
        || hit.getType() != HitResult.Type.BLOCK
        || world.getBlockState(hit.getBlockPos()).isOf(Blocks.SPAWNER)) {
      return;
    }
    BlockPos center = hit.getBlockPos();
    Direction.Axis axis = hit.getSide().getAxis();
    int solid = solidBlocks(world, center, axis);
    if (solid != CENTER) {
      draw(context, center, outline(axis, solid));
    }
  }

  private static int solidBlocks(ClientWorld world, BlockPos center, Direction.Axis axis) {
    int solid = CENTER;
    int bit = 1;
    for (BlockPos pos : around(center, axis)) {
      if (!world.getBlockState(pos).getOutlineShape(world, pos).isEmpty()) {
        solid |= bit;
      }
      bit <<= 1;
    }
    return solid;
  }

  private VoxelShape outline(Direction.Axis axis, int solid) {
    int key = axis.ordinal() << BLOCKS | solid;
    if (key != shapeKey) {
      VoxelShape merged = VoxelShapes.empty();
      int bit = 1;
      for (BlockPos pos : around(BlockPos.ORIGIN, axis)) {
        if ((solid & bit) != 0) {
          merged =
              VoxelShapes.union(
                  merged, VoxelShapes.fullCube().offset(pos.getX(), pos.getY(), pos.getZ()));
        }
        bit <<= 1;
      }
      shape = merged;
      shapeKey = key;
    }
    return shape;
  }

  private static Iterable<BlockPos> around(BlockPos center, Direction.Axis axis) {
    int x = axis == Direction.Axis.X ? 0 : 1;
    int y = axis == Direction.Axis.Y ? 0 : 1;
    int z = axis == Direction.Axis.Z ? 0 : 1;
    return BlockPos.iterate(center.add(-x, -y, -z), center.add(x, y, z));
  }

  private static void draw(WorldRenderContext context, BlockPos center, VoxelShape outline) {
    int argb = Monumentum.CONFIG.items.excavator.outlineColor.toInt();
    Vec3d camera = context.camera().getPos();
    WorldRenderer.drawCuboidShapeOutline(
        context.matrixStack(),
        context.consumers().getBuffer(RenderLayer.getLines()),
        outline,
        center.getX() - camera.x,
        center.getY() - camera.y,
        center.getZ() - camera.z,
        (argb >> 16 & 0xFF) / 255f,
        (argb >> 8 & 0xFF) / 255f,
        (argb & 0xFF) / 255f,
        (argb >>> 24) / 255f);
  }
}
