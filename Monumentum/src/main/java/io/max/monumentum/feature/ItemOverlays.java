package io.max.monumentum.feature;

import io.max.monumentum.feature.ItemOverlayFeature.Label;
import io.max.monumentum.util.Anacosmia;
import io.max.monumentum.util.Kaleidoscope;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import net.fabricmc.fabric.api.client.rendering.v1.TooltipComponentCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.tooltip.TooltipComponent;
import net.minecraft.client.item.TooltipData;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** Runs the item overlay features. Called by mixins for every item that is drawn. */
public final class ItemOverlays {
  private static final List<ItemOverlayFeature> ALL = new ArrayList<>();

  static {
    TooltipComponentCallback.EVENT.register(
        data -> data instanceof TooltipComponent component ? component : null);
  }

  private ItemOverlays() {}

  static void add(ItemOverlayFeature feature) {
    ALL.add(feature);
  }

  public static void render(
      OverlayLayer layer, DrawContext context, ItemStack stack, int x, int y) {
    MatrixStack matrices = context.getMatrices();
    first(
        stack,
        layer,
        "overlay",
        (feature, item) -> {
          matrices.push();
          try {
            matrices.translate((float) x, (float) y, (float) layer.z);
            feature.render(context, stack, item);
          } finally {
            matrices.pop();
          }
          return null; // go on, every feature gets to draw
        });
  }

  public static boolean replacesCount(ItemStack stack) {
    if (Hooks.HIDE_COUNT.any(listener -> listener.test(stack))) {
      return true;
    }
    Label replacement =
        first(
            stack,
            OverlayLayer.TOP,
            "overlay",
            (feature, item) -> {
              Label label = feature.labelOf(item);
              return label != null && label.replacesCount() ? label : null;
            });
    return replacement != null;
  }

  public static @Nullable TooltipData tooltip(ItemStack stack) {
    return first(stack, null, "tooltip", ItemOverlayFeature::tooltipOf);
  }

  /** The first answer that isn't null, from the features of a layer (null = any) for this item. */
  private static @Nullable <T> T first(
      ItemStack stack,
      @Nullable OverlayLayer layer,
      String where,
      BiFunction<ItemOverlayFeature, Anacosmia, T> ask) {
    if (!stack.hasNbt()) {
      return null;
    }
    Anacosmia item = Anacosmia.of(stack);
    for (ItemOverlayFeature feature : ALL) {
      try {
        if ((layer == null || feature.layer() == layer)
            && feature.isTurnedOnAndNotBroken()
            && feature.matches(stack, item)) {
          T answer = ask.apply(feature, item);
          if (answer != null) {
            return answer;
          }
        }
      } catch (RuntimeException e) {
        feature.disable(where, e);
      }
    }
    return null;
  }

  static void drawLabel(DrawContext context, Label label) {
    TextRenderer renderer = MinecraftClient.getInstance().textRenderer;
    int width = renderer.getWidth(label.text());
    // keep the text inside the slot: shrink it to the space left between its edges
    // (0 and vanilla's 17)
    float left = Math.max(label.x(), 0);
    float available = Math.min(label.x() + width, 17f) - left;
    if (width <= 0 || available <= 0f) {
      return;
    }
    float scale = Math.min(1f, available / width);
    MatrixStack matrices = context.getMatrices();
    matrices.push();
    try {
      matrices.translate(left, label.y() > 4 ? label.y() + 8 * (1f - scale) : label.y(), 0f);
      matrices.scale(scale, scale, 1f);
      context.drawText(renderer, label.text(), 0, 0, Kaleidoscope.WHITE.rgb(), true);
    } finally {
      matrices.pop();
    }
  }
}
