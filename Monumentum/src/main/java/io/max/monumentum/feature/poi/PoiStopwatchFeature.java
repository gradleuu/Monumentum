package io.max.monumentum.feature.poi;

import io.max.monumentum.Monumentum;
import io.max.monumentum.config.PoiStopwatchConfig;
import io.max.monumentum.feature.Hooks;
import io.max.monumentum.feature.HudFeature;
import io.max.monumentum.hud.HudBackground;
import io.max.monumentum.util.Messenger;
import io.max.monumentum.util.Orasomn;
import io.max.monumentum.util.font.Glyph;
import java.util.List;
import java.util.Locale;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

public final class PoiStopwatchFeature extends HudFeature {
  private enum End {
    FINISHED,
    STOPPED,
    LEFT;

    private String messageKey() {
      return "monumentum.feature.poi_stopwatch." + name().toLowerCase(Locale.ROOT);
    }
  }

  private record ClickedChest(BlockPos pos, BlockState state, long nanos) {}

  private static final long OPEN_WITHIN_NANOS = 2_000_000_000L;

  private final KeyBinding toggleKey =
      new KeyBinding(
          "key.monumentum.poi_stopwatch",
          InputUtil.Type.KEYSYM,
          GLFW.GLFW_KEY_K,
          "key.categories.monumentum");

  private @Nullable PoiRun run;
  private @Nullable ClickedChest clickedChest;
  private @Nullable PoiEntrance nearby;

  private @Nullable String standingAt;

  public PoiStopwatchFeature() {
    super(
        "poi_stopwatch",
        () -> Monumentum.CONFIG.poiStopwatch,
        Monumentum.HUD_POSITIONS.poiStopwatch);
    onTick(this::tick);
    on(Hooks.PACKET_SENT, this::packetSent);
    on(Hooks.SCREEN_OPENED, this::screenOpened);
    on(Hooks.BLOCK_BROKEN, this::blockBroken);
  }

  @Override
  protected void start() {
    KeyBindingHelper.registerKeyBinding(toggleKey);
  }

  @Override
  protected List<Text> linesToShow(ClientPlayerEntity player) {
    if (run != null) {
      return List.of(
          white(run.poi()),
          Glyph.HOURGLASS.get().append(white(" " + Orasomn.stopwatch(run.elapsedNanos()))),
          Text.empty()
              .append(Glyph.CHEST.get().append(white(" " + run.chests())))
              .append("  ")
              .append(Glyph.SPAWNER.get().append(white(" " + run.spawners()))));
    }
    if (Monumentum.CONFIG.poiStopwatch.showHint && canStartByKey() && !toggleKey.isUnbound()) {
      return List.of(
          Text.translatable(
              "monumentum.feature.poi_stopwatch.hint",
              toggleKey.getBoundKeyLocalizedText(),
              nearby.name()));
    }
    return List.of();
  }

  @Override
  protected HudBackground background() {
    return HudBackground.TRANSLUCENT;
  }

  private void tick(ClientPlayerEntity player) {
    if (run != null) {
      if (run.isIn(player.clientWorld)) {
        run.tick();
      } else {
        end(End.LEFT);
      }
    }

    PoiStopwatchConfig o = Monumentum.CONFIG.poiStopwatch;
    nearby = PoiEntrance.nearest(player, Math.max(o.startRange, o.autoStartRange));

    boolean walkedIn = updateStandingAt(o.autoStartRange);
    if (keyPressed()) {
      if (run != null) {
        end(End.STOPPED);
      } else if (canStartByKey()) {
        begin(nearby.name(), player.clientWorld);
      }
    } else if (o.autoStart && walkedIn && (run == null || !run.poi().equals(standingAt))) {
      if (run != null) {
        end(End.STOPPED);
      }
      begin(standingAt, player.clientWorld);
    }
  }

  private boolean updateStandingAt(double range) {
    String before = standingAt;
    standingAt = nearby != null && nearby.distance() <= range ? nearby.name() : null;
    return standingAt != null && !standingAt.equals(before);
  }

  private boolean keyPressed() {
    boolean pressed = false;
    while (toggleKey.wasPressed()) {
      pressed = true;
    }
    return pressed;
  }

  private boolean canStartByKey() {
    return nearby != null && nearby.distance() <= Monumentum.CONFIG.poiStopwatch.startRange;
  }

  private void begin(String poi, ClientWorld world) {
    run = new PoiRun(poi, world);
    clickedChest = null;
    Messenger.sendClientMessage(
        Text.translatable("monumentum.feature.poi_stopwatch.started", white(poi)));
  }

  private void end(End how) {
    PoiRun ended = run;
    run = null;
    clickedChest = null;
    Messenger.sendClientMessage(
        Text.translatable(
            how.messageKey(),
            white(ended.poi()),
            white(Orasomn.stopwatch(ended.elapsedNanos())),
            white(ended.chests()),
            white(ended.spawners())));
  }

  private void packetSent(Packet<?> packet) {
    ClientWorld world = MinecraftClient.getInstance().world;
    if (run == null || world == null || !(packet instanceof PlayerInteractBlockC2SPacket click)) {
      return;
    }
    BlockPos pos = click.getBlockHitResult().getBlockPos();
    BlockState state = world.getBlockState(pos);
    if (!(state.getBlock() instanceof ChestBlock)) {
      clickedChest = null;
    } else if (isLastChest(world, pos)) {
      finish(pos, state);
    } else {
      clickedChest = new ClickedChest(pos, state, System.nanoTime());
    }
  }

  private void screenOpened(Screen screen) {
    ClickedChest chest = clickedChest;
    if (run == null || chest == null || !(screen instanceof GenericContainerScreen)) {
      return;
    }
    clickedChest = null;
    if (System.nanoTime() - chest.nanos() <= OPEN_WITHIN_NANOS) {
      run.chestLooted(chest.pos(), chest.state());
    }
  }

  private void blockBroken(BlockPos pos, BlockState before) {
    ClientWorld world = MinecraftClient.getInstance().world;
    if (run == null || world == null) {
      return;
    }
    if (before.isOf(Blocks.SPAWNER)) {
      run.spawnerBroken();
    } else if (before.getBlock() instanceof ChestBlock) {
      if (isLastChest(world, pos)) {
        finish(pos, before);
      } else {
        run.chestLooted(pos, before);
      }
    }
  }

  private static boolean isLastChest(ClientWorld world, BlockPos pos) {
    return world.getBlockState(pos.down()).isOf(Blocks.BEDROCK);
  }

  private void finish(BlockPos pos, BlockState chest) {
    run.tick();
    run.chestLooted(pos, chest);
    end(End.FINISHED);
  }

  private static MutableText white(Object value) {
    return Text.literal(String.valueOf(value)).formatted(Formatting.WHITE);
  }
}
