package io.max.monumentum.feature.inventories.buttons;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.text.MutableText;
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
        Text.literal(icon.isEmpty() ? label : ""),
        onPress,
        DEFAULT_NARRATION_SUPPLIER);
    this.icon = icon;
    MutableText tooltip = Text.literal(label.isEmpty() ? command : label);
    if (!label.isEmpty()) {
      tooltip.append("\n").append(Text.literal(command).formatted(Formatting.GRAY));
    }
    setTooltip(Tooltip.of(tooltip));
  }

  @Override
  protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
    super.renderWidget(context, mouseX, mouseY, delta);
    float size = Math.min(16, Math.min(width, height) - 4);
    if (icon.isEmpty() || size <= 0) {
      return;
    }
    MatrixStack matrices = context.getMatrices();
    matrices.push();
    matrices.translate(getX() + (width - size) / 2, getY() + (height - size) / 2, 0);
    matrices.scale(size / 16, size / 16, 1);
    context.drawItem(icon, 0, 0);
    matrices.pop();
  }
}
