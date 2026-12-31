package io.max.monumentum.feature.inventories;

import io.max.monumentum.Monumentum;
import io.max.monumentum.feature.Feature;
import io.max.monumentum.feature.Hooks;
import io.max.monumentum.util.Anacosmia;
import io.max.monumentum.util.Kaleidoscope;
import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.Registries;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import net.minecraft.util.Formatting;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

public final class EnderChestSearchFeature extends Feature {
  private static final String TITLE = "Ender Chest";
  private static final String TITLE_KEY = "container.enderchest";
  private static final Text HINT =
      Text.translatable("gui.recipebook.search_hint").formatted(Formatting.GRAY);

  private static final int MAX_QUERY_LENGTH = 64;
  private static final int PADDING = 7;
  private static final int BOX_Y = 4;
  private static final int BOX_HEIGHT = 12;
  private static final int MIN_BOX_WIDTH = 40;
  private static final int SLOT_SIZE = 16;
  private static final int ABOVE_ITEMS_Z = 300;
  private static final int DIM_ALPHA = 0x88;

  private final Map<ItemStack, Boolean> results = new WeakHashMap<>();
  private @Nullable Screen openChest;
  private String query = "";

  public EnderChestSearchFeature() {
    super("ender_chest_search", () -> Monumentum.CONFIG.inventories.enderChestSearch);
    on(Hooks.SCREEN_OPENED, this::attach);
  }

  private void attach(Screen opened) {
    if (!(opened instanceof GenericContainerScreen screen) || !isEnderChest(screen)) {
      return;
    }
    if (screen != openChest) {
      openChest = screen;
      search("");
    }
    TextFieldWidget box = createBox(screen);
    Screens.getButtons(screen).add(box);

    ScreenEvents.afterRender(screen)
        .register(
            (s, context, mouseX, mouseY, delta) ->
                runOrDisableFeature("render", () -> dimMisses(context, screen)));
    ScreenKeyboardEvents.allowKeyPress(screen)
        .register((s, key, scancode, modifiers) -> !typed(screen, box, key, scancode, modifiers));
    ScreenMouseEvents.beforeMouseClick(screen)
        .register(
            (s, mouseX, mouseY, button) -> {
              if (box.isFocused() && !box.isMouseOver(mouseX, mouseY)) {
                screen.setFocused(null);
              }
            });
    ScreenEvents.remove(screen).register(s -> closed(screen));
  }

  private static boolean isEnderChest(Screen screen) {
    Text title = screen.getTitle();
    return title.getContent() instanceof TranslatableTextContent translatable
        ? translatable.getKey().equals(TITLE_KEY)
        : title.getString().strip().equals(TITLE);
  }

  private TextFieldWidget createBox(GenericContainerScreen screen) {
    TextRenderer textRenderer = MinecraftClient.getInstance().textRenderer;
    int right = screen.backgroundWidth - PADDING;
    int afterTitle = 2 * PADDING + textRenderer.getWidth(screen.getTitle());
    int width = Math.max(MIN_BOX_WIDTH, right - afterTitle);
    TextFieldWidget box =
        new TextFieldWidget(
            textRenderer, screen.x + right - width, screen.y + BOX_Y, width, BOX_HEIGHT, HINT);
    box.setMaxLength(MAX_QUERY_LENGTH);
    box.setPlaceholder(HINT);
    box.setText(query);
    box.setChangedListener(this::search);
    return box;
  }

  private void search(String text) {
    query = text.strip();
    results.clear();
  }

  private void closed(Screen screen) {
    if (screen == openChest) {
      openChest = null;
      search("");
    }
  }

  private static boolean typed(
      Screen screen, TextFieldWidget box, int key, int scancode, int modifiers) {
    if (!box.isFocused()) {
      return false;
    }
    if (key == GLFW.GLFW_KEY_ESCAPE) {
      screen.setFocused(null);
    } else {
      box.keyPressed(key, scancode, modifiers);
    }
    return true;
  }

  private void dimMisses(DrawContext context, GenericContainerScreen screen) {
    if (query.isEmpty()) {
      return;
    }
    int color = Kaleidoscope.BLACK.argb(DIM_ALPHA);
    MatrixStack matrices = context.getMatrices();
    matrices.push();
    matrices.translate(screen.x, screen.y, ABOVE_ITEMS_Z);
    for (Slot slot : screen.getScreenHandler().slots) {
      ItemStack stack = slot.getStack();
      if (stack.isEmpty() || !results.computeIfAbsent(stack, s -> matches(s, query))) {
        context.fill(slot.x, slot.y, slot.x + SLOT_SIZE, slot.y + SLOT_SIZE, color);
      }
    }
    matrices.pop();
  }

  private static boolean matches(ItemStack stack, String query) {
    String id = Registries.ITEM.getId(stack.getItem()).getPath().replace('_', ' ');
    return StringUtils.containsIgnoreCase(stack.getName().getString(), query)
        || StringUtils.containsIgnoreCase(id, query)
        || Anacosmia.isShulker(stack) && contentsMatch(stack, query);
  }

  private static boolean contentsMatch(ItemStack shulker, String query) {
    NbtList items =
        Anacosmia.of(shulker).at("BlockEntityTag").getList("Items", NbtElement.COMPOUND_TYPE);
    for (int i = 0; i < items.size(); i++) {
      ItemStack stack = ItemStack.fromNbt(items.getCompound(i));
      if (!stack.isEmpty() && matches(stack, query)) {
        return true;
      }
    }
    return false;
  }
}
