package io.max.monumentum.feature.features.multitool;

import io.max.monumentum.Monumentum;
import io.max.monumentum.config.options.MultitoolPredictionOptions;
import io.max.monumentum.config.options.MultitoolPredictionOptions.Trigger;
import io.max.monumentum.feature.Feature;
import io.max.monumentum.feature.FeatureInfo;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.Hand;
import org.jetbrains.annotations.Nullable;

@FeatureInfo(id = "multitool_prediction", options = MultitoolPredictionOptions.class)
public final class MultitoolPredictionFeature extends Feature {
  private static final String AUTO_SWAP_ON = "Multitool Auto-Swap enabled.";
  private static final String AUTO_SWAP_OFF = "Multitool Auto-Swap disabled.";
  private static final int SWAP_COOLDOWN_TICKS = 2;

  private static volatile MultitoolPredictionFeature instance;

  private record Guess(
      ClientPlayerEntity player, int slot, ItemStack before, ItemStack guessed, int madeAt) {}

  private @Nullable Guess guess;
  private int ticks;
  private int lastSwapAt = -SWAP_COOLDOWN_TICKS;

  @Override
  protected void hook() {
    instance = this;
    everyTickWhileInGame("checking the guess", this::tick);
    ClientReceiveMessageEvents.GAME.register(
        (message, overlay) -> {
          if (!overlay) {
            runOrDisableFeature("reading auto-swap", () -> trackAutoSwap(message.getString()));
          }
        });
  }

  public static void onPacketSent(Packet<?> packet) {
    MultitoolPredictionFeature feature = instance;
    if (feature != null
        && (packet instanceof PlayerActionC2SPacket
            || packet instanceof PlayerInteractBlockC2SPacket
            || packet instanceof PlayerInteractItemC2SPacket)) {
      feature.runOrDisableFeature("guessing", () -> feature.onPacket(packet));
    }
  }

  public static boolean keepOnDrop(ClientPlayerEntity player) {
    MultitoolPredictionFeature feature = instance;
    return feature != null
        && feature.getOrDisableFeature("guessing a drop", false, () -> feature.onDrop(player));
  }

  private void onPacket(Packet<?> packet) {
    MinecraftClient client = MinecraftClient.getInstance();
    ClientPlayerEntity player = client.player;
    if (player == null || client.world == null || !client.isOnThread()) {
      return;
    }
    MultitoolPredictionOptions o = options();
    if (packet instanceof PlayerActionC2SPacket action) {
      switch (action.getAction()) {
        case START_DESTROY_BLOCK -> {
          if (o.autoSwap) {
            autoSwap(player, client.world.getBlockState(action.getPos()));
          }
        }
        case SWAP_ITEM_WITH_OFFHAND -> {
          if (o.trigger == Trigger.SWAP_HANDS) {
            swap(player);
          }
        }
        default -> {}
      }
      return;
    }
    if (o.trigger != Trigger.RIGHT_CLICK) {
      return;
    }
    if (packet instanceof PlayerInteractBlockC2SPacket use && use.getHand() == Hand.MAIN_HAND) {
      BlockState block = client.world.getBlockState(use.getBlockHitResult().getBlockPos());
      if (!MultitoolRules.keepsToolOnUse(block)) {
        rightClick(player);
      }
    } else if (packet instanceof PlayerInteractItemC2SPacket use
        && use.getHand() == Hand.MAIN_HAND) {
      rightClick(player);
    }
  }

  private boolean onDrop(ClientPlayerEntity player) {
    if (player.isCreative() || MultitoolRules.level(player.getMainHandStack()) <= 0) {
      return false;
    }
    MultitoolPredictionOptions o = options();
    if (o.trigger == Trigger.DROP) {
      swap(player);
    }
    return true;
  }

  private void rightClick(ClientPlayerEntity player) {
    if (!player.isSneaking() && !player.getMainHandStack().isOf(Items.COMPASS)) {
      swap(player);
    }
  }

  private void swap(ClientPlayerEntity player) {
    ItemStack held = player.getMainHandStack();
    int level = MultitoolRules.level(held);
    if (level <= 0 || ticks - lastSwapAt < SWAP_COOLDOWN_TICKS) {
      return;
    }
    lastSwapAt = ticks;
    replaceHeld(player, MultitoolRules.next(held, level));
  }

  private void autoSwap(ClientPlayerEntity player, BlockState block) {
    ItemStack held = player.getMainHandStack();
    int level = MultitoolRules.level(held);
    if (level > 0) {
      replaceHeld(player, MultitoolRules.best(block, held, level));
    }
  }

  private void replaceHeld(ClientPlayerEntity player, Item item) {
    PlayerInventory inventory = player.getInventory();
    int slot = inventory.selectedSlot;
    ItemStack held = inventory.getStack(slot);
    if (held.isOf(item)) {
      return;
    }
    // a second guess on top of an unanswered one still undoes to the first item
    ItemStack before =
        guess != null && guess.slot() == slot && guess.guessed() == held ? guess.before() : held;
    ItemStack guessed = MultitoolRules.withItem(held, item);
    inventory.setStack(slot, guessed);
    guess = new Guess(player, slot, before, guessed, ticks);
  }

  private void tick(ClientPlayerEntity player) {
    ticks++;
    Guess g = guess;
    if (g == null) {
      return;
    }
    PlayerInventory inventory = player.getInventory();
    // the server sends new stacks, so a different object means it answered
    if (g.player() != player || inventory.getStack(g.slot()) != g.guessed()) {
      guess = null;
    } else if (ticks - g.madeAt() >= this.<MultitoolPredictionOptions>options().revertAfterTicks) {
      inventory.setStack(g.slot(), g.before());
      guess = null;
    }
  }

  private void trackAutoSwap(String message) {
    String text = message.trim();
    boolean on = text.equals(AUTO_SWAP_ON);
    if (on || text.equals(AUTO_SWAP_OFF)) {
      MultitoolPredictionOptions o = options();
      Monumentum.CONFIG.edit(() -> o.autoSwap = on);
    }
  }
}
