package io.max.monumentum.feature.features.chatenhancer;

import static io.max.monumentum.feature.Trigger.CHAT_LINE;

import io.max.monumentum.feature.Feature;
import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.feature.On;
import net.minecraft.text.Text;

@FeatureInfo(id = "chat_enhancer")
public final class ChatEnhancerFeature extends Feature {
  @On(CHAT_LINE)
  private Text enhance(Text message) {
    return ChatTransformer.transform(message);
  }
}
