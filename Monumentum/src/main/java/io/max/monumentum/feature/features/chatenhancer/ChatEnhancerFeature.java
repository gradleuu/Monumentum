package io.max.monumentum.feature.features.chatenhancer;

import static io.max.monumentum.feature.Trigger.CHAT_CLEARED;
import static io.max.monumentum.feature.Trigger.CHAT_LINE;

import io.max.monumentum.feature.Feature;
import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.feature.On;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;

@FeatureInfo(id = "chat_enhancer")
public final class ChatEnhancerFeature extends Feature {
  @Nullable private String lastChannel;

  @On(CHAT_LINE)
  private Text enhance(Text message) {
    return ChatTransformer.transform(message, this::continues);
  }

  @On(CHAT_CLEARED)
  private void forget() {
    lastChannel = null;
  }

  private boolean continues(String channel) {
    boolean same = channel.equalsIgnoreCase(lastChannel);
    lastChannel = channel;
    return same;
  }
}
