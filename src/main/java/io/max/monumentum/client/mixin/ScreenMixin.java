package io.max.monumentum.client.mixin;

import io.max.monumentum.feature.type.ContainerFeature;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class ScreenMixin {
  @Inject(method = "renderWithTooltip", at = @At("HEAD"), cancellable = true)
  private void monumentum$replaceVanilla(
      DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
    if (ContainerFeature.replaces((Screen) (Object) this)) {
      ci.cancel();
    }
  }
}