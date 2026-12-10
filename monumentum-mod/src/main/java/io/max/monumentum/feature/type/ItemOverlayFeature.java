package io.max.monumentum.feature.type;

import com.google.common.collect.MapMaker;
import com.mojang.blaze3d.systems.RenderSystem;
import io.max.monumentum.feature.Feature;
import io.max.monumentum.util.TextMatch;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.rendering.v1.TooltipComponentCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.tooltip.TooltipComponent;
import net.minecraft.client.item.TooltipData;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

public abstract class ItemOverlayFeature extends Feature {
  public static final int VANILLA_TEXT_Y = 9;

  private static final Map<OverlayLayer, List<ItemOverlayFeature>> BY_LAYER =
      new EnumMap<>(OverlayLayer.class);
  private static final NbtCompound NO_TAG = new NbtCompound();
  private static final List<ItemOverlayFeature> ALL = new ArrayList<>();

  static {
    TooltipComponentCallback.EVENT.register(
        data -> data instanceof TooltipComponent component ? component : null);
    ItemTooltipCallback.EVENT.register((stack, context, lines) -> {
      for (ItemOverlayFeature feature : ALL) {
        if (feature.isTurnedOnAndNotBroken() && feature.matches(stack)) {
          try {
            feature.tooltipLines(stack, Objects.requireNonNullElse(stack.getNbt(), NO_TAG), lines);
          } catch (RuntimeException e) {
            feature.disable("tooltip lines", e);
          }
        }
      }
    });
  }

  public record Label(Text text, int x, int y, boolean replacesCount) {
    public Label(Text text, int x, int y) {
      this(text, x, y, false);
    }

    /**
     * A label right-aligned to the vanilla item-count position: pinned to the slot's bottom-right
     * corner, shrinking inward from the 17px slot width as the text gets wider.
     */
    public static Label count(Text text) {
      return count(text, false);
    }

    /** Same as {@link #count(Text)}, but also replacing the vanilla stack-count text. */
    public static Label count(Text text, boolean replacesCount) {
      int width = MinecraftClient.getInstance().textRenderer.getWidth(text);
      return new Label(text, 17 - width, VANILLA_TEXT_Y, replacesCount);
    }
  }

  // a sentinel so computeIfAbsent (which never caches null) can still memoize a "no value" result
  private static final Object NULL_SENTINEL = new Object();

  private final Map<Object, Object> cache = new MapMaker().weakKeys().makeMap();

  private final ItemTarget target =
      Objects.requireNonNull(
          getClass().getAnnotation(ItemTarget.class),
          () -> getClass().getName() + " needs @ItemTarget");
  private final Set<Item> materials =
      Arrays.stream(target.material())
          .map(id ->
              Registries.ITEM
                  .getOrEmpty(new Identifier(id))
                  .orElseThrow(() -> new IllegalArgumentException("Unknown item: " + id)))
          .collect(Collectors.toSet());
  private final Class<? extends Item> type = target.type();
  private final OverlayLayer layer = target.layer();
  private final TextMatch match = target.match();
  private final String[] names = target.name();

  /**
   * Memoizes {@code compute} under {@code key} for the lifetime of {@code key} (weakly held, so an
   * entry never outlives the {@link NbtCompound} or other object it's keyed on - usually the
   * stack's tag). {@code compute} may return {@code null}; that result is cached too, so subclasses
   * don't need their own sentinel or {@code Optional} wrapper to memoize a "no match" outcome
   */
  protected final <K, V> V cached(K key, Supplier<V> compute) {
    Object cached =
        cache.computeIfAbsent(key, k -> Objects.requireNonNullElse(compute.get(), NULL_SENTINEL));
    @SuppressWarnings("unchecked")
    V value = cached == NULL_SENTINEL ? null : (V) cached;
    return value;
  }

  protected void onStart() {}

  protected boolean accepts(ItemStack stack, NbtCompound tag) {
    return true;
  }

  protected @Nullable Label label(NbtCompound tag) {
    return null;
  }

  protected @Nullable Identifier texture(NbtCompound tag) {
    return null;
  }

  protected int tint(NbtCompound tag) {
    return 0xFFFFFF;
  }

  protected @Nullable TooltipData tooltip(ItemStack stack, NbtCompound tag) {
    return null;
  }

  protected void tooltipLines(ItemStack stack, NbtCompound tag, List<Text> lines) {}

