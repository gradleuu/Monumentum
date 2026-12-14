package io.max.monumentum.util.render;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.joml.Vector4f;

public final class WorldProjection {
  private static final WorldProjection INSTANCE = new WorldProjection();
  private static boolean registered;

  private final Matrix4f view = new Matrix4f();
  private final Matrix4f projection = new Matrix4f();
  private final Vector4f scratch = new Vector4f();
  private Vec3d camera = Vec3d.ZERO;
  private boolean captured;

  private WorldProjection() {}

  public static synchronized WorldProjection get() {
    if (!registered) {
      registered = true;
      WorldRenderEvents.AFTER_SETUP.register(INSTANCE::capture);
    }
    return INSTANCE;
  }

  private void capture(WorldRenderContext context) {
    view.set(context.matrixStack().peek().getPositionMatrix());
    projection.set(context.projectionMatrix());
    camera = context.camera().getPos();
    captured = true;
  }

  public @Nullable Vector2f toScreen(Vec3d world, int scaledWidth, int scaledHeight) {
    if (!captured) {
      return null;
    }
    scratch.set(
        (float) (world.x - camera.x),
        (float) (world.y - camera.y),
        (float) (world.z - camera.z),
        1f);
    view.transform(scratch);
    projection.transform(scratch);
    if (scratch.w <= 0) {
      return null;
    }
    float ndcX = scratch.x / scratch.w;
    float ndcY = scratch.y / scratch.w;
    if (ndcX < -1 || ndcX > 1 || ndcY < -1 || ndcY > 1) {
      return null;
    }
    return new Vector2f((ndcX + 1f) / 2f * scaledWidth, (1f - ndcY) / 2f * scaledHeight);
  }
}
