package io.max.monumentum.client.mixin;

import io.max.monumentum.feature.type.ItemOverlayFeature;
import io.max.monumentum.feature.type.OverlayLayer;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DrawContext.class)
public abstract class DrawContextMixin {
  @Unique
  private static final String DRAW_ITEM =
      "drawItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/world/World;Lnet/minecraft/item/ItemStack;IIII)V";

  @Inject(method = DRAW_ITEM, at = @At("HEAD"))
  private void monumentum$overlayBehind(
      LivingEntity entity,
      World world,
      ItemStack stack,
      int x,
      int y,
      int seed,
      int z,
      CallbackInfo ci) {
    ItemOverlayFeature.renderAll(OverlayLayer.BEHIND, (DrawContext) (Object) this, stack, x, y);
  }

  @Inject(method = DRAW_ITEM, at = @At("TAIL"))
  private void monumentum$overlayTop(
      LivingEntity entity,
      World world,
      ItemStack stack,
      int x,
      int y,
      int seed,
      int z,
      CallbackInfo ci) {
    ItemOverlayFeature.renderAll(OverlayLayer.TOP, (DrawContext) (Object) this, stack, x, y);
  }

  @ModifyVariable(
      method =
          "drawItemInSlot(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/item/ItemStack;IILjava/lang/String;)V",
      at = @At("HEAD"),
      argsOnly = true)
  private String monumentum$replaceCount(
      String countOverride,
      TextRenderer textRenderer,
      ItemStack stack,
      int x,
      int y,
      String ignored) {
    return ItemOverlayFeature.replacesCount(stack) ? "" : countOverride;
  }
}