  protected void render(DrawContext context, ItemStack stack, NbtCompound tag) {
    Identifier texture = texture(tag);
    if (texture != null) {
      int tint = tint(tag);
      context.setShaderColor(
          (tint >> 16 & 0xFF) / 255f, (tint >> 8 & 0xFF) / 255f, (tint & 0xFF) / 255f, 1f);
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      try {
        context.drawGuiTexture(texture, 0, 0, 16, 16);
      } finally {
        context.setShaderColor(1f, 1f, 1f, 1f);
      }
    }

    Label label = label(tag);
    if (label != null) {
      TextRenderer renderer = MinecraftClient.getInstance().textRenderer;
      int width = renderer.getWidth(label.text());

      // keep the text inside the slot: shrink it to the space left between its edges (0 and
      // vanilla's 17)
      float left = Math.max(label.x(), 0);
      float available = Math.min(label.x() + width, 17f) - left;

      if (width > 0 && available > 0f) {
        float scale = Math.min(1f, available / width);
        MatrixStack matrices = context.getMatrices();
        matrices.push();
        try {
          // shrunk text stays on the slot edge its label is nearer to
          matrices.translate(left, label.y() > 4 ? label.y() + 8 * (1f - scale) : label.y(), 0f);
          matrices.scale(scale, scale, 1f);
          context.drawText(renderer, label.text(), 0, 0, 0xFFFFFF, true);
        } finally {
          matrices.pop();
        }
      }
    }
  }

  @Override
  protected final void hook() {
    BY_LAYER.computeIfAbsent(layer, key -> new ArrayList<>()).add(this);
    ALL.add(this);
    onStart();
  }

  public static @Nullable TooltipData tooltipFor(ItemStack stack) {
    for (ItemOverlayFeature feature : ALL) {
      if (feature.isTurnedOnAndNotBroken() && feature.matches(stack)) {
        try {
          TooltipData data =
              feature.tooltip(stack, Objects.requireNonNullElse(stack.getNbt(), NO_TAG));
          if (data != null) {
            return data;
          }
        } catch (RuntimeException e) {
          feature.disable("tooltip", e);
        }
      }
    }
    return null;
  }

  public static void renderAll(
      OverlayLayer layer, DrawContext context, ItemStack stack, int x, int y) {
    List<ItemOverlayFeature> features = BY_LAYER.get(layer);
    if (features == null || stack.isEmpty()) {
      return;
    }
    for (ItemOverlayFeature feature : features) {
      if (feature.isTurnedOnAndNotBroken() && feature.matches(stack)) {
        feature.draw(context, stack, x, y);
      }
    }
  }

  public static boolean replacesCount(ItemStack stack) {
    List<ItemOverlayFeature> features = BY_LAYER.get(OverlayLayer.TOP);
    if (features == null || stack.isEmpty()) {
      return false;
    }
    for (ItemOverlayFeature feature : features) {
      if (feature.isTurnedOnAndNotBroken() && feature.matches(stack)) {
        try {
          Label label = feature.label(Objects.requireNonNullElse(stack.getNbt(), NO_TAG));
          if (label != null && label.replacesCount()) {
            return true;
          }
        } catch (RuntimeException e) {
          feature.disable("overlay", e);
        }
      }
    }
    return false;
  }

  private boolean matches(ItemStack stack) {
    Item item = stack.getItem();
    if (!(materials.isEmpty() || materials.contains(item)) || !type.isInstance(item)) {
      return false;
    }
    if (!accepts(stack, Objects.requireNonNullElse(stack.getNbt(), NO_TAG))) {
      return false;
    }
    if (names.length == 0) {
      return true;
    }
    String itemName = stack.getName().getString();
    for (String name : names) {
      if (match.test(name, itemName)) {
        return true;
      }
    }
    return false;
  }

  private void draw(DrawContext context, ItemStack stack, int x, int y) {
    try {
      NbtCompound tag = Objects.requireNonNullElse(stack.getNbt(), NO_TAG);
      MatrixStack matrices = context.getMatrices();
      matrices.push();
      try {
        matrices.translate((float) x, (float) y, (float) layer.z);
        render(context, stack, tag);
      } finally {
        matrices.pop();
      }
    } catch (RuntimeException e) {
      disable("overlay", e);
    }
  }
}
