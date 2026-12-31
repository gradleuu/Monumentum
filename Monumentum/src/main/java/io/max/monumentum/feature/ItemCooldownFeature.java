package io.max.monumentum.feature;

import io.max.monumentum.Monumentum;
import io.max.monumentum.feature.ItemOverlayFeature.Label;
import io.max.monumentum.util.Kaleidoscope;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.ItemCooldownManager;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

public final class ItemCooldownFeature extends Feature {
  private static final int TICKS_PER_SECOND = 20;
  private static final int ABOVE_ITEM_Z = 200;

  public ItemCooldownFeature() {
    super("item_cooldown", () -> Monumentum.CONFIG.items.itemCooldown);
    on(Hooks.HIDE_COUNT, stack -> ticksLeft(stack) > 0);
    on(Hooks.SLOT_ITEM_DRAWN, this::draw);
  }

  private void draw(DrawContext context, ItemStack stack, int x, int y) {
    int ticks = ticksLeft(stack);
    if (ticks <= 0) {
      return;
    }
    MatrixStack matrices = context.getMatrices();
    matrices.push();
    matrices.translate(x, y, ABOVE_ITEM_Z);
    ItemOverlays.drawLabel(context, Label.count(format(ticks)));
    matrices.pop();
  }

  private static int ticksLeft(ItemStack stack) {
    ClientPlayerEntity player = MinecraftClient.getInstance().player;
    if (player == null) {
      return 0;
    }
    ItemCooldownManager cooldowns = player.getItemCooldownManager();
    ItemCooldownManager.Entry cooldown = cooldowns.entries.get(stack.getItem());
    return cooldown == null ? 0 : cooldown.endTick - cooldowns.tick;
  }

  private static Text format(int ticks) {
    if (ticks <= TICKS_PER_SECOND) {
      return Text.literal(ticks + "τ").setStyle(Kaleidoscope.style(Kaleidoscope.ORANGE));
    }
    int seconds = (ticks + TICKS_PER_SECOND - 1) / TICKS_PER_SECOND;
    return Text.literal(seconds < 60 ? seconds + "s" : seconds / 60 + "m")
        .setStyle(Kaleidoscope.style(Kaleidoscope.CRIMSON_RED));
  }
}
