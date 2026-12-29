package io.max.monumentum.feature.chat.enhancer;

import io.max.monumentum.Monumentum;
import io.max.monumentum.feature.Feature;
import io.max.monumentum.feature.Hooks;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;

public final class ChatEnhancerFeature extends Feature {
  @Nullable private String lastChannel;

  public ChatEnhancerFeature() {
    super("chat_enhancer", () -> Monumentum.CONFIG.chat.enhancer);
    on(Hooks.CHAT_LINE, this::enhance);
    on(Hooks.CHAT_CLEARED, this::forget);
  }

  private Text enhance(Text message) {
    return ChatTransformer.transform(message, this::continues);
  }

  private void forget() {
    lastChannel = null;
  }

  private boolean continues(String channel) {
    boolean same = channel.equalsIgnoreCase(lastChannel);
    lastChannel = channel;
    return same;
  }
}
