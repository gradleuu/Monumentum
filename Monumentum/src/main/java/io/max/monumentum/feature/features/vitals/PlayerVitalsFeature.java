package io.max.monumentum.feature.features.vitals;

import io.max.monumentum.api.MonumentumApi;
import io.max.monumentum.api.playerclass.ClassApi;
import io.max.monumentum.config.options.PlayerVitalsOptions;
import io.max.monumentum.feature.Feature;
import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.util.render.WorldProjection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector2f;

@FeatureInfo(id = "player_vitals", options = PlayerVitalsOptions.class)
public final class PlayerVitalsFeature extends Feature {
  private static final int GAP = 2;

  private record Entry(PlayerVitals vitals, Text label, int labelWidth) {}

  private final Map<UUID, Entry> shown = new HashMap<>();
  private WorldProjection projection;

  @Override
  protected void hook() {
    projection = WorldProjection.get();
    everyTickWhileInGame("tick", this::refresh);
    HudRenderCallback.EVENT.register((context, tickDelta) -> {
      if (!shown.isEmpty()) {
        runOrDisableFeature("render", () -> render(context, tickDelta));
      }
    });
  }

  private void refresh(ClientPlayerEntity self) {
    ClientWorld world = MinecraftClient.getInstance().world;
    PlayerVitalsOptions o = options();
    if (world == null || !classAllowed(o)) {
      shown.clear();
      return;
    }
    double rangeSq = o.range * o.range;
    TextRenderer font = MinecraftClient.getInstance().textRenderer;
    Set<UUID> present = new HashSet<>();
    for (AbstractClientPlayerEntity player : world.getPlayers()) {
      if (player == self
          || player.isSpectator()
          || player.getMaxHealth() >= o.maxHealthCutoff
          || player.squaredDistanceTo(self) > rangeSq) {
        continue;
      }
      UUID id = player.getUuid();
      present.add(id);
      PlayerVitals fresh = PlayerVitals.of(player);
      Entry old = shown.get(id);
      if (old == null || !old.vitals().equals(fresh)) {
        Text label = fresh.label();
        shown.put(id, new Entry(fresh, label, font.getWidth(label)));
      }
    }
    shown.keySet().retainAll(present);
  }

  private static boolean classAllowed(PlayerVitalsOptions o) {
    if (!o.onlyForClasses) {
      return true;
    }
    String current = MonumentumApi.find(ClassApi.class).map(api -> api.current().name()).orElse("");
    return o.classes != null && o.classes.stream().anyMatch(current::equalsIgnoreCase);
  }

  private void render(DrawContext context, float tickDelta) {
    MinecraftClient client = MinecraftClient.getInstance();
    ClientWorld world = client.world;
    if (world == null) {
      return;
    }
    PlayerVitalsOptions o = options();
    int width = client.getWindow().getScaledWidth();
    int height = client.getWindow().getScaledHeight();
    for (Map.Entry<UUID, Entry> e : shown.entrySet()) {
      PlayerEntity player = world.getPlayerByUuid(e.getKey());
      if (!(player instanceof AbstractClientPlayerEntity clientPlayer)) {
        continue;
      }
      Vec3d anchor = player.getLerpedPos(tickDelta).add(0, player.getHeight() * o.anchorHeight, 0);
      Vector2f pos = projection.toScreen(anchor, width, height);
      if (pos != null) {
        draw(
            context, client.textRenderer, clientPlayer, e.getValue(), pos, Math.max(1, o.faceSize));
      }
    }
  }

  private static void draw(
      DrawContext context,
      TextRenderer font,
      AbstractClientPlayerEntity player,
      Entry entry,
      Vector2f pos,
      int face) {
    Text name = player.getName();
    int rowHeight = Math.max(face, font.fontHeight);
    int rowWidth = face + GAP + font.getWidth(name);
    int left = Math.round(pos.x - rowWidth / 2f);
    int top = Math.round(pos.y);

    PlayerSkinDrawer.draw(
        context, player.getSkinTextures(), left, top + (rowHeight - face) / 2, face);
    context.drawTextWithShadow(
        font, name, left + face + GAP, top + (rowHeight - font.fontHeight) / 2 + 1, 0xFFFFFF);

    float scale = entry.vitals().scale();
    context.getMatrices().push();
    try {
      context.getMatrices().translate(pos.x, top + rowHeight + GAP, 0);
      context.getMatrices().scale(scale, scale, 1f);
      context.drawTextWithShadow(font, entry.label(), -entry.labelWidth() / 2, 0, 0xFFFFFF);
    } finally {
      context.getMatrices().pop();
    }
  }
}
