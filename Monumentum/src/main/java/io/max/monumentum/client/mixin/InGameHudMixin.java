package io.max.monumentum.client.mixin;

import io.max.monumentum.feature.Trigger;
import io.max.monumentum.feature.Triggers;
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
    if (Triggers.any(Trigger.HIDE_HELD_ITEM_TOOLTIP)) {
      ci.cancel();
    }
  }

  @Inject(
      method = "setOverlayMessage(Lnet/minecraft/text/Text;Z)V",
      at = @At("HEAD"),
      cancellable = true)
  private void monumentum$hideActionBar(Text message, boolean tinted, CallbackInfo ci) {
    if (Triggers.any(Trigger.HIDE_ACTION_BAR)) {
      ci.cancel();
    }
  }
}
