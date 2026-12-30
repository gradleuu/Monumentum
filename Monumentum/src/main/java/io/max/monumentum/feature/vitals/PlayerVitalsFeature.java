package io.max.monumentum.feature.vitals;

import io.max.monumentum.Monumentum;
import io.max.monumentum.api.MonumentumApi;
import io.max.monumentum.api.playerclass.ClassApi;
import io.max.monumentum.config.PlayerVitalsConfig;
import io.max.monumentum.feature.Feature;
import io.max.monumentum.feature.Hooks;
import io.max.monumentum.util.Kaleidoscope;
import io.max.monumentum.util.Projector;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector2f;

public final class PlayerVitalsFeature extends Feature {
  private static final int GAP = 2;

  private record Entry(
      PlayerVitals vitals, Text label, int labelWidth, Text name, int nameWidth) {
    static Entry of(AbstractClientPlayerEntity player, PlayerVitals vitals) {
      TextRenderer font = MinecraftClient.getInstance().textRenderer;
      Text label = vitals.label();
      Text name = player.getName();
      return new Entry(vitals, label, font.getWidth(label), name, font.getWidth(name));
    }
  }

  // by uuid, not by player: a player would keep the whole world in memory after leaving
  private Map<UUID, Entry> shown = Map.of();
  private final Projector projector = Projector.get();

  public PlayerVitalsFeature() {
    super("player_vitals", () -> Monumentum.CONFIG.players.vitals.enabled);
    onTick(this::refresh);
    on(Hooks.HUD_RENDER, this::render);
  }

  private void refresh(ClientPlayerEntity self) {
    ClientWorld world = MinecraftClient.getInstance().world;
    PlayerVitalsConfig o = Monumentum.CONFIG.players.vitals;
    if (world == null || !classAllowed(o)) {
      shown = Map.of();
      return;
    }
    List<AbstractClientPlayerEntity> nearest =
        world.getPlayers().stream()
            .filter(player -> eligible(player, self, o))
            .sorted(Comparator.comparingDouble(self::squaredDistanceTo))
            .limit(o.maxPlayers)
            .toList();
    Map<UUID, Entry> next = new HashMap<>();
    for (AbstractClientPlayerEntity player : nearest) {
      PlayerVitals fresh = PlayerVitals.of(player);
      Entry old = shown.get(player.getUuid());
      boolean unchanged = old != null && old.vitals().equals(fresh);
      next.put(player.getUuid(), unchanged ? old : Entry.of(player, fresh));
    }
    shown = next;
  }

  private static boolean eligible(
      AbstractClientPlayerEntity player, ClientPlayerEntity self, PlayerVitalsConfig o) {
    return player != self
        && !player.isSpectator()
        && player.getMaxHealth() < o.maxHealthCutoff
        && player.squaredDistanceTo(self) <= o.range * o.range;
  }

  private static boolean classAllowed(PlayerVitalsConfig o) {
    if (!o.onlyForClasses) {
      return true;
    }
    String current = MonumentumApi.find(ClassApi.class).map(api -> api.current().name()).orElse("");
    return o.classes.stream().anyMatch(current::equalsIgnoreCase);
  }

  private void render(DrawContext context, float tickDelta) {
    MinecraftClient client = MinecraftClient.getInstance();
    ClientWorld world = client.world;
    if (shown.isEmpty() || world == null) {
      return;
    }
    PlayerVitalsConfig o = Monumentum.CONFIG.players.vitals;
    int width = client.getWindow().getScaledWidth();
    int height = client.getWindow().getScaledHeight();
    for (AbstractClientPlayerEntity player : world.getPlayers()) {
      Entry entry = shown.get(player.getUuid());
      if (entry == null) {
        continue;
      }
      Vec3d anchor = player.getLerpedPos(tickDelta).add(0, player.getHeight() * o.anchorHeight, 0);
      Vector2f pos = projector.toScreen(anchor, width, height);
      if (pos != null) {
        draw(context, client.textRenderer, player, entry, pos, o.faceSize);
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
    int rowHeight = Math.max(face, font.fontHeight);
    int rowWidth = face + GAP + entry.nameWidth();
    int left = Math.round(pos.x - rowWidth / 2f);
    int top = Math.round(pos.y);

    PlayerSkinDrawer.draw(
        context, player.getSkinTextures(), left, top + (rowHeight - face) / 2, face);
    context.drawTextWithShadow(
        font,
        entry.name(),
        left + face + GAP,
        top + (rowHeight - font.fontHeight) / 2 + 1,
        Kaleidoscope.WHITE.rgb());

    float scale = entry.vitals().scale();
    context.getMatrices().push();
    try {
      context.getMatrices().translate(pos.x, top + rowHeight + GAP, 0);
      context.getMatrices().scale(scale, scale, 1f);
      context.drawTextWithShadow(
          font, entry.label(), -entry.labelWidth() / 2, 0, Kaleidoscope.WHITE.rgb());
    } finally {
      context.getMatrices().pop();
    }
  }
}
