package io.max.monumentum.client.mixin;

import com.mojang.brigadier.suggestion.Suggestions;
import io.max.monumentum.feature.features.chat.ChannelSuggestionHints;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.gui.screen.ChatInputSuggestor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(ChatInputSuggestor.class)
public abstract class ChatInputSuggestorMixin {
  @Shadow private CompletableFuture<Suggestions> pendingSuggestions;

  @ModifyArg(
      method = "show",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/MathHelper;clamp(III)I"),
      index = 2)
  private int monumentum$clampForChannelNames(int max) {
    return max - ChannelSuggestionHints.extraWidth(pendingSuggestions.join().getList());
  }

  @ModifyArg(
      method = "show",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/client/gui/screen/ChatInputSuggestor$SuggestionWindow;<init>(Lnet/minecraft/client/gui/screen/ChatInputSuggestor;IIILjava/util/List;Z)V"),
      index = 3)
  private int monumentum$widenForChannelNames(int width) {
    return ChannelSuggestionHints.widen(width, pendingSuggestions.join().getList());
  }
}
