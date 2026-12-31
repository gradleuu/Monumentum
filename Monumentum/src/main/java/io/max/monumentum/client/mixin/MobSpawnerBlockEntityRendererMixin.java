package io.max.monumentum.client.mixin;

import io.max.monumentum.feature.Hooks;
import java.util.function.BooleanSupplier;
import net.minecraft.client.render.block.entity.MobSpawnerBlockEntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MobSpawnerBlockEntityRenderer.class)
public abstract class MobSpawnerBlockEntityRendererMixin {
  @Inject(
      method =
          "render(FLnet/minecraft/client/util/math/MatrixStack;"
              + "Lnet/minecraft/client/render/VertexConsumerProvider;I"
              + "Lnet/minecraft/entity/Entity;"
              + "Lnet/minecraft/client/render/entity/EntityRenderDispatcher;DD)V",
      at = @At("HEAD"),
      cancellable = true)
  private static void monumentum$hideSpawnerEntity(CallbackInfo ci) {
    if (Hooks.HIDE_SPAWNER_ENTITIES.any(BooleanSupplier::getAsBoolean)) {
      ci.cancel();
    }
  }
}
