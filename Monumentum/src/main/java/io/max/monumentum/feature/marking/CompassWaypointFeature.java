package io.max.monumentum.feature.marking;

import io.max.monumentum.Monumentum;
import io.max.monumentum.config.MonumentumConfig;
import io.max.monumentum.feature.Feature;
import io.max.monumentum.feature.Hooks;
import io.max.monumentum.util.Projector;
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

public final class CompassWaypointFeature extends Feature {
  private static final int ICON = 16;
  private static final int TEXT_BELOW_CENTER = 10;

  private final ItemStack compass = new ItemStack(Items.COMPASS);
  private final Projector projector = Projector.get();
  private @Nullable BlockPos target;
  private int labelMetres = -1;
  private String label = "";

  public CompassWaypointFeature() {
    super("compass_waypoint", () -> Monumentum.CONFIG.compass.enabled);
    onTick(this::refresh);
    on(Hooks.HUD_RENDER, this::render);
  }

  private void refresh(ClientPlayerEntity player) {
    MonumentumConfig.Compass o = Monumentum.CONFIG.compass;
    boolean show =
        o.showWhenInInventory
            ? player.getInventory().containsAny(CompassWaypointFeature::isCompass)
            : isCompass(player.getMainHandStack()) || isCompass(player.getOffHandStack());
    ClientWorld world = MinecraftClient.getInstance().world;
    target = show && world != null ? world.getSpawnPos() : null;
  }

  private static boolean isCompass(ItemStack stack) {
    return stack.getItem() instanceof CompassItem;
  }

  private void render(DrawContext context, float tickDelta) {
    MinecraftClient client = MinecraftClient.getInstance();
    ClientPlayerEntity player = client.player;
    BlockPos pos = target;
    if (player == null || pos == null) {
      return;
    }
    Vector2f raw =
        projector.toScreen(
            Vec3d.ofCenter(pos),
            client.getWindow().getScaledWidth(),
            client.getWindow().getScaledHeight());
    if (raw == null) {
      return;
    }
    int x = Math.round(raw.x);
    int y = Math.round(raw.y);
    MonumentumConfig.Compass o = Monumentum.CONFIG.compass;
    TextRenderer font = client.textRenderer;
    int metres = (int) player.getPos().distanceTo(Vec3d.of(pos));
    if (metres != labelMetres) {
      labelMetres = metres;
      label = Projector.distance(metres);
    }
    int labelX = x - font.getWidth(label) / 2;

    if (o.showIcon) {
      context.drawItem(player, compass, x - ICON / 2, y - ICON / 2, 0);
      context.drawTextWithShadow(font, label, labelX, y + TEXT_BELOW_CENTER, o.textColor.toInt());
    } else {
      context.drawTextWithShadow(font, label, labelX, y, o.textColor.toInt());
    }
  }
}
