package io.max.monumentum.feature.type;

import com.mojang.blaze3d.systems.RenderSystem;
import io.max.monumentum.feature.Feature;
import io.max.monumentum.util.Probe;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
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
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

public abstract class ItemOverlayFeature extends Feature {
  public static final int VANILLA_TEXT_Y = 9;

  private static final Map<OverlayLayer, List<ItemOverlayFeature>> BY_LAYER =
      new EnumMap<>(OverlayLayer.class);
  private static final List<ItemOverlayFeature> ALL = new ArrayList<>();

  static {
    TooltipComponentCallback.EVENT.register(
        data -> data instanceof TooltipComponent component ? component : null);
    ItemTooltipCallback.EVENT.register(
        (stack, context, lines) -> {
          Probe item = Probe.of(stack);
          for (ItemOverlayFeature feature : ALL) {
            try {
              if (feature.isTurnedOnAndNotBroken() && feature.matches(stack, item)) {
                feature.tooltipLines(item, lines);
              }
            } catch (RuntimeException e) {
              feature.disable("tooltip lines", e);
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

  private final ItemTarget target =
      Objects.requireNonNull(
          getClass().getAnnotation(ItemTarget.class),
          () -> getClass().getName() + " needs @ItemTarget");
  private final Set<Item> materials =
      Arrays.stream(target.material())
          .map(
              id ->
                  Registries.ITEM
                      .getOrEmpty(new Identifier(id))
                      .orElseThrow(() -> new IllegalArgumentException("Unknown item: " + id)))
          .collect(Collectors.toSet());
  private final Object accepted = new Object();
  private final Object labelled = new Object();
  private final Object tooltipped = new Object();

  public static void add(ItemOverlayFeature feature) {
    BY_LAYER.computeIfAbsent(feature.target.layer(), key -> new ArrayList<>()).add(feature);
    ALL.add(feature);
  }

  protected boolean accepts(Probe item) {
    return true;
  }

  protected @Nullable Label label(Probe item) {
    return null;
  }

  protected @Nullable Identifier texture(Probe item) {
    return null;
  }

  protected int tint(Probe item) {
    return 0xFFFFFF;
  }

  protected @Nullable TooltipData tooltip(Probe item) {
    return null;
  }

  protected void tooltipLines(Probe item, List<Text> lines) {}

  protected void render(DrawContext context, ItemStack stack, Probe item) {
    Identifier texture = texture(item);
    if (texture != null) {
      int tint = tint(item);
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

    Label label = item.memo(labelled, this::label);
    if (label == null) {
      return;
    }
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
      context.drawText(renderer, label.text(), 0, 0, 0xFFFFFF, true);
    } finally {
      matrices.pop();
    }
  }

  public static @Nullable TooltipData tooltipFor(ItemStack stack) {
    Probe item = Probe.of(stack);
    for (ItemOverlayFeature feature : ALL) {
      try {
        if (feature.isTurnedOnAndNotBroken() && feature.matches(stack, item)) {
          TooltipData data = item.memo(feature.tooltipped, feature::tooltip);
          if (data != null) {
            return data;
          }
        }
      } catch (RuntimeException e) {
        feature.disable("tooltip", e);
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
    Probe item = Probe.of(stack);
    for (ItemOverlayFeature feature : features) {
      MatrixStack matrices = context.getMatrices();
      try {
        if (!feature.isTurnedOnAndNotBroken() || !feature.matches(stack, item)) {
          continue;
        }
        matrices.push();
        try {
          matrices.translate((float) x, (float) y, (float) layer.z);
          feature.render(context, stack, item);
        } finally {
          matrices.pop();
        }
      } catch (RuntimeException e) {
        feature.disable("overlay", e);
      }
    }
  }

  public static boolean replacesCount(ItemStack stack) {
    List<ItemOverlayFeature> features = BY_LAYER.get(OverlayLayer.TOP);
    if (features == null || stack.isEmpty()) {
      return false;
    }
    Probe item = Probe.of(stack);
    for (ItemOverlayFeature feature : features) {
      try {
        if (feature.isTurnedOnAndNotBroken() && feature.matches(stack, item)) {
          Label label = item.memo(feature.labelled, feature::label);
          if (label != null && label.replacesCount()) {
            return true;
          }
        }
      } catch (RuntimeException e) {
        feature.disable("overlay", e);
      }
    }
    return false;
  }

  private boolean matches(ItemStack stack, Probe item) {
    Item type = stack.getItem();
    return (materials.isEmpty() || materials.contains(type))
        && target.type().isInstance(type)
        && (!target.shulker() || Probe.isShulker(stack))
        && Boolean.TRUE.equals(item.memo(accepted, i -> namesMatch(i) && accepts(i)));
  }

  private boolean namesMatch(Probe item) {
    if (target.name().length == 0) {
      return true;
    }
    for (String name : target.name()) {
      if (target.match().test(name, item.name())) {
        return true;
      }
    }
    return false;
  }
}
