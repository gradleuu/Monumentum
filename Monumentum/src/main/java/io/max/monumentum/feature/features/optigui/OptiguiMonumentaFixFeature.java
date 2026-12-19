package io.max.monumentum.feature.features.optigui;

import io.max.monumentum.feature.Feature;
import io.max.monumentum.feature.FeatureInfo;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.gui.screen.ingame.ShulkerBoxScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

/**
 * Monumenta opens shulkers and rose by right-clicking the item in an
 * inventory, so OptiGUI never sees a block and can't pick the shulker color or
 * that it's an ender chest. This fix attempts to fix that.
 */
@FeatureInfo(id = "optigui_monumenta_fix")
public final class OptiguiMonumentaFixFeature extends Feature {
  private static final Identifier ENDER_CHEST = new Identifier("ender_chest");

  // Monumenta's PortableEnderListener and ItemUtils.isPortableEnder
  private static final String PORTABLE_ENDER_LOCK = "PortableEnder";
  private static final Set<String> PORTABLE_ENDER_NAMES =
      Set.of("Remnant of the Rose", "Bottomless Present");

  private static volatile OptiguiMonumentaFixFeature instance;

  private record Clicked(Identifier container, boolean enderChest, long at) {}

  private @Nullable Clicked clicked;

  @Override
  protected void hook() {
    if (!FabricLoader.getInstance().isModLoaded("optigui")) {
      return;
    }
    instance = this;
    try {
      OptiguiBridge.beforeRetexturing(
          screen -> runOrDisableFeature("retexturing", () -> onScreenOpening(screen)));
    } catch (LinkageError e) {
      throw new IllegalStateException("Unsupported OptiGUI version, intended for 2.3.0-beta", e);
    }
  }

  public static void onSlotClicked(
      ScreenHandler handler, int slotId, int button, SlotActionType action) {
    OptiguiMonumentaFixFeature feature = instance;
    if (feature != null) {
      feature.runOrDisableFeature(
          "reading a click", () -> feature.remember(handler, slotId, button, action));
    }
  }

  // the click that opens one: right click with an empty cursor
  private void remember(ScreenHandler handler, int slotId, int button, SlotActionType action) {
    if (action != SlotActionType.PICKUP
        || button != 1 // 1's a right click
        || slotId < 0
        || slotId >= handler.slots.size()
        || !handler.getCursorStack().isEmpty()) {
      return;
    }
    ItemStack stack = handler.getSlot(slotId).getStack();
    if (stack.getItem() instanceof BlockItem item && item.getBlock() instanceof ShulkerBoxBlock) {
      boolean ender = isPortableEnder(stack);
      Identifier container = ender ? ENDER_CHEST : Registries.BLOCK.getId(item.getBlock());
      clicked = new Clicked(container, ender, System.nanoTime());
    }
  }

  private void onScreenOpening(Screen screen) {
    Clicked c = clicked;
    clicked = null;
    ClientPlayerEntity player = MinecraftClient.getInstance().player;
    if (c == null || player == null || System.nanoTime() - c.at() > 2_000_000_000L) {
      return;
    }
    boolean expected =
        c.enderChest()
            ? screen instanceof GenericContainerScreen chest
                && chest.getScreenHandler().getRows() == 3
            : screen instanceof ShulkerBoxScreen;
    if (expected) {
      try {
        OptiguiBridge.treatAsOpened(c.container(), player);
      } catch (LinkageError e) {
        throw new IllegalStateException("Unsupported OptiGUI version, intended for 2.3.0-beta", e);
      }
    }
  }

  private static boolean isPortableEnder(ItemStack stack) {
    NbtCompound blockEntity = stack.getSubNbt("BlockEntityTag");
    return (blockEntity != null && PORTABLE_ENDER_LOCK.equals(blockEntity.getString("Lock")))
        || PORTABLE_ENDER_NAMES.contains(stack.getName().getString());
  }
}
