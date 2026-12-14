package io.max.monumentum.feature.features.compass;

import io.max.monumentum.config.options.CompassWaypointOptions;
import io.max.monumentum.feature.Feature;
import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.util.render.WorldProjection;
import java.util.Locale;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.item.CompassItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector2f;

@FeatureInfo(id = "compass_waypoint", options = CompassWaypointOptions.class)
public final class CompassWaypointFeature extends Feature {
  private static final int ICON = 16;
  private static final int TEXT_BELOW_CENTER = 10;

  private final ItemStack compass = new ItemStack(Items.COMPASS);
  private WorldProjection projection;
  private @Nullable BlockPos target;

  @Override
  protected void hook() {
    projection = WorldProjection.get();
    everyTickWhileInGame("tick", this::refresh);
    HudRenderCallback.EVENT.register(
        (context, tickDelta) -> {
          if (target != null) {
            runOrDisableFeature("render", () -> render(context));
          }
        });
  }

  private void refresh(ClientPlayerEntity player) {
    CompassWaypointOptions o = options();
    boolean show =
        o.showWhenInInventory
            ? player.getInventory().containsAny(stack -> stack.isOf(Items.COMPASS))
            : isCompass(player.getMainHandStack()) || isCompass(player.getOffHandStack());
    ClientWorld world = MinecraftClient.getInstance().world;
    target = show && world != null ? world.getSpawnPos() : null;
  }

  private static boolean isCompass(ItemStack stack) {
    return stack.getItem() instanceof CompassItem;
  }

  private void render(DrawContext context) {
    MinecraftClient client = MinecraftClient.getInstance();
    ClientPlayerEntity player = client.player;
    BlockPos pos = target;
    if (player == null || pos == null) {
      return;
    }
    Vector2f raw =
        projection.toScreen(
            Vec3d.ofCenter(pos),
            client.getWindow().getScaledWidth(),
            client.getWindow().getScaledHeight());
    if (raw == null) {
      return;
    }
    int x = Math.round(raw.x);
    int y = Math.round(raw.y);
    CompassWaypointOptions o = options();
    TextRenderer font = client.textRenderer;
    String label = distanceLabel(player, pos);

    if (o.showIcon) {
      context.drawItem(player, compass, x - ICON / 2, y - ICON / 2, 0);
      context.drawTextWithShadow(
          font, label, x - font.getWidth(label) / 2, y + TEXT_BELOW_CENTER, o.textColor);
    } else {
      context.drawTextWithShadow(font, label, x - font.getWidth(label) / 2, y, o.textColor);
    }
  }

  private static String distanceLabel(ClientPlayerEntity player, BlockPos target) {
    double dx = target.getX() - player.getX();
    double dy = target.getY() - player.getY();
    double dz = target.getZ() - player.getZ();
    int distance = (int) Math.sqrt(dx * dx + dy * dy + dz * dz);
    return distance >= 1000
        ? String.format(Locale.ROOT, "%.1fkm", distance / 1000.0)
        : distance + "m";
  }
}
