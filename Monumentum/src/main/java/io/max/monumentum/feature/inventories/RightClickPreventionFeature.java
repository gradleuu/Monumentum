package io.max.monumentum.feature.inventories;

import io.max.monumentum.Monumentum;
import io.max.monumentum.config.RightClickPreventionConfig;
import io.max.monumentum.feature.Feature;
import io.max.monumentum.feature.Hooks;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ShulkerBoxScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import org.jetbrains.annotations.Nullable;

public final class RightClickPreventionFeature extends Feature {
  private static final long OPEN_WITHIN_NANOS = 2_000_000_000L;

  private boolean barrelClicked;
  private long barrelClickedAt;
  private @Nullable ScreenHandler openBarrel;

  public RightClickPreventionFeature() {
    super("right_click_prevention", RightClickPreventionFeature::anyEnabled);
    on(Hooks.PACKET_SENT, this::packetSent);
    on(Hooks.SCREEN_OPENED, this::screenOpened);
    on(Hooks.PREVENT_SLOT_CLICK, this::prevents);
  }

  private static boolean anyEnabled() {
    RightClickPreventionConfig o = Monumentum.CONFIG.inventories.rightClickPrevention;
    return o.shulkers || o.barrels || o.inventory;
  }

  private void packetSent(Packet<?> packet) {
    ClientWorld world = MinecraftClient.getInstance().world;
    if (world != null && packet instanceof PlayerInteractBlockC2SPacket click) {
      barrelClicked =
          world.getBlockState(click.getBlockHitResult().getBlockPos()).isOf(Blocks.BARREL);
      barrelClickedAt = System.nanoTime();
    }
  }

  private void screenOpened(Screen screen) {
    if (barrelClicked && screen instanceof GenericContainerScreen container) {
      barrelClicked = false;
      if (System.nanoTime() - barrelClickedAt <= OPEN_WITHIN_NANOS) {
        openBarrel = container.getScreenHandler();
      }
    }
  }

  private boolean prevents(ScreenHandler handler, int slotId, int button, SlotActionType action) {
    if (action != SlotActionType.PICKUP
        || button != 1 // 1's a right click
        || slotId < 0
        || slotId >= handler.slots.size()
        || !handler.getCursorStack().isEmpty()) {
      return false;
    }
    Slot slot = handler.getSlot(slotId);
    if (slot.hasStack()) {
      return false;
    }
    RightClickPreventionConfig o = Monumentum.CONFIG.inventories.rightClickPrevention;
    if (slot.inventory instanceof PlayerInventory) {
      return o.inventory;
    }
    return handler instanceof ShulkerBoxScreenHandler
        ? o.shulkers
        : o.barrels && handler == openBarrel;
  }
}
