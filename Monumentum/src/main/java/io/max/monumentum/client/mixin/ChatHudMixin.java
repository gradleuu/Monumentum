package io.max.monumentum.client.mixin;

import io.max.monumentum.feature.Hooks;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ChatHud.class)
public abstract class ChatHudMixin {
  @ModifyVariable(
      method =
          "addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V",
      at = @At("HEAD"),
      argsOnly = true)
  private Text monumentum$enhance(Text message) {
    return Hooks.CHAT_LINE.chain(message, (listener, line) -> listener.apply(line));
  }
}
