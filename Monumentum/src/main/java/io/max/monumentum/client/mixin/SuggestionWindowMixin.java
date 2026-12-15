package io.max.monumentum.client.mixin;

import com.mojang.brigadier.suggestion.Suggestion;
import io.max.monumentum.feature.features.chat.ChannelSuggestionHints;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.Rect2i;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.gui.screen.ChatInputSuggestor$SuggestionWindow")
public abstract class SuggestionWindowMixin {
  @Shadow @Final private Rect2i area;
  @Shadow @Final private List<Suggestion> suggestions;
  @Shadow private int inWindowIndex;
  @Shadow private int selection;

  @Inject(method = "render", at = @At("TAIL"))
  private void monumentum$channelNames(
      DrawContext context, int mouseX, int mouseY, CallbackInfo ci) {
    ChannelSuggestionHints.render(context, area, suggestions, inWindowIndex, selection);
  }
}
