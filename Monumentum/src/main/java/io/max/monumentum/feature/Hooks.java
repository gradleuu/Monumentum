package io.max.monumentum.feature;

import io.max.monumentum.api.client.event.WorldEnterCallback;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.event.client.player.ClientPickBlockGatherCallback;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.Packet;
import net.minecraft.scoreboard.Team;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;

public final class Hooks {
  // fired from install()
  public static final Hook<Runnable> LEFT_GAME = new Hook<>("LEFT_GAME");
  public static final Hook<HudRenderCallback> HUD_RENDER = new Hook<>("HUD_RENDER");
  public static final Hook<Consumer<WorldRenderContext>> WORLD_RENDER =
      new Hook<>("WORLD_RENDER");
  public static final Hook<Consumer<Screen>> SCREEN_OPENED = new Hook<>("SCREEN_OPENED");
  public static final Hook<Consumer<Text>> GAME_MESSAGE = new Hook<>("GAME_MESSAGE");
  public static final Hook<Consumer<HitResult>> PICK_PRESSED = new Hook<>("PICK_PRESSED");
  public static final Hook<Runnable> WORLD_CHANGED = new Hook<>("WORLD_CHANGED");

  // fired from mixins
  public static final Hook<Consumer<Packet<?>>> PACKET_SENT = new Hook<>("PACKET_SENT");
  public static final Hook<Consumer<Text>> ACTION_BAR = new Hook<>("ACTION_BAR");
  public static final Hook<BiConsumer<Text, Text>> TITLE_SHOWN = new Hook<>("TITLE_SHOWN");
  public static final Hook<SlotClickListener> SLOT_CLICKED = new Hook<>("SLOT_CLICKED");
  public static final Hook<SlotItemListener> SLOT_ITEM_DRAWN = new Hook<>("SLOT_ITEM_DRAWN");

  // fired with the block that was there before
  public static final Hook<BiConsumer<BlockPos, BlockState>> BLOCK_BROKEN =
      new Hook<>("BLOCK_BROKEN");
  public static final Hook<BiConsumer<BlockPos, BlockState>> CHEST_LOOTED =
      new Hook<>("CHEST_LOOTED");

  // listeners return the line to show instead
  public static final Hook<UnaryOperator<Text>> CHAT_LINE = new Hook<>("CHAT_LINE");

  // listeners return the block to show instead, or null
  public static final Hook<Function<ItemStack, Block>> PLACEMENT_PREVIEW =
      new Hook<>("PLACEMENT_PREVIEW");

  // listeners return true to make it so
  public static final Hook<SlotClickFilter> PREVENT_SLOT_CLICK = new Hook<>("PREVENT_SLOT_CLICK");
  public static final Hook<Predicate<ClientPlayerEntity>> KEEP_ON_DROP = new Hook<>("KEEP_ON_DROP");
  public static final Hook<Predicate<ItemStack>> KEEP_THROWN = new Hook<>("KEEP_THROWN");
  public static final Hook<Predicate<ItemStack>> CROSSBOW_CHARGED = new Hook<>("CROSSBOW_CHARGED");
  public static final Hook<Predicate<ItemStack>> HIDE_COUNT = new Hook<>("HIDE_COUNT");
  public static final Hook<BooleanSupplier> HIDE_ACTION_BAR = new Hook<>("HIDE_ACTION_BAR");
  public static final Hook<BooleanSupplier> HIDE_HELD_ITEM_TOOLTIP =
      new Hook<>("HIDE_HELD_ITEM_TOOLTIP");
  public static final Hook<BooleanSupplier> HIDE_SPAWNER_ENTITIES =
      new Hook<>("HIDE_SPAWNER_ENTITIES");
  public static final Hook<BiPredicate<Team, Team>> SKIP_TEAM_REMOVAL =
      new Hook<>("SKIP_TEAM_REMOVAL");

  // listeners return true when they drew the tablist, so that vanilla doesn't
  public static final Hook<TablistRenderer> TABLIST_RENDER = new Hook<>("TABLIST_RENDER");

  private static boolean inGame;

  @FunctionalInterface
  public interface SlotClickListener {
    void onClick(ScreenHandler handler, int slotId, int button, SlotActionType action);
  }

  @FunctionalInterface
  public interface SlotItemListener {
    void onDrawn(DrawContext context, ItemStack stack, int x, int y);
  }

  @FunctionalInterface
  public interface SlotClickFilter {
    boolean prevents(ScreenHandler handler, int slotId, int button, SlotActionType action);
  }

  @FunctionalInterface
  public interface TablistRenderer {
    boolean render(DrawContext context, int scaledWidth, int scaledHeight);
  }

  private Hooks() {}

  public static void register() {
    BlockBreaks.register();
    ClientTickEvents.END_CLIENT_TICK.register(client -> {
      boolean nowInGame = client.player != null && client.world != null;
      if (inGame && !nowInGame) {
        LEFT_GAME.fire(Runnable::run);
      }
      inGame = nowInGame;
    });
    HudRenderCallback.EVENT.register((context, tickDelta) ->
        HUD_RENDER.fire(listener -> listener.onHudRender(context, tickDelta)));
    WorldRenderEvents.AFTER_ENTITIES.register(
        context -> WORLD_RENDER.fire(listener -> listener.accept(context)));
    ScreenEvents.AFTER_INIT.register(
        (client, screen, width, height) -> {
          ChestLoots.screenOpened(screen);
          SCREEN_OPENED.fire(listener -> listener.accept(screen));
        });
    ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
      if (!overlay) {
        GAME_MESSAGE.fire(listener -> listener.accept(message));
      }
    });
    WorldEnterCallback.EVENT.register(() -> WORLD_CHANGED.fire(Runnable::run));
    ClientPickBlockGatherCallback.EVENT.register((player, target) -> {
      PICK_PRESSED.fire(listener -> listener.accept(target));
      return ItemStack.EMPTY;
    });
  }
}
