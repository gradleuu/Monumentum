package io.max.monumentum.client.mixin;

import io.max.monumentum.feature.Trigger;
import io.max.monumentum.feature.Triggers;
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
      argsOnly = true, name = "message")
  private Text monumentum$enhance(Text message) {
    return Triggers.chain(Trigger.CHAT_LINE, message);
  }
}
