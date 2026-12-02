package io.max.monumentum.client.mixin;

import io.max.monumentum.feature.type.ItemOverlayFeature;
import java.util.Optional;
import net.minecraft.client.item.TooltipData;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class ItemStackTooltipMixin {
  @Inject(method = "getTooltipData", at = @At("RETURN"), cancellable = true)
  private void monumentum$tooltip(CallbackInfoReturnable<Optional<TooltipData>> cir) {
    TooltipData data = ItemOverlayFeature.tooltipFor((ItemStack) (Object) this);
    if (data != null) {
      cir.setReturnValue(Optional.of(data));
    }
  }
}