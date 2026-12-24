package io.max.monumentum.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.max.monumentum.feature.Trigger;
import io.max.monumentum.feature.Triggers;
import io.max.monumentum.feature.features.chatenhancer.FlagContinuation;
import java.util.List;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.text.OrderedText;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatHud.class)
public abstract class ChatHudMixin {
  @ModifyVariable(
      method =
          "addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V",
      at = @At("HEAD"),
      argsOnly = true)
  private Text monumentum$enhance(Text message) {
    return Triggers.chain(Trigger.CHAT_LINE, message);
  }

  @Inject(method = "clear(Z)V", at = @At("HEAD"))
  private void monumentum$cleared(boolean clearHistory, CallbackInfo ci) {
    Triggers.fire(Trigger.CHAT_CLEARED);
  }

  @WrapOperation(
      method =
          "addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;ILnet/minecraft/client/gui/hud/MessageIndicator;Z)V",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/client/util/ChatMessages;breakRenderedChatMessageLines(Lnet/minecraft/text/StringVisitable;ILnet/minecraft/client/font/TextRenderer;)Ljava/util/List;"))
  private List<OrderedText> monumentum$continueFlag(
      StringVisitable message,
      int width,
      TextRenderer textRenderer,
      Operation<List<OrderedText>> original) {
    return FlagContinuation.wrap(
        message, width, wrapWidth -> original.call(message, wrapWidth, textRenderer));
  }
}
