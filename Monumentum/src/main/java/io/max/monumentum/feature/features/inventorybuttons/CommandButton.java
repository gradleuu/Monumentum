package io.max.monumentum.feature.features.inventorybuttons;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

final class CommandButton extends ButtonWidget {
  private final ItemStack icon;

  CommandButton(
      int width, int height, String label, String command, ItemStack icon, PressAction onPress) {
    super(
        0,
        0,
        width,
        height,
        icon.isEmpty() ? Text.literal(label) : Text.empty(),
        onPress,
        DEFAULT_NARRATION_SUPPLIER);
    this.icon = icon;
    Text name = Text.literal(label.isEmpty() ? command : label);
    setTooltip(
        Tooltip.of(
            label.isEmpty()
                ? name
                : name.copy()
                    .append("\n")
                    .append(Text.literal(command).formatted(Formatting.GRAY))));
  }

  @Override
  protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
    super.renderWidget(context, mouseX, mouseY, delta);
    if (icon.isEmpty()) {
      return;
    }
    float size = Math.min(16, Math.min(getWidth(), getHeight()) - 4);
    if (size <= 0) {
      return;
    }
    float scale = size / 16f;
    context.getMatrices().push();
    context
        .getMatrices()
        .translate(getX() + (getWidth() - size) / 2f, getY() + (getHeight() - size) / 2f, 0);
    context.getMatrices().scale(scale, scale, 1);
    context.drawItem(icon, 0, 0);
    context.getMatrices().pop();
  }
}
