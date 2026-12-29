package io.max.monumentum.client.mixin;

import io.max.monumentum.feature.Hooks;
import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public abstract class InGameHudMixin {
  @Inject(
      method = "renderHeldItemTooltip(Lnet/minecraft/client/gui/DrawContext;)V",
      at = @At("HEAD"),
      cancellable = true)
  private void monumentum$hideHeldItemTooltip(DrawContext context, CallbackInfo ci) {
    if (Hooks.HIDE_HELD_ITEM_TOOLTIP.any(BooleanSupplier::getAsBoolean)) {
      ci.cancel();
    }
  }

  @Inject(
      method = "setOverlayMessage(Lnet/minecraft/text/Text;Z)V",
      at = @At("HEAD"),
      cancellable = true)
  private void monumentum$hideActionBar(Text message, boolean tinted, CallbackInfo ci) {
    if (Hooks.HIDE_ACTION_BAR.any(BooleanSupplier::getAsBoolean)) {
      ci.cancel();
    }
  }
}
