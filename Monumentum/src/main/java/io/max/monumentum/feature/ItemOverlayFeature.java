package io.max.monumentum.feature;

import io.max.monumentum.util.Anacosmia;

import java.util.Arrays;
import java.util.Objects;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.stream.Collectors;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.item.TooltipData;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

public abstract class ItemOverlayFeature extends Feature {
  public static final int VANILLA_TEXT_Y = 9;

  public record Label(Text text, int x, int y, boolean replacesCount) {
    public Label(Text text, int x, int y) {
      this(text, x, y, false);
    }

    public Label(Text text) {
      this(text, 0, 0, false);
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

  protected ItemOverlayFeature(String id, BooleanSupplier turnedOn) {
    super(id, turnedOn);
  }

  protected boolean accepts(Anacosmia item) {
    return true;
  }

  protected @Nullable Label label(Anacosmia item) {
    return null;
  }

  protected @Nullable TooltipData tooltip(Anacosmia item) {
    return null;
  }

  /** Draws over the item, with 0, 0 being its top left corner. */
  protected void render(DrawContext context, ItemStack stack, Anacosmia item) {
    Label label = labelOf(item);
    if (label != null
        && (label.y() != VANILLA_TEXT_Y
            || !Hooks.HIDE_COUNT.any(listener -> listener.test(stack)))) {
      ItemOverlays.drawLabel(context, label);
    }
  }

  final OverlayLayer layer() {
    return target.layer();
  }

  final @Nullable Label labelOf(Anacosmia item) {
    return item.memo(labelled, this::label);
  }

  final @Nullable TooltipData tooltipOf(Anacosmia item) {
    return item.memo(tooltipped, this::tooltip);
  }

  final boolean matches(ItemStack stack, Anacosmia item) {
    return (materials.isEmpty() || materials.contains(stack.getItem()))
        && (!target.shulker() || Anacosmia.isShulker(stack))
        && Boolean.TRUE.equals(item.memo(accepted, i -> namesMatch(i) && accepts(i)));
  }

  private boolean namesMatch(Anacosmia item) {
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
