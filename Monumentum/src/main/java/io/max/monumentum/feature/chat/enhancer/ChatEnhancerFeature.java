package io.max.monumentum.feature.chat.enhancer;

import io.max.monumentum.Monumentum;
import io.max.monumentum.feature.Feature;
import io.max.monumentum.feature.Hooks;

public final class ChatEnhancerFeature extends Feature {
  public ChatEnhancerFeature() {
    super("chat_enhancer", () -> Monumentum.CONFIG.chat.enhancer);
    on(Hooks.CHAT_LINE, ChatTransformer::transform);
  }
}
